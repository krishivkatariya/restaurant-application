package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val username: String,
    val passwordHash: String,
    val fullName: String,
    val phone: String,
    val email: String,
    val isAdmin: Boolean = false,
    val isApproved: Boolean = true,
    val isManager: Boolean = false,
    val status: String = "Approved",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "menu_items")
data class MenuItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val category: String, // Soups, Starters, Punjabi, Chinese, South Indian, Biryani
    val price: Double,
    val description: String,
    val imageUrl: String,
    val isVeg: Boolean = true,
    val kcal: Int = 150,
    val isBestSeller: Boolean = false
)

@Entity(tableName = "reservations")
data class ReservationEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val username: String,
    val fullName: String,
    val phone: String,
    val email: String,
    val guestCount: String,
    val date: String,
    val timeSlot: String,
    val occasion: String,
    val status: String = "Pending", // Pending, Confirmed, Seated, Cancelled, Checked-in
    val tableNumber: String = ""
)

@Entity(tableName = "messages")
data class ContactMessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val email: String,
    val phone: String,
    val message: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "user_reviews")
data class UserReviewEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val rating: Int, // 1 to 5 stars
    val reviewText: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "orders")
data class OrderEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val customerName: String,
    val tableNumber: String,
    val itemsSummary: String, // e.g. "Bajra Rotlo x2, Roasted Tomato Basil Cream x1"
    val totalPrice: Double,
    val timestamp: Long = System.currentTimeMillis(),
    val status: String = "Pending", // Pending, Kitchen Preparing, In Transit, Served, Completed
    val notes: String = ""
)

