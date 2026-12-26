package com.amplify.amplify_backend.service

import com.amplify.amplify_backend.CreateCategoryRequest
import com.amplify.amplify_backend.document.CategoryDocument
import com.amplify.amplify_backend.repository.CategoryRepository
import org.springframework.dao.DataIntegrityViolationException
import org.springframework.stereotype.Service

@Service
class CategoryService(
    private val categoryRepository: CategoryRepository
) {

    fun getAllCategories(): List<CategoryDocument> {
        return categoryRepository.findAll()
    }

    fun getCategoryById(id: String): CategoryDocument {
        return categoryRepository.findById(id)
            .orElseThrow { IllegalArgumentException("Category not found with id=$id") }
    }

    fun saveCategory(request: CreateCategoryRequest): CategoryDocument {
        val normalized = request.name.trim()
        require(normalized.isNotEmpty()) { "Category name must not be blank" }

        return try {
            categoryRepository.save(CategoryDocument(name = normalized))
        } catch (ex: DataIntegrityViolationException) {
            throw IllegalArgumentException("Category already exists: $normalized", ex)
        }
    }

    fun findOrCreateByName(rawName: String): CategoryDocument {
        val normalized = rawName.trim()
        require(normalized.isNotEmpty()) { "Category name must not be blank" }

        categoryRepository.findByNameIgnoreCase(normalized)?.let { return it }

        return try {
            categoryRepository.save(CategoryDocument(name = normalized))
        } catch (ex: DataIntegrityViolationException) {
            categoryRepository.findByNameIgnoreCase(normalized) ?: throw ex
        }
    }

    fun deleteCategory(id: String) {
        if (!categoryRepository.existsById(id)) {
            throw IllegalArgumentException("Category not found with id=$id")
        }
        categoryRepository.deleteById(id)
    }
}