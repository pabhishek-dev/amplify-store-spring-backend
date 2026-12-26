package com.amplify.amplify_backend.controller

import com.amplify.amplify_backend.CreateCategoryRequest
import com.amplify.amplify_backend.service.CategoryService
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/v1")
class CategoryController(
    private val categoryService: CategoryService
) {

    @PostMapping("/category")
    fun insertCategory(@RequestBody category: CreateCategoryRequest){
        categoryService.saveCategory(category)
    }

}