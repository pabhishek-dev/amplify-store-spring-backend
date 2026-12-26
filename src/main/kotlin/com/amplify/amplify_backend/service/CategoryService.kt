package com.amplify.amplify_backend.service

import com.amplify.amplify_backend.CreateCategoryRequest
import com.amplify.amplify_backend.model.Category
import com.amplify.amplify_backend.repository.CategoryRepository
import org.springframework.stereotype.Service

@Service
class CategoryService(
    private val categoryRepository: CategoryRepository
) {

    fun saveCategory(category: CreateCategoryRequest){

        val category = Category(
            name = category.name
        )
        categoryRepository.save(category)
    }
}