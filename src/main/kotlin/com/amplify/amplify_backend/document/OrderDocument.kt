package com.amplify.amplify_backend.document

import org.springframework.data.annotation.Id
import org.springframework.data.mongodb.core.index.Indexed
import org.springframework.data.mongodb.core.mapping.Document
import java.time.Instant

enum class OrderStatus {
    PENDING,
    PAID,
    FAILED
}

data class OrderItemSnapshot(
    val productId: String,
    val name: String,
    val unitAmountMinor: Long,
    val quantity: Int
)

@Document(collection = "orders")
data class OrderDocument(
    @Id
    val id: String? = null,
    val items: List<OrderItemSnapshot>,
    val amountMinor: Long,
    val currency: String,
    val status: OrderStatus = OrderStatus.PENDING,
    @Indexed(unique = true, sparse = true)
    val idempotencyKey: String? = null,
    @Indexed(sparse = true)
    val stripePaymentIntentId: String? = null,
    val lastError: String? = null,
    val createdAt: Instant = Instant.now(),
    val updatedAt: Instant = Instant.now()
)