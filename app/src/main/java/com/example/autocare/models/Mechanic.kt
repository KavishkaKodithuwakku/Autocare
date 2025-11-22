package com.example.autocare.models

import com.google.firebase.firestore.DocumentId // මෙය තිබිය යුතුය

data class Mechanic(
    // Document ID එක ලබා ගැනීමට මෙය එකතු කළ හැක (විකල්ප)
    // @DocumentId val id: String = "",
    val name: String = "",
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val rating: Double = 0.0,
    val contact: String = "",
)