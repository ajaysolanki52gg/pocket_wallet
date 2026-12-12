package com.solanki.myapplication.data.model

data class CategorySum(
    val category: String,
    val total: Double,
    val parentCategory: String? = null
)
