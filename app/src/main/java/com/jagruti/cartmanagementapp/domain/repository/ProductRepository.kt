package com.jagruti.cartmanagementapp.domain.repository

import com.jagruti.cartmanagementapp.domain.model.Product

interface ProductRepository {
    suspend fun getProducts(limit: Int, skip: Int): Pair<List<Product>, Int> // products, total
    suspend fun searchProducts(query: String): List<Product>
    suspend fun getProductById(id: Int): Product
}