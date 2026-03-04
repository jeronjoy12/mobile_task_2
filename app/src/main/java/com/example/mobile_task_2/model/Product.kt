package com.example.mobile_task_2.model // Ensure this matches your folder structure

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "products")
data class Product(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val itemName: String,
    val itemId: String,
    val price: Double,
    val tax: Double,
    val finalPrice: Double
)