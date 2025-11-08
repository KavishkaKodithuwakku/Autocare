package com.example.autocare

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.autocare.databinding.ActivityAddReminderBinding

class AddReminderActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAddReminderBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddReminderBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupSpinner()
        handleSubmit()
    }

    private fun setupSpinner() {
        val reminderTypes = listOf("Emission", "Oil Change", "Tire Rotation", "Service", "Other")
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, reminderTypes)
        binding.spinnerType.adapter = adapter
    }

    private fun handleSubmit() {
        binding.btnSubmit.setOnClickListener {

            val vehicle = binding.etVehicle.text.toString()
            val type = binding.spinnerType.selectedItem.toString()
            val title = binding.etTitle.text.toString()
            val dueDate = binding.etDueDate.text.toString()
            val description = binding.etDescription.text.toString()

            if (vehicle.isEmpty() || title.isEmpty() || dueDate.isEmpty()) {
                Toast.makeText(this, "Please fill all required fields.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            Toast.makeText(this, "Reminder Added Successfully ✅", Toast.LENGTH_SHORT).show()

            finish() // Close screen after adding
        }
    }
}
