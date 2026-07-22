package com.jagruti.cartmanagementapp.data.remote.dto

import com.jagruti.cartmanagementapp.domain.model.Product

// data/remote/dto/ProductDto.kt
data class ProductListResponseDto(
    val products: List<ProductDto>,
    val total: Int,
    val skip: Int,
    val limit: Int
)

data class ProductDto(
    val id: Int,
    val title: String,
    val description: String? = null,
    val category: String? = null,
    val price: Double,
    val discountPercentage: Double? = null,
    val rating: Double? = null,
    val stock: Int? = null,
    val brand: String? = null,
    val thumbnail: String? = null,
    val images: List<String>? = null,
    val warrantyInformation: String? = null,
    val shippingInformation: String? = null,
    val returnPolicy: String? = null
)

fun ProductDto.toDomain() = Product(
    id = id,
    title = title,
    description = description.orEmpty(),
    category = category.orEmpty(),
    price = price,
    discountPercentage = discountPercentage ?: 0.0,
    rating = rating ?: 0.0,
    stock = stock ?: 0,
    brand = brand,
    thumbnail = thumbnail.orEmpty(),
    images = images ?: emptyList(),
    warrantyInformation = warrantyInformation.orEmpty(),
    shippingInformation = shippingInformation.orEmpty(),
    returnPolicy = returnPolicy.orEmpty()
)