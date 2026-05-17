package com.namma.homestay.data

data class Inquiry(
    val id: String = "",
    val ownerId: String = "",
    val travelerName: String = "",
    val message: String = "",
    val phone: String = "",
    val timestamp: Long = System.currentTimeMillis()
)
