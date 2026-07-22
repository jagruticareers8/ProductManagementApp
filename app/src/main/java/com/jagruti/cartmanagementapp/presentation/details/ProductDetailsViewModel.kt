package com.jagruti.cartmanagementapp.presentation.details// presentation/details/ProductDetailsViewModel.kt
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.jagruti.cartmanagementapp.cart.CartManager
import com.jagruti.cartmanagementapp.data.repository.ProductRepositoryImpl
import com.jagruti.cartmanagementapp.domain.model.Product
import com.jagruti.cartmanagementapp.domain.usecase.GetProductDetailsUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class ProductDetailsState {
    object Loading : ProductDetailsState()
    data class Loaded(val product: Product) : ProductDetailsState()
    data class Error(val message: String) : ProductDetailsState()
}

class ProductDetailsViewModel(
    private val getProductDetailsUseCase: GetProductDetailsUseCase
) : ViewModel() {

    private val _state = MutableStateFlow<ProductDetailsState>(ProductDetailsState.Loading)
    val state: StateFlow<ProductDetailsState> = _state.asStateFlow()

    fun loadProduct(id: Int) {
        viewModelScope.launch {
            _state.value = ProductDetailsState.Loading
            try {
                val product = getProductDetailsUseCase(id)
                _state.value = ProductDetailsState.Loaded(product)
            } catch (e: Exception) {
                _state.value = ProductDetailsState.Error(e.message ?: "Failed to load product")
            }
        }
    }

    fun addToCart(product: Product) = CartManager.addToCart(product)

    class Factory : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            @Suppress("UNCHECKED_CAST")
            return ProductDetailsViewModel(
                GetProductDetailsUseCase(ProductRepositoryImpl())
            ) as T
        }
    }
}