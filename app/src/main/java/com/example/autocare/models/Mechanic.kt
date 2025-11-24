package com.example.autocare.models

data class Mechanic(
    val email: String = "",
    val name: String = "",
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val rating: Double = 0.0,
    val contact: String = "",
    val isListed: Boolean = false // පෙරනිමි අගය False (Sign-up වන අය නොපෙන්වයි)
)