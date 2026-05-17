package com.namma.homestay.data

data class Menu(
    val ownerId: String = "",
    val breakfast: String = "",
    val lunch: String = "",
    val dinner: String = "",
    val specialDish: String = "",
    val price: Double = 0.0,
    val aiDescription: String = "",
    val updatedAt: Long = System.currentTimeMillis()
)
