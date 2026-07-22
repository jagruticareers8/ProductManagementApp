package com.jagruti.cartmanagementapp.domain.usecase

import com.jagruti.cartmanagementapp.domain.repository.ProductRepository

class GetProductDetailsUseCase(private val repository: ProductRepository) {
    suspend operator fun invoke(id: Int) = repository.getProductById(id)
}