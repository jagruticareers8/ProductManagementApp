package com.jagruti.cartmanagementapp.data.repository

import com.jagruti.cartmanagementapp.data.remote.ApiService
import com.jagruti.cartmanagementapp.data.remote.RetrofitInstance
import com.jagruti.cartmanagementapp.data.remote.dto.toDomain
import com.jagruti.cartmanagementapp.domain.model.Product
import com.jagruti.cartmanagementapp.domain.repository.ProductRepository

class ProductRepositoryImpl(
    private val api: ApiService = RetrofitInstance.api
) : ProductRepository {

    override suspend fun getProducts(limit: Int, skip: Int): Pair<List<Product>, Int> {
        val response = api.getProducts(limit, skip)
        return response.products.map { it.toDomain() } to response.total
    }

    override suspend fun searchProducts(query: String): List<Product> {
        return api.searchProducts(query).products.map { it.toDomain() }
    }

    override suspend fun getProductById(id: Int): Product {
        return api.getProductById(id).toDomain()
    }
}