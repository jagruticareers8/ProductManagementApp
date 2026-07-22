package com.jagruti.cartmanagementapp.presentation.details

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.bumptech.glide.Glide
import com.jagruti.cartmanagementapp.R
import com.jagruti.cartmanagementapp.cart.CartManager
import com.jagruti.cartmanagementapp.databinding.FragmentProductDetailsBinding
import com.jagruti.cartmanagementapp.domain.model.Product
import kotlinx.coroutines.launch

class ProductDetailsFragment: Fragment(R.layout.fragment_product_details) {

    private var _binding: FragmentProductDetailsBinding? = null
    private val binding get() = _binding!!

    private val viewModel: ProductDetailsViewModel by viewModels {
        ProductDetailsViewModel.Factory()
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentProductDetailsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val productId = arguments?.getInt("productId") ?: -1
        binding.toolbar.setNavigationOnClickListener { findNavController().navigateUp() }

        viewModel.loadProduct(productId)
        observeState()

        viewLifecycleOwner.lifecycleScope.launch {
            CartManager.cartItems.collect { items ->
                val count = items.sumOf { it.quantity }
//                binding.tvCartBadge.visibility = if (count > 0) View.VISIBLE else View.GONE
//                binding.tvCartBadge.text = count.toString()
            }
        }

        binding.btnAddToCart.setOnClickListener {
            findNavController().navigate(R.id.action_details_to_cart)
        }
    }

    private fun observeState() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.state.collect { state ->
                when (state) {
                    is ProductDetailsState.Loading -> {
                        binding.progressBar.visibility = View.VISIBLE
                        binding.contentGroup.visibility = View.GONE
                    }
                    is ProductDetailsState.Loaded -> {
                        binding.progressBar.visibility = View.GONE
                        binding.contentGroup.visibility = View.VISIBLE
                        bind(state.product)
                    }
                    is ProductDetailsState.Error -> {
                        binding.progressBar.visibility = View.GONE
                        Toast.makeText(context, state.message, Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }
    }

    private fun bind(product: Product) {
        Glide.with(this).load(product.thumbnail).into(binding.ivHero)
        binding.tvBrand.text = product.brand ?: product.category
        binding.tvTitle.text = product.title
        binding.tvDescription.text = product.description
        binding.ratingBar.rating = product.rating.toFloat()
//        binding.tvRating.text = "${product.rating}"

        val discounted = product.price - (product.price * product.discountPercentage / 100)
        binding.tvOriginalPrice.text = "₹${product.price}"
        binding.tvOriginalPrice.paintFlags = binding.tvOriginalPrice.paintFlags or android.graphics.Paint.STRIKE_THRU_TEXT_FLAG
        binding.tvDiscountedPrice.text = "₹%.2f".format(discounted)
//        binding.tvDiscount.text = "${product.discountPercentage}% off"
        binding.tvStock.text = if (product.stock > 0) "In Stock" else "Out of Stock"

        binding.btnAddToCart.setOnClickListener {
            viewModel.addToCart(product)
            Toast.makeText(context, "Added to cart", Toast.LENGTH_SHORT).show()
        }

        binding.btnBuyNow.setOnClickListener {
            viewModel.addToCart(product)
            findNavController().navigate(R.id.action_details_to_cart)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}