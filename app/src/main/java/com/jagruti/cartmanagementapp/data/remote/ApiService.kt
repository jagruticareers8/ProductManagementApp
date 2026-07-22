package com.jagruti.cartmanagementapp.data.remote

import com.jagruti.cartmanagementapp.data.remote.dto.ProductDto
import com.jagruti.cartmanagementapp.data.remote.dto.ProductListResponseDto
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface ApiService {

    @GET("products")
    suspend fun getProducts(
        @Query("limit") limit: Int,
        @Query("skip") skip: Int,
        @Query("select") select: String = "title,price,thumbnail"
    ): ProductListResponseDto

    @GET("products/search")
    suspend fun searchProducts(@Query("q") query: String): ProductListResponseDto

    @GET("products/{id}")
    suspend fun getProductById(@Path("id") id: Int): ProductDto
}