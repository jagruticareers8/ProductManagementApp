package com.jagruti.cartmanagementapp.presentation.cart

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.jagruti.cartmanagementapp.databinding.ItemCartBinding
import com.jagruti.cartmanagementapp.domain.model.CartItem

class CartAdapter(
    private val onIncrease: (CartItem) -> Unit,
    private val onDecrease: (CartItem) -> Unit,
    private val onRemove: (CartItem) -> Unit
) : RecyclerView.Adapter<CartAdapter.VH>() {

    private val items = mutableListOf<CartItem>()

    fun updateList(newList: List<CartItem>) {
        items.clear()
        items.addAll(newList)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val binding = ItemCartBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return VH(binding)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val item = items[position]
        holder.binding.tvTitle.text = item.product.title
        holder.binding.tvPrice.text = "₹${item.product.price}"
        holder.binding.tvQuantity.text = item.quantity.toString()
        Glide.with(holder.itemView).load(item.product.thumbnail).into(holder.binding.ivProduct)

        holder.binding.btnIncrease.setOnClickListener { onIncrease(item) }
        holder.binding.btnDecrease.setOnClickListener { onDecrease(item) }
        holder.binding.tvRemove.setOnClickListener { onRemove(item) }
    }

    override fun getItemCount() = items.size

    class VH(val binding: ItemCartBinding) : RecyclerView.ViewHolder(binding.root)
}