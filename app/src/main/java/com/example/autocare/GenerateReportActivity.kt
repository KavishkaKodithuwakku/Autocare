package com.example.autocare

import android.app.DatePickerDialog
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import java.util.*

class GenerateReportActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.generate_report)

        val backBtn = findViewById<ImageView>(R.id.backBtn)
        val btnGenerate = findViewById<Button>(R.id.btnGeneratePdf)

        val radioMaintenance = findViewById<RadioButton>(R.id.radioMaintenance)
        val radioService = findViewById<RadioButton>(R.id.radioServiceSummary)
        val radioExpense = findViewById<RadioButton>(R.id.radioExpense)
        val radioOverview = findViewById<RadioButton>(R.id.radioOverview)

        val startDate = findViewById<TextView>(R.id.startDate)
        val endDate = findViewById<TextView>(R.id.endDate)

        backBtn.setOnClickListener { finish() }

        // Date picker
        startDate.setOnClickListener { pickDate(startDate) }
        endDate.setOnClickListener { pickDate(endDate) }

        // Only one radio at a time
        val radios = listOf(radioMaintenance, radioService, radioExpense, radioOverview)
        radios.forEach { rb ->
            rb.setOnClickListener {
                radios.forEach { it.isChecked = false }
                rb.isChecked = true
            }
        }

        btnGenerate.setOnClickListener {
            Toast.makeText(this, "Generating PDF...", Toast.LENGTH_SHORT).show()
        }
    }

    private fun pickDate(view: TextView) {
        val c = Calendar.getInstance()
        val dp = DatePickerDialog(
            this,
            { _, y, m, d -> view.text = "${m+1}/$d/$y" },
            c.get(Calendar.YEAR),
            c.get(Calendar.MONTH),
            c.get(Calendar.DAY_OF_MONTH)
        )
        dp.show()
    }
}
