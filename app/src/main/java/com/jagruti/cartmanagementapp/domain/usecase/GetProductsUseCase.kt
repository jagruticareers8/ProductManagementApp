package com.jagruti.cartmanagementapp.domain.usecase

import com.jagruti.cartmanagementapp.domain.repository.ProductRepository

class GetProductsUseCase(private val repository: ProductRepository) {
    suspend operator fun invoke(limit: Int, skip: Int) = repository.getProducts(limit, skip)
}