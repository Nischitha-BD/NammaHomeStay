package com.example.nammahomestay

data class Inquiry(
    val id: String = "",
    val travelerId: String = "",
    val homestayId: String = "",
    val homestayName: String = "",
    val name: String = "",
    val phone: String = "",
    val message: String = "",
    val numGuests: String = "",
    val roomType: String = "",
    val checkInDate: String = "",
    val checkOutDate: String = "",
    val status: String = "Pending", // Pending, Accepted, Declined
    val timestamp: Long = System.currentTimeMillis()
)
