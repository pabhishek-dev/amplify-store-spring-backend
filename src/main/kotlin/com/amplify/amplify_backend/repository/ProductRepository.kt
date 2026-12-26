package com.amplify.amplify_backend.repository

import com.amplify.amplify_backend.model.Product
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import org.springframework.stereotype.Repository

@Repository
interface ProductRepository: JpaRepository<Product, Int>{

    fun findByNameContainingIgnoreCase(name: String, pageable: Pageable): Page<Product>

    @Query("SELECT p FROM Product p JOIN FETCH p.category WHERE p.id = :id")
    fun findByIdWithCategory(@Param("id") id: Int): Product?

    @Query("SELECT p FROM Product p WHERE p.price BETWEEN :minPrice AND :maxPrice")
    fun findProductsByPriceRange(
        @Param("minPrice") minPrice: Int,
        @Param("maxPrice") maxPrice: Int,
        pageable: Pageable
    ): Page<Product>

}