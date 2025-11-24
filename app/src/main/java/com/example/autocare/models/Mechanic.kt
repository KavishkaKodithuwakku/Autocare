package com.example.autocare.models

// isListed: true වන අය පමණක් FindMechanicActivity මගින් Map එකේ පෙන්වනු ඇත.
data class Mechanic(
    val email: String = "",
    val name: String = "", // Garage Name / Service Name
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val rating: Double = 0.0,
    val contact: String = "",
    val isListed: Boolean = false
)