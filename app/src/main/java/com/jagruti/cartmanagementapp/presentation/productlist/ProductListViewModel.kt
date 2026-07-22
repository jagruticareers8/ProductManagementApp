package com.jagruti.cartmanagementapp.presentation.productlist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.jagruti.cartmanagementapp.data.repository.ProductRepositoryImpl
import com.jagruti.cartmanagementapp.domain.model.Product
import com.jagruti.cartmanagementapp.domain.usecase.GetProductsUseCase
import com.jagruti.cartmanagementapp.domain.usecase.SearchProductsUseCase
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class ProductListState {
    object Initial : ProductListState()
    data class Loading(val isFirstPage: Boolean) : ProductListState()
    data class Loaded(val products: List<Product>, val hasReachedEnd: Boolean) : ProductListState()
    data class Error(val message: String) : ProductListState()
}
sealed class SearchState {
    object Idle : SearchState()
    object Loading : SearchState()
    data class Loaded(val products: List<Product>) : SearchState()
    data class Error(val message: String) : SearchState()
}

class ProductListViewModel(
    private val getProductsUseCase: GetProductsUseCase,
    private val searchProductsUseCase: SearchProductsUseCase
) : ViewModel() {

    private val _state = MutableStateFlow<ProductListState>(ProductListState.Initial)
    val state: StateFlow<ProductListState> = _state.asStateFlow()

    private val _searchState = MutableStateFlow<SearchState>(SearchState.Idle)
    val searchState: StateFlow<SearchState> = _searchState.asStateFlow()

    private val allProducts = mutableListOf<Product>()
    private var currentSkip = 0
    private val pageLimit = 10
    private var totalProducts = Int.MAX_VALUE
    private var isLoadingPage = false
    private var searchJob: Job? = null

    init {
        loadFirstPage()
    }

    fun loadFirstPage() {
        allProducts.clear()
        currentSkip = 0
        totalProducts = Int.MAX_VALUE
        loadNextPage()
    }

    fun loadNextPage() {
        if (isLoadingPage || currentSkip >= totalProducts) return
        isLoadingPage = true

        viewModelScope.launch {
            _state.value = ProductListState.Loading(isFirstPage = currentSkip == 0)
            try {
                val (products, total) = getProductsUseCase(pageLimit, currentSkip)
                totalProducts = total
                allProducts.addAll(products)
                currentSkip += pageLimit
                _state.value = ProductListState.Loaded(
                    products = allProducts.toList(),
                    hasReachedEnd = currentSkip >= totalProducts
                )
            } catch (e: Exception) {
                _state.value = ProductListState.Error(e.message ?: "Failed to load products")
            } finally {
                isLoadingPage = false
            }
        }
    }

    fun onSearchQueryChanged(query: String) {
        searchJob?.cancel()
        if (query.isBlank()) {
            _searchState.value = SearchState.Idle
            return
        }
        searchJob = viewModelScope.launch {
            _searchState.value = SearchState.Loading
            delay(400)
            try {
                val results = searchProductsUseCase(query)
                _searchState.value = SearchState.Loaded(results)
            } catch (e: Exception) {
                _searchState.value = SearchState.Error(e.message ?: "Search failed")
            }
        }
    }

    fun clearSearch() {
        searchJob?.cancel()
        _searchState.value = SearchState.Idle
    }

    // Factory since we're manually injecting use cases (no Hilt/Koin)
    class Factory : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            val repository = ProductRepositoryImpl()
            @Suppress("UNCHECKED_CAST")
            return ProductListViewModel(
                GetProductsUseCase(repository),
                SearchProductsUseCase(repository)
            ) as T
        }
    }
}