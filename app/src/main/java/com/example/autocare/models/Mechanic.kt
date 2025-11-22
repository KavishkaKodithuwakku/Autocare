package com.example.autocare.models

import com.google.firebase.firestore.DocumentId

data class Mechanic(

     @DocumentId val id: String = "",
    val name: String = "",
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val rating: Double = 0.0,
    val contact: String = "",
)