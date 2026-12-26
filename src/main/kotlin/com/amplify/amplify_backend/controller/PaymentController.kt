package com.amplify.amplify_backend.controller

import com.amplify.amplify_backend.service.CheckoutItemRequest
import com.amplify.amplify_backend.service.CreateIntentResponse
import com.amplify.amplify_backend.service.StripePaymentService
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestHeader
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

data class CreatePaymentIntentRequest(
    val items: List<CheckoutItemRequest>,
    val idempotencyKey: String? = null
)

@RestController
@RequestMapping("/api/v1/payments")
class PaymentController(
    private val stripePaymentService: StripePaymentService
) {

    @PostMapping("/create-intent")
    fun createIntent(
        @RequestBody request: CreatePaymentIntentRequest
    ): ResponseEntity<CreateIntentResponse> {
        val response = stripePaymentService.createPaymentIntent(
            items = request.items,
            idempotencyKey = request.idempotencyKey
        )
        return ResponseEntity.ok(response)
    }

    @PostMapping("/webhook")
    fun webhook(
        @RequestBody rawPayload: String,
        @RequestHeader("Stripe-Signature", required = false) signatureHeader: String?
    ): ResponseEntity<Map<String, String>> {
        stripePaymentService.handleWebhook(rawPayload, signatureHeader)
        return ResponseEntity.ok(mapOf("status" to "received"))
    }

    @ExceptionHandler(SecurityException::class)
    fun handleInvalidSignature(ex: SecurityException): ResponseEntity<Map<String, String>> {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
            .body(mapOf("error" to (ex.message ?: "Invalid signature")))
    }

    @ExceptionHandler(IllegalArgumentException::class, NoSuchElementException::class)
    fun handleBadRequest(ex: RuntimeException): ResponseEntity<Map<String, String>> {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
            .body(mapOf("error" to (ex.message ?: "Invalid request")))
    }

}