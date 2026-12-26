package com.amplify.amplify_backend.document

import org.springframework.data.annotation.Id
import org.springframework.data.mongodb.core.index.Indexed
import org.springframework.data.mongodb.core.mapping.Document

@Document(collection = "categories")
data class CategoryDocument(
    @Id
    val id: String? = null,

    @Indexed(unique = true)
    val name: String = ""
)