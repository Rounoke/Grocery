package com.example.grocery

data class Product(
    val name: String,
    val image: Int, // Drawable ID
    val price: String,    // e.g., "₹45"
    val quantity: String  // e.g., "1 kg" or "500 ml"
)
