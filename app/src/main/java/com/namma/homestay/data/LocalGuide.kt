package com.namma.homestay.data

data class LocalGuide(
    val id: String = "",
    val ownerId: String = "",
    val placeName: String = "",
    val category: String = "",
    val description: String = "",
    val imageUrl: String = "",
    val distance: String = "",
    val createdAt: Long = System.currentTimeMillis()
)
