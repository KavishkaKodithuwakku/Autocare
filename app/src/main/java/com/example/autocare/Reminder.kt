package com.example.autocare

data class Reminder(
    val id: String? = null,
    val vehicle: String? = null,
    val type: String? = null,
    val title: String? = null,
    val dueDate: String? = null,
    val description: String? = null,
    var status: String? = "Upcoming"
)
