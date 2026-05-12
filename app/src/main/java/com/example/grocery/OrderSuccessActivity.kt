package com.example.grocery

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.activity.ComponentActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.random.Random

class OrderSuccessActivity : ComponentActivity() {

    private lateinit var tvOrderID: TextView
    private lateinit var tvDeliveryTime: TextView
    private lateinit var tvTotal: TextView
    private lateinit var rvReceipt: RecyclerView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_order_success)

        tvOrderID = findViewById<TextView>(R.id.tvOrderID)
        tvDeliveryTime = findViewById<TextView>(R.id.tvDeliveryTime)
        tvTotal = findViewById<TextView>(R.id.tvFinalBillTotal)
        rvReceipt = findViewById<RecyclerView>(R.id.rvReceiptItems)
        val btnHome = findViewById<Button>(R.id.btnBackHome)

        // 1. Generate Random 10-Digit Alphanumeric ID
        tvOrderID.text = "Order ID: #${generateRandomID()}"

        val db = AppDatabase.getDatabase(this)

        lifecycleScope.launch {
            // 2. Fetch data from Room before we clear it
            val cartItems = withContext(Dispatchers.IO) {
                db.cartDao().getAllCartItemsSync()
            }

            // 3. Set up the Receipt RecyclerView
            rvReceipt.layoutManager = LinearLayoutManager(this@OrderSuccessActivity)
            rvReceipt.adapter = ReceiptAdapter(cartItems)

            if (cartItems.isNotEmpty()) {
                rvReceipt.adapter = ReceiptAdapter(cartItems)
                calculateFinalReceipt(cartItems, tvDeliveryTime, tvTotal)
            }

            // 4. Calculate Delivery Time and Bill
            calculateFinalReceipt(cartItems, tvDeliveryTime, tvTotal)

            // 5. CLEAR ROOM DATABASE (Empty the cart)
            withContext(Dispatchers.IO) {
                db.cartDao().clearCart()
            }
        }

        // 6. Return Home & Clear Activity Stack
        btnHome.setOnClickListener {
            val intent = Intent(this, HomeActivity::class.java)
            // This prevents the user from clicking 'Back' to return to the Success screen
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
        }
    }

    private fun generateRandomID(): String {
        val chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789"
        return (1..10)
            .map { Random.nextInt(0, chars.length) }
            .map(chars::get)
            .joinToString("")
    }

    private fun calculateFinalReceipt(items: List<CartItem>, tvTime: TextView, tvTotal: TextView) {
        var itemsSubtotal = 0

        for (item in items) {
            val price = item.price.replace(Regex("[^0-9]"), "").toIntOrNull() ?: 0
            itemsSubtotal += (price * item.count)
        }

        // Logic for Delivery Time
        val timeEstimate = when {
            items.size <= 3 -> "10 Minutes"
            items.size <= 6 -> "20 Minutes"
            else -> "40 Minutes"
        }
        tvTime.text = "Estimated Delivery: $timeEstimate"

        // Final Math (Matching your Cart logic)
        val deliveryCharge = 25
        val handlingCharge = if (itemsSubtotal > 199) 4 else 2
        val grandTotal = itemsSubtotal + deliveryCharge + handlingCharge

        tvTotal.text = "Total Paid: ₹$grandTotal"
    }
}