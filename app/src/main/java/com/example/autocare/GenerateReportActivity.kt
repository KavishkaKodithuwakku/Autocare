package com.example.autocare

import android.os.Bundle
import android.widget.LinearLayout
import androidx.appcompat.app.AppCompatActivity

class GenerateReportActivity : AppCompatActivity() {

    private var selectedCard: LinearLayout? = null
    private var selectedReportType: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.report_screen)

        val cardMaintenance = findViewById<LinearLayout>(R.id.cardMaintenance)
        val cardServiceSummary = findViewById<LinearLayout>(R.id.cardServiceSummary)
        val cardExpenseReport = findViewById<LinearLayout>(R.id.cardExpenseReport)
        val cardVehicleOverview = findViewById<LinearLayout>(R.id.cardVehicleOverview)
        val btnGenerate = findViewById<android.widget.Button>(R.id.btnGenerate)

        cardMaintenance.setOnClickListener { selectCard(cardMaintenance, "maintenance") }
        cardServiceSummary.setOnClickListener { selectCard(cardServiceSummary, "service_summary") }
        cardExpenseReport.setOnClickListener { selectCard(cardExpenseReport, "expense") }
        cardVehicleOverview.setOnClickListener { selectCard(cardVehicleOverview, "overview") }

        btnGenerate.setOnClickListener {
            if (selectedReportType.isEmpty()) {
                showToast("Please select a report type")
            } else {
                showToast("Selected Report: $selectedReportType")
                // TODO → Generate PDF Logic
            }
        }
    }

    private fun selectCard(card: LinearLayout, type: String) {
        selectedCard?.setBackgroundResource(R.drawable.option_bg)
        card.setBackgroundResource(R.drawable.option_bg_selected)
        selectedCard = card
        selectedReportType = type
    }

    private fun showToast(msg: String) {
        android.widget.Toast.makeText(this, msg, android.widget.Toast.LENGTH_SHORT).show()
    }
}
