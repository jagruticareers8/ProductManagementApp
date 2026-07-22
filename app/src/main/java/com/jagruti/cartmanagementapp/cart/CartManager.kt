package com.jagruti.cartmanagementapp.cart

import com.jagruti.cartmanagementapp.domain.model.CartItem
import com.jagruti.cartmanagementapp.domain.model.Product
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

object CartManager {
    private val _cartItems = MutableStateFlow<List<CartItem>>(emptyList())
    val cartItems: StateFlow<List<CartItem>> = _cartItems.asStateFlow()

    fun addToCart(product: Product) {
        val current = _cartItems.value.toMutableList()
        val existingIndex = current.indexOfFirst { it.product.id == product.id }

        if (existingIndex != -1) {
            current[existingIndex] = current[existingIndex].copy(
                quantity = current[existingIndex].quantity + 1
            )
        } else {
            current.add(CartItem(product, 1))
        }
        _cartItems.value = current
    }

    fun updateQuantity(productId: Int, quantity: Int) {
        val current = _cartItems.value.toMutableList()
        val index = current.indexOfFirst { it.product.id == productId }
        if (index != -1) {
            if (quantity <= 0) {
                current.removeAt(index)
            } else {
                current[index] = current[index].copy(quantity = quantity)
            }
            _cartItems.value = current
        }
    }

    fun removeFromCart(productId: Int) {
        _cartItems.value = _cartItems.value.filterNot { it.product.id == productId }
    }

    fun getTotalPrice(): Double = _cartItems.value.sumOf { it.totalPrice }
    fun getTotalItems(): Int = _cartItems.value.sumOf { it.quantity }
}