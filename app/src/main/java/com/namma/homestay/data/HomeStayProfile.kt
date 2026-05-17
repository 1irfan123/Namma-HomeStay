package com.namma.homestay.data

data class HomeStayProfile(
    val ownerId: String = "",
    val name: String = "",
    val location: String = "",
    val dailyRate: Double = 0.0,
    val facilities: String = "",
    val roomPhotoUrl: String = "",
    val bathroomPhotoUrl: String = "",
    val farmPhotoUrl: String = "",
    val cleanRooms: Boolean = false,
    val hygienicFood: Boolean = false,
    val safeDrinkingWater: Boolean = false,
    val parkingAvailable: Boolean = false,
    val familyFriendly: Boolean = false,
    val updatedAt: Long = System.currentTimeMillis()
)
