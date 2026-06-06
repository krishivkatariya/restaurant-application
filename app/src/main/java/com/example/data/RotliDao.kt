package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface RotliDao {

    // --- Users ---
    @Query("SELECT * FROM users WHERE username = :username LIMIT 1")
    suspend fun getUserByUsername(username: String): UserEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: UserEntity)

    @Query("SELECT * FROM users ORDER BY username ASC")
    fun getAllUsers(): Flow<List<UserEntity>>

    @Query("DELETE FROM users WHERE username = :username")
    suspend fun deleteUserByUsername(username: String)

    // --- Menu Items ---
    @Query("SELECT * FROM menu_items ORDER BY category, id")
    fun getAllMenuItems(): Flow<List<MenuItemEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMenuItem(item: MenuItemEntity)

    @Update
    suspend fun updateMenuItem(item: MenuItemEntity)

    @Delete
    suspend fun deleteMenuItem(item: MenuItemEntity)

    @Query("SELECT COUNT(*) FROM menu_items")
    suspend fun getMenuItemCount(): Int

    @Query("SELECT COUNT(*) FROM user_reviews")
    suspend fun getReviewCount(): Int

    // --- Reservations ---
    @Query("SELECT * FROM reservations ORDER BY date DESC, timeSlot DESC")
    fun getAllReservations(): Flow<List<ReservationEntity>>

    @Query("SELECT * FROM reservations WHERE username = :username ORDER BY date DESC")
    fun getReservationsByUser(username: String): Flow<List<ReservationEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReservation(reservation: ReservationEntity)

    @Update
    suspend fun updateReservation(reservation: ReservationEntity)

    @Query("UPDATE reservations SET status = :status, tableNumber = :tableNumber WHERE id = :id")
    suspend fun updateReservationStatusAndTable(id: Int, status: String, tableNumber: String)

    @Query("DELETE FROM reservations WHERE id = :id")
    suspend fun deleteReservationById(id: Int)

    // --- Contact Messages ---
    @Query("SELECT * FROM messages ORDER BY timestamp DESC")
    fun getAllMessages(): Flow<List<ContactMessageEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: ContactMessageEntity)

    @Delete
    suspend fun deleteMessage(message: ContactMessageEntity)

    // --- User Reviews ---
    @Query("SELECT * FROM user_reviews ORDER BY timestamp DESC")
    fun getAllReviews(): Flow<List<UserReviewEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReview(review: UserReviewEntity)

    @Delete
    suspend fun deleteReview(review: UserReviewEntity)

    // --- Orders ---
    @Query("SELECT * FROM orders ORDER BY timestamp DESC")
    fun getAllOrders(): Flow<List<OrderEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrder(order: OrderEntity)

    @Delete
    suspend fun deleteOrder(order: OrderEntity)

    @Query("SELECT COUNT(*) FROM orders")
    suspend fun getOrderCount(): Int
}
