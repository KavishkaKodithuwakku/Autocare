package com.example.autocare.mechanic

data class MechanicProfile(
    val name: String,
    val services: List<String>,
    val rating: Float,
    val isAvailable: Boolean
)