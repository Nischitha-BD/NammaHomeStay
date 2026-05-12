package com.example.nammahomestay

data class Homestay(
    val id: String = "",
    val name: String = "",
    val location: String = "",
    val price: String = "0",
    val rating: Double = 0.0,
    val imageUrl: String = "",
    val timestamp: Long = 0,
    var isWishlisted: Boolean = false,
    val popularity: Int = 0
)
