package com.example.autocare

data class Vehicle(
    val make: String = "",
    val model: String = "",
    val year: String = "",
    val color: String = "",
    val licensePlate: String = "",
    val mileage: String = "0",
    val serviceDate: String = "",
    val insuranceStatus: String = "Active",
    val licenseStatus: String = "Active",

    var id: String = ""
)