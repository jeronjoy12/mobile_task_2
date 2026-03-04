package com.example.mobile_task_2.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.mobile_task_2.databinding.ItemProductBinding
import com.example.mobile_task_2.model.Product

class ProductAdapter(
    private var products: List<Product>,
    private val onItemClick: (Product) -> Unit // 1. NEW: Click listener parameter
) : RecyclerView.Adapter<ProductAdapter.ProductViewHolder>() {

    class ProductViewHolder(val binding: ItemProductBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProductViewHolder {
        val binding = ItemProductBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ProductViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ProductViewHolder, position: Int) {
        val product = products[position]
        holder.binding.apply {
            tvItemName.text = product.itemName
            tvItemId.text = "ID: ${product.itemId}"
            tvPriceDetails.text = "Price: ${product.price} | Tax: ${product.tax}%"
            tvFinalPrice.text = "Total: ${String.format("%.2f", product.finalPrice)}"

            // 2. NEW: Trigger the click listener when the row is tapped
            root.setOnClickListener {
                onItemClick(product)
            }
        }
    }

    override fun getItemCount(): Int = products.size

    fun updateList(newList: List<Product>) {
        products = newList
        notifyDataSetChanged()
    }
}