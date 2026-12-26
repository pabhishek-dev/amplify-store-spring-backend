package com.amplify.amplify_backend

data class CreateProductRequest(
    val categoryId: String,
    val name: String,
    val price:Int,
    val description: String = "",
    val stock:Int
)
