package com.amplify.amplify_backend.repository

import com.amplify.amplify_backend.document.CategoryDocument
import org.springframework.data.mongodb.repository.MongoRepository

interface CategoryRepository : MongoRepository<CategoryDocument, String> {
    fun findByNameIgnoreCase(name: String): CategoryDocument?
}