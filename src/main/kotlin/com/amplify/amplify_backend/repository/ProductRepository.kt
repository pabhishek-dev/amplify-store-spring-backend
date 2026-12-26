package com.amplify.amplify_backend.repository

import com.amplify.amplify_backend.document.ProductDocument
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.mongodb.repository.MongoRepository

interface ProductRepository : MongoRepository<ProductDocument, String> {
    fun findByNameContainingIgnoreCase(name: String, pageable: Pageable): Page<ProductDocument>
    fun findByCategoryId(categoryId: String): List<ProductDocument>
}