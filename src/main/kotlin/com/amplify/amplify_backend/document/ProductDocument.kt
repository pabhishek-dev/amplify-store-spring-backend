package com.amplify.amplify_backend.document

import org.springframework.data.annotation.Id
import org.springframework.data.mongodb.core.index.Indexed
import org.springframework.data.mongodb.core.mapping.Document

@Document(collection = "products")
data class ProductDocument(
    @Id
    val id: String? = null,

    val name: String = "",
    val description: String = "",
    val price: Int = 0,
    val stock: Int = 0,

    @Indexed
    val categoryId: String = "",
    val categoryName: String = ""
)