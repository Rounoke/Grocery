package com.example.grocery

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

// 1. The Interface
interface OnCartChangedListener {
    fun onProductAdded(product: Product)
}

class ProductAdapter(
    private val productList: List<Product>,
    private val listener: OnCartChangedListener
) : RecyclerView.Adapter<ProductAdapter.ProductViewHolder>() {

    // 2. ViewHolder: Finds the views in your item_product.xml
    class ProductViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val img: ImageView = itemView.findViewById(R.id.ivProduct)
        val name: TextView = itemView.findViewById(R.id.tvProductName)
        val price: TextView = itemView.findViewById(R.id.tvPrice)
        val quantity: TextView = itemView.findViewById(R.id.tvQuantity)
        val btnAdd: Button = itemView.findViewById(R.id.btnAddToCart)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProductViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_product, parent, false)
        return ProductViewHolder(view)
    }

    override fun onBindViewHolder(holder: ProductViewHolder, position: Int) {
        val product = productList[position]

        // Bind data to views
        holder.name.text = product.name
        holder.price.text = product.price
        holder.quantity.text = product.quantity
        holder.img.setImageResource(product.image)

        // 3. The Click Listener: This is what sends the product back to HomeActivity
        holder.btnAdd.setOnClickListener {
            // This is where 'product' is passed to the listener
            listener.onProductAdded(product)
        }
    }

    override fun getItemCount(): Int = productList.size
}