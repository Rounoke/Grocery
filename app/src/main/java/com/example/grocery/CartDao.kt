package com.example.grocery

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface CartDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdate(item: CartItem)

    @Query("SELECT * FROM cart_table")
    fun getAllCartItems(): Flow<List<CartItem>>

    @Delete
    suspend fun delete(item: CartItem)

    @Query("SELECT * FROM cart_table")
    fun getAllCartItemsSync(): List<CartItem> // Non-flow version for one-time read

    @Query("DELETE FROM cart_table")
    suspend fun clearCart()
}
