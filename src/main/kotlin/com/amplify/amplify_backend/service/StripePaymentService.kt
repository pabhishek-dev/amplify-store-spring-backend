package com.amplify.amplify_backend.service

import com.amplify.amplify_backend.document.OrderDocument
import com.amplify.amplify_backend.document.OrderItemSnapshot
import com.amplify.amplify_backend.document.OrderStatus
import com.amplify.amplify_backend.repository.OrderRepository
import com.amplify.amplify_backend.repository.ProductRepository
import com.stripe.Stripe
import com.stripe.exception.SignatureVerificationException
import com.stripe.model.Event
import com.stripe.model.PaymentIntent
import com.stripe.net.RequestOptions
import com.stripe.net.Webhook
import com.stripe.param.PaymentIntentCreateParams
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Service
import java.time.Instant

data class CheckoutItemRequest(
    val productId: String,
    val quantity: Int
)

data class CreateIntentResponse(
    val orderId: String,
    val paymentIntentId: String,
    val clientSecret: String,
    val amountMinor: Long,
    val currency: String,
    val status: OrderStatus
)

@Service
class StripePaymentService(
    private val orderRepository: OrderRepository,
    private val productRepository: ProductRepository,
    @Value("\${stripe.secret-key}") private val secretKey: String,
    @Value("\${stripe.webhook-secret}") private val webhookSecret: String,
    @Value("\${stripe.currency:usd}") private val defaultCurrency: String
) {
    private val log = LoggerFactory.getLogger(javaClass)

    fun createPaymentIntent(
        items: List<CheckoutItemRequest>,
        idempotencyKey: String?
    ): CreateIntentResponse {
        require(items.isNotEmpty()) { "At least one item is required" }
        require(secretKey.isNotBlank()) { "STRIPE_SECRET_KEY is not configured" }

        if (!idempotencyKey.isNullOrBlank()) {
            orderRepository.findByIdempotencyKey(idempotencyKey)?.let { existing ->
                val existingPiId = existing.stripePaymentIntentId
                if (existingPiId != null) {
                    Stripe.apiKey = secretKey
                    val intent = PaymentIntent.retrieve(existingPiId)
                    return CreateIntentResponse(
                        orderId = existing.id.orEmpty(),
                        paymentIntentId = intent.id,
                        clientSecret = intent.clientSecret.orEmpty(),
                        amountMinor = existing.amountMinor,
                        currency = existing.currency,
                        status = existing.status
                    )
                }
            }
        }

        val snapshots = items.map { req ->
            require(req.quantity > 0) { "Quantity must be positive for product ${req.productId}" }
            val product = productRepository.findById(req.productId)
                .orElseThrow { NoSuchElementException("Product not found: ${req.productId}") }

            // Replace with your ProductDocument's minor-unit price field if different
            val unitAmountMinor = (product.price * 100.0).toLong()
            OrderItemSnapshot(
                productId = product.id.orEmpty(),
                name = product.name,
                unitAmountMinor = unitAmountMinor,
                quantity = req.quantity
            )
        }

        val amountMinor = snapshots.sumOf { it.unitAmountMinor * it.quantity }
        val currency = defaultCurrency.lowercase()

        val savedOrder = orderRepository.save(
            OrderDocument(
                items = snapshots,
                amountMinor = amountMinor,
                currency = currency,
                status = OrderStatus.PENDING,
                idempotencyKey = idempotencyKey?.takeIf { it.isNotBlank() }
            )
        )

        Stripe.apiKey = secretKey

        val params = PaymentIntentCreateParams.builder()
            .setAmount(amountMinor)
            .setCurrency(currency)
            .setAutomaticPaymentMethods(
                PaymentIntentCreateParams.AutomaticPaymentMethods.builder()
                    .setEnabled(true)
                    .build()
            )
            .putMetadata("orderId", savedOrder.id.orEmpty())
            .build()

        val requestOptionsBuilder = RequestOptions.builder()
        if (!idempotencyKey.isNullOrBlank()) {
            requestOptionsBuilder.setIdempotencyKey(idempotencyKey)
        }

        val intent = PaymentIntent.create(params, requestOptionsBuilder.build())

        val updatedOrder = orderRepository.save(
            savedOrder.copy(
                stripePaymentIntentId = intent.id,
                updatedAt = Instant.now()
            )
        )

        return CreateIntentResponse(
            orderId = updatedOrder.id.orEmpty(),
            paymentIntentId = intent.id,
            clientSecret = intent.clientSecret.orEmpty(),
            amountMinor = amountMinor,
            currency = currency,
            status = updatedOrder.status
        )
    }

    fun handleWebhook(payload: String, signatureHeader: String?) {
        require(webhookSecret.isNotBlank()) { "STRIPE_WEBHOOK_SECRET is not configured" }
        require(!signatureHeader.isNullOrBlank()) { "Missing Stripe-Signature header" }

        val event: Event = try {
            Webhook.constructEvent(payload, signatureHeader, webhookSecret)
        } catch (ex: SignatureVerificationException) {
            throw SecurityException("Invalid Stripe webhook signature", ex)
        }

        val intent = event.dataObjectDeserializer.`object`.orElse(null) as? PaymentIntent
            ?: run {
                log.warn("Webhook event {} had no PaymentIntent payload", event.type)
                return
            }

        val order = orderRepository.findByStripePaymentIntentId(intent.id)
            ?: intent.metadata["orderId"]?.let { orderRepository.findById(it).orElse(null) }

        if (order == null) {
            log.warn("No order found for PaymentIntent {}", intent.id)
            return
        }

        when (event.type) {
            "payment_intent.succeeded" -> {
                orderRepository.save(
                    order.copy(
                        status = OrderStatus.PAID,
                        stripePaymentIntentId = intent.id,
                        lastError = null,
                        updatedAt = Instant.now()
                    )
                )
            }
            "payment_intent.payment_failed" -> {
                val failureMessage = intent.lastPaymentError?.message ?: "Payment failed"
                orderRepository.save(
                    order.copy(
                        status = OrderStatus.FAILED,
                        stripePaymentIntentId = intent.id,
                        lastError = failureMessage,
                        updatedAt = Instant.now()
                    )
                )
            }
            else -> log.info("Ignoring unhandled Stripe event type: {}", event.type)
        }
    }
}