package com.example.grocery

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.recyclerview.widget.RecyclerView
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class CartAdapter(
    private var list: List<CartItem>,
    private val dao: CartDao,
    private val scope: CoroutineScope
) : RecyclerView.Adapter<CartAdapter.CartViewHolder>() {

    class CartViewHolder(v: View) : RecyclerView.ViewHolder(v) {
        val name: TextView = v.findViewById(R.id.tvCartName)
        val price: TextView = v.findViewById(R.id.tvCartPrice)
        val count: TextView = v.findViewById(R.id.tvItemCount)
        val img: ImageView = v.findViewById(R.id.ivCartProd)
        val btnPlus: Button = v.findViewById(R.id.btnPlus)
        val btnMinus: Button = v.findViewById(R.id.btnMinus)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CartViewHolder {
        val v = LayoutInflater.from(parent.context).inflate(R.layout.items_cart, parent, false)
        return CartViewHolder(v)
    }

    override fun onBindViewHolder(holder: CartViewHolder, position: Int) {
        val item = list[position]
        holder.name.text = item.name
        holder.price.text = item.price
        holder.count.text = item.count.toString()
        holder.img.setImageResource(item.image)

        holder.btnPlus.setOnClickListener {
            item.count++
            scope.launch(Dispatchers.IO) { dao.insertOrUpdate(item) }
        }

        holder.btnMinus.setOnClickListener {
            if (item.count > 1) {
                item.count--
                scope.launch(Dispatchers.IO) { dao.insertOrUpdate(item) }
            } else {
                scope.launch(Dispatchers.IO) { dao.delete(item) }
            }
        }
    }

    override fun getItemCount() = list.size

    fun updateList(newList: List<CartItem>) {
        list = newList
        notifyDataSetChanged()
    }
}