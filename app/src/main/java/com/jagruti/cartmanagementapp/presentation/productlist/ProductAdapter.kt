package com.jagruti.cartmanagementapp.presentation.productlist

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.jagruti.cartmanagementapp.databinding.ItemProductBinding
import com.jagruti.cartmanagementapp.domain.model.Product

class ProductAdapter(private val onClick: (Product) -> Unit) :
    RecyclerView.Adapter<ProductAdapter.VH>() {

    private val items = mutableListOf<Product>()

    fun updateList(newList: List<Product>) {
        items.clear()
        items.addAll(newList)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val binding = ItemProductBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return VH(binding)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val product = items[position]
        holder.binding.tvTitle.text = product.title
        holder.binding.tvPrice.text = "₹${product.price}"
        Glide.with(holder.itemView).load(product.thumbnail).centerCrop().into(holder.binding.ivProduct)
        holder.binding.root.setOnClickListener { onClick(product) }
    }

    override fun getItemCount() = items.size

    class VH(val binding: ItemProductBinding) : RecyclerView.ViewHolder(binding.root)
}