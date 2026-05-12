package com.example.nammahomestay

data class Inquiry(
    val name: String = "",
    val phone: String = "",
    val message: String = "",
    val numGuests: String = "",
    val roomType: String = "",
    val checkInDate: String = "",
    val checkOutDate: String = "",
    val timestamp: Long = System.currentTimeMillis()
)
