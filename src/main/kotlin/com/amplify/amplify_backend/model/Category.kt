package com.amplify.amplify_backend.model

import com.fasterxml.jackson.annotation.JsonManagedReference
import jakarta.persistence.CascadeType
import jakarta.persistence.Entity
import jakarta.persistence.FetchType
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.OneToMany

@Entity
data class Category(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Int = 0,

    val name: String = "",

    @JsonManagedReference // Tells Jackson this is the parent side to serialize normally
    @OneToMany(
        mappedBy = "category",
        cascade = [CascadeType.PERSIST, CascadeType.MERGE],
        orphanRemoval = true,
        fetch = FetchType.LAZY
    )
    val products: MutableList<Product> = mutableListOf()
){
    fun addProduct(product: Product){
        products.add(product)
        product.category = this
    }
}

