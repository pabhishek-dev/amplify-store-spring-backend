package com.amplify.amplify_backend.service

import com.amplify.amplify_backend.CreateProductRequest
import com.amplify.amplify_backend.document.ProductDocument
import com.amplify.amplify_backend.repository.CategoryRepository
import com.amplify.amplify_backend.repository.ProductRepository
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service

@Service
class ProductService(
    private val productRepository: ProductRepository,
    private val categoryRepository: CategoryRepository
) {

    fun getProducts(): List<ProductDocument> {
        return productRepository.findAll()
    }

    fun createProduct(request: CreateProductRequest): ProductDocument {
        val category = categoryRepository.findById(request.categoryId)
            .orElseThrow { IllegalArgumentException("Category not found with id=${request.categoryId}") }

        val product = ProductDocument(
            name = request.name,
            description = request.description,
            price = request.price,
            stock = request.stock,
            categoryId = category.id.orEmpty(),
            categoryName = category.name
        )

        return productRepository.save(product)
    }

    fun getFilteredProducts(search: String, pageable: Pageable): Page<ProductDocument> {
        return productRepository.findByNameContainingIgnoreCase(search, pageable)
    }

    fun updateProduct(product: ProductDocument): ProductDocument {
        require(!product.id.isNullOrBlank()) { "Product id is required for update" }
        return productRepository.save(product)
    }

    fun deleteProduct(id: String) {
        if (!productRepository.existsById(id)) {
            throw IllegalArgumentException("Product not found with id=$id")
        }
        productRepository.deleteById(id)
    }
}