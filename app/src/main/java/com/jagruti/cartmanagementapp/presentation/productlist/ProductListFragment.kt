package com.jagruti.cartmanagementapp.presentation.productlist

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.widget.addTextChangedListener
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.jagruti.cartmanagementapp.R
import com.jagruti.cartmanagementapp.cart.CartManager
import com.jagruti.cartmanagementapp.databinding.FragmentProductListBinding
import kotlinx.coroutines.launch

class ProductListFragment : Fragment(R.layout.fragment_product_list) {

    private var _binding: FragmentProductListBinding? = null
    private val binding get() = _binding!!

    private val viewModel: ProductListViewModel by viewModels {
        ProductListViewModel.Factory()
    }

    private lateinit var productAdapter: ProductAdapter
    private lateinit var searchAdapter: ProductAdapter

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentProductListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupToolbar()
        setupRecyclerViews()
        setupSearchBar()
        observeState()
        observeCartBadge()
        // no need to call loadFirstPage() manually — it's called in ViewModel's init{}
        // and survives config changes automatically since it's a ViewModel
    }

    private fun setupToolbar() {
        binding.ivCart.setOnClickListener {
            findNavController().navigate(R.id.action_productList_to_cart)
        }
    }

    private fun setupRecyclerViews() {
        productAdapter = ProductAdapter { product -> navigateToDetails(product.id) }
        binding.rvProducts.apply {
            layoutManager = GridLayoutManager(requireContext(), 2)
            adapter = productAdapter
            addOnScrollListener(object : RecyclerView.OnScrollListener() {
                override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                    super.onScrolled(recyclerView, dx, dy)
                    val lm = recyclerView.layoutManager as GridLayoutManager
                    val visibleItemCount = lm.childCount
                    val totalItemCount = lm.itemCount
                    val firstVisible = lm.findFirstVisibleItemPosition()

                    if (dy > 0 && (visibleItemCount + firstVisible) >= totalItemCount - 4) {
                        viewModel.loadNextPage()
                    }
                }
            })
        }

        searchAdapter = ProductAdapter { product -> navigateToDetails(product.id) }
        binding.rvSearchResults.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = searchAdapter
        }
    }

    private fun setupSearchBar() {
        binding.etSearch.addTextChangedListener { text ->
            val query = text.toString()
            if (query.isBlank()) {
                binding.rvSearchResults.visibility = View.GONE
                binding.rvProducts.visibility = View.VISIBLE
                viewModel.clearSearch()
            } else {
                binding.rvSearchResults.visibility = View.VISIBLE
                binding.rvProducts.visibility = View.GONE
                viewModel.onSearchQueryChanged(query)
            }
        }
    }

    private fun navigateToDetails(productId: Int) {
        val bundle = Bundle().apply { putInt("productId", productId) }
        findNavController().navigate(R.id.action_productList_to_details, bundle)
    }

    private fun observeState() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.state.collect { state ->
                when (state) {
                    is ProductListState.Loading -> {
                        if (state.isFirstPage) binding.progressBarFullScreen.visibility = View.VISIBLE
                        else binding.progressBarPagination.visibility = View.VISIBLE
                    }
                    is ProductListState.Loaded -> {
                        binding.progressBarFullScreen.visibility = View.GONE
                        binding.progressBarPagination.visibility = View.GONE
                        productAdapter.updateList(state.products)
                    }
                    is ProductListState.Error -> {
                        binding.progressBarFullScreen.visibility = View.GONE
                        binding.progressBarPagination.visibility = View.GONE
                        Toast.makeText(context, state.message, Toast.LENGTH_SHORT).show()
                    }
                    ProductListState.Initial -> Unit
                }
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.searchState.collect { state ->
                when (state) {
                    is SearchState.Loading -> binding.progressBarSearch.visibility = View.VISIBLE
                    is SearchState.Loaded -> {
                        binding.progressBarSearch.visibility = View.GONE
                        searchAdapter.updateList(state.products)
                    }
                    is SearchState.Error -> {
                        binding.progressBarSearch.visibility = View.GONE
                        Toast.makeText(context, state.message, Toast.LENGTH_SHORT).show()
                    }
                    SearchState.Idle -> binding.progressBarSearch.visibility = View.GONE
                }
            }
        }
    }

    private fun observeCartBadge() {
        viewLifecycleOwner.lifecycleScope.launch {
            CartManager.cartItems.collect { items ->
                val count = items.sumOf { it.quantity }
                binding.tvCartBadge.visibility = if (count > 0) View.VISIBLE else View.GONE
                binding.tvCartBadge.text = count.toString()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
        // No manual scope.cancel() needed — viewModelScope is
        // cancelled automatically by the Architecture Components lifecycle
    }
}