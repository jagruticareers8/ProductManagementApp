package com.jagruti.cartmanagementapp.presentation.cart// presentation/cart/CartViewModel.kt
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jagruti.cartmanagementapp.cart.CartManager
import com.jagruti.cartmanagementapp.domain.model.CartItem
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

class CartViewModel : ViewModel() {

    val cartItems: StateFlow<List<CartItem>> = CartManager.cartItems.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )

    fun increaseQuantity(item: CartItem) =
        CartManager.updateQuantity(item.product.id, item.quantity + 1)

    fun decreaseQuantity(item: CartItem) =
        CartManager.updateQuantity(item.product.id, item.quantity - 1)

    fun removeItem(item: CartItem) = CartManager.removeFromCart(item.product.id)
}