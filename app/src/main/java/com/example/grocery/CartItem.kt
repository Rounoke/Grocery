package com.example.grocery

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "cart_table")
data class CartItem(
    @PrimaryKey val name: String,
    val price: String,
    val quantity: String,
    val image: Int,
    var count: Int = 1
)
