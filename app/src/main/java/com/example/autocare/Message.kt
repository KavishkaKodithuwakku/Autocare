package com.example.autocare.models

data class Message(
    val id: String = "",
    val senderId: String = "",
    val senderRole: String = "", // "user" or "mechanic"
    val text: String? = null,
    val imageUrl: String? = null,
    val timestamp: Long = System.currentTimeMillis()
)
