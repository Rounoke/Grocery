package com.example.grocery

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class ReceiptAdapter(private val items: List<CartItem>) :
    RecyclerView.Adapter<ReceiptAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val name: TextView = view.findViewById(R.id.tvReceiptItemName)
        val price: TextView = view.findViewById(R.id.tvReceiptItemPrice)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_receipt, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = items[position]
        val unitPrice = item.price.replace(Regex("[^0-9]"), "").toIntOrNull() ?: 0
        holder.name.text = "${item.name} x ${item.count}"
        holder.price.text = "₹${unitPrice * item.count}"
    }

    override fun getItemCount() = items.size
}