package com.example.autocare.models

data class ReviewModel(
    val reviewId: String = "",
    val userId: String = "",
    val mechanic: String = "",
    val serviceType: String = "",
    val feedback: String = "",
    val rating: Float = 0f,
    val date: Long = 0
)
