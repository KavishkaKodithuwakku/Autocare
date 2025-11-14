package com.example.autocare

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.autocare.adapters.ReportsAdapter
import com.example.autocare.models.Report

class RecentReportsActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.recent_reports)

        val recycler = findViewById<RecyclerView>(R.id.recyclerReports)
        recycler.layoutManager = LinearLayoutManager(this)

        val reportList = listOf(
            Report("Maintenance Report - Honda Civic", "Generated on Jan 10, 2024"),
            Report("Expense Report - All Vehicles", "Generated on Jan 05, 2024")
        )

        recycler.adapter = ReportsAdapter(
            reportList,
            onDownloadClick = { report ->
                Toast.makeText(this, "Downloading: ${report.title}", Toast.LENGTH_SHORT).show()
            },
            onShareClick = { report ->
                Toast.makeText(this, "Sharing: ${report.title}", Toast.LENGTH_SHORT).show()
            }
        )
    }
}
