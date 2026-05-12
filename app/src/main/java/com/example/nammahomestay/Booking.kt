package com.example.nammahomestay

data class Booking(
    val id: String = "",
    val travelerId: String = "",
    val travelerName: String = "",
    val roomType: String = "",
    val price: String = "",
    val checkInDate: String = "",
    val checkOutDate: String = "",
    val status: String = "Confirmed",
    val timestamp: Long = 0
)
