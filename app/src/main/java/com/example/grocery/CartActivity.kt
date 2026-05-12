package com.example.grocery

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import kotlinx.coroutines.launch

class CartActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_cart)

        val rv = findViewById<RecyclerView>(R.id.rvCartItems)
        val btnCheckout = findViewById<Button>(R.id.btnCheckout)
        val tvItemsTotal = findViewById<TextView>(R.id.tvItemsTotal)
        val tvHandling = findViewById<TextView>(R.id.tvHandlingCharge)
        val tvGrandTotal = findViewById<TextView>(R.id.tvGrandTotal)

        rv.layoutManager = LinearLayoutManager(this) //Cart Items Manager

        val db = AppDatabase.getDatabase(this)
        val adapter = CartAdapter(emptyList(), db.cartDao(), lifecycleScope)
        rv.adapter = adapter

        lifecycleScope.launch {
            db.cartDao().getAllCartItems().collect { items ->
                adapter.updateList(items)
                calculateBill(items, tvItemsTotal, tvHandling, tvGrandTotal)
            }
        }

        btnCheckout.setOnClickListener {
        // Payment gateway or Checkout Screen

            val intent = Intent(this, CheckoutActivity::class.java)
            startActivity(intent)
        }
    }

    private fun calculateBill(items: List<CartItem>, tvItems: TextView, tvHand: TextView, tvGrand: TextView) {
        var subtotal = 0

        for (item in items) {
            // Extract numbers from "₹180" string
            val priceValue = item.price.replace(Regex("[^0-9]"), "").toIntOrNull() ?: 0
            subtotal += (priceValue * item.count)
        }

        val deliveryCharge = 25
        val handlingCharge = if (subtotal > 199) 4 else 2
        val totalAmount = subtotal + deliveryCharge + handlingCharge

        tvItems.text = "₹$subtotal"
        tvHand.text = "₹$handlingCharge"
        tvGrand.text = "₹$totalAmount"
    }
}