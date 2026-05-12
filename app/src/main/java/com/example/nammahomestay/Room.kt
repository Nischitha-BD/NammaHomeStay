package com.example.nammahomestay

data class Room(
    val id: String = "",
    val type: String = "", // e.g., "AC Room", "Non-AC Room"
    val price: String = "",
    val count: Int = 0,
    val imageUrl: String = ""
)
