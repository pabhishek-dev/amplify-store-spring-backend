package com.amplify.amplify_backend.controller

import com.amplify.amplify_backend.CreateProductRequest
import com.amplify.amplify_backend.model.Product
import com.amplify.amplify_backend.service.ProductService
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/v1")
class ProductController(
    private val productService: ProductService
) {
    @GetMapping("/products")
    fun getProducts(): List<Product>{
        return productService.getProducts()
    }

    @PostMapping("/products")
    fun insertProduct(@RequestBody product: CreateProductRequest){
        productService.createProduct(product)
    }

    @PutMapping("/products")
    fun updateProduct(@RequestBody product: Product){
        productService.updateProduct(product)
    }

    @DeleteMapping("/products")
    fun deleteProducts(@RequestParam id: Int){
        productService.deleteProduct(id)
    }
}