package com.jagruti.cartmanagementapp.presentation.cart

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.jagruti.cartmanagementapp.R
import com.jagruti.cartmanagementapp.databinding.FragmentCartBinding
import kotlinx.coroutines.launch

class CartFragment: Fragment(R.layout.fragment_cart) {

    private var _binding: FragmentCartBinding? = null
    private val binding get() = _binding!!

    private val viewModel: CartViewModel by viewModels()  // no Factory needed — default no-arg constructor

    private lateinit var adapter: CartAdapter

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentCartBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.toolbar.setNavigationOnClickListener { findNavController().navigateUp() }

        adapter = CartAdapter(
            onIncrease = { viewModel.increaseQuantity(it) },
            onDecrease = { viewModel.decreaseQuantity(it) },
            onRemove = { viewModel.removeItem(it) }
        )
        binding.rvCart.layoutManager = LinearLayoutManager(requireContext())
        binding.rvCart.adapter = adapter

        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.cartItems.collect { items ->
                adapter.updateList(items)
                val isEmpty = items.isEmpty()
                binding.emptyState.visibility = if (isEmpty) View.VISIBLE else View.GONE
                binding.rvCart.visibility = if (isEmpty) View.GONE else View.VISIBLE
                binding.bottomBar.visibility = if (isEmpty) View.GONE else View.VISIBLE

                val subtotal = items.sumOf { it.totalPrice }
                val totalItems = items.sumOf { it.quantity }
                binding.tvSubtotal.text = "Subtotal (%d item%s): ₹%.2f".format(
                    totalItems, if (totalItems == 1) "" else "s", subtotal
                )
            }
        }

        binding.btnCheckout.setOnClickListener {
            Toast.makeText(context, "Proceeding to checkout...", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}