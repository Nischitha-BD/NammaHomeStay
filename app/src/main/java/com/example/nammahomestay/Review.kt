package com.example.nammahomestay

data class Review(
    val id: String = "",
    val travelerName: String = "",
    val travelerId: String = "",
    val rating: Float = 0f,
    val comment: String = "",
    val timestamp: Long = 0,
    val hostReply: String = "",
    val replyTimestamp: Long = 0
)
