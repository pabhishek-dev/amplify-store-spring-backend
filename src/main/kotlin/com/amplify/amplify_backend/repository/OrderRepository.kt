package com.amplify.amplify_backend.repository

import com.amplify.amplify_backend.document.OrderDocument
import org.springframework.data.mongodb.repository.MongoRepository

interface OrderRepository : MongoRepository<OrderDocument, String> {
    fun findByIdempotencyKey(idempotencyKey: String): OrderDocument?
    fun findByStripePaymentIntentId(stripePaymentIntentId: String): OrderDocument?
}