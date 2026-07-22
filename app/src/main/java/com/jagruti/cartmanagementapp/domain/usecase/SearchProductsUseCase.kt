package com.jagruti.cartmanagementapp.domain.usecase

import com.jagruti.cartmanagementapp.domain.repository.ProductRepository

class SearchProductsUseCase(private val repository: ProductRepository) {
    suspend operator fun invoke(query: String) = repository.searchProducts(query)
}