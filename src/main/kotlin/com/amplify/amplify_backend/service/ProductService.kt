package com.amplify.amplify_backend.service

import com.amplify.amplify_backend.CreateProductRequest
import com.amplify.amplify_backend.model.Product
import com.amplify.amplify_backend.repository.CategoryRepository
import com.amplify.amplify_backend.repository.ProductRepository
import jakarta.transaction.Transactional
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service

@Service
class ProductService(
    private val productRepository: ProductRepository,
    private val categoryRepository: CategoryRepository
) {

    fun getProducts():List<Product> {
        return productRepository.findAll()
    }

    @Transactional
    fun createProduct(createProductRequest: CreateProductRequest): Product {
        val category = categoryRepository.findById(createProductRequest.categoryId)
            .orElseThrow{ IllegalArgumentException("Category not found") }

        /*
        * In case if we want to create product even there is no category available
        *
        *    .orElseGet {
                categoryRepository.save(Category(name = "Uncategorized"))
            }
        *
        * */

        val product = Product(
            name = createProductRequest.name,
            price = createProductRequest.price,
            stock = createProductRequest.stock,
            description = createProductRequest.description
        )

        category.addProduct(product)
        return productRepository.save(product)
    }

    @Transactional
    fun getFilteredProducts(search: String, pageable: Pageable): Page<Product> {
        return productRepository.findByNameContainingIgnoreCase(search, pageable)
    }

    fun updateProduct(product: Product) {
        productRepository.save(product)
    }

    fun deleteProduct(id: Int) {
        productRepository.deleteById(id)
    }
}