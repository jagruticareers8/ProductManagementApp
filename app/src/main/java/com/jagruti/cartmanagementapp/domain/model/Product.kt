package com.jagruti.cartmanagementapp.domain.model

data class Product(
    val id: Int,
    val title: String,
    val description: String = "",
    val category: String = "",
    val price: Double,
    val discountPercentage: Double = 0.0,
    val rating: Double = 0.0,
    val stock: Int = 0,
    val brand: String? = null,
    val thumbnail: String = "",
    val images: List<String> = emptyList(),
    val warrantyInformation: String = "",
    val shippingInformation: String = "",
    val returnPolicy: String = ""
)