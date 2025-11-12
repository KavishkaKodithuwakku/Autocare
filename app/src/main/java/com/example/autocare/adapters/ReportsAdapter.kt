package com.example.autocare.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.autocare.R
import com.example.autocare.models.Report

class ReportsAdapter(
    private val reportList: List<Report>,
    private val onDownloadClick: (Report) -> Unit,
    private val onShareClick: (Report) -> Unit
) : RecyclerView.Adapter<ReportsAdapter.ReportViewHolder>() {

    inner class ReportViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val txtTitle: TextView = itemView.findViewById(R.id.tvRptTitle)
        val txtDate: TextView = itemView.findViewById(R.id.tvRptDate)
        val btnDownload: ImageView = itemView.findViewById(R.id.btnDownload)
        val btnShare: ImageView = itemView.findViewById(R.id.btnShare)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ReportViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_report, parent, false)
        return ReportViewHolder(view)
    }

    override fun onBindViewHolder(holder: ReportViewHolder, position: Int) {
        val report = reportList[position]
        holder.txtTitle.text = report.title
        holder.txtDate.text = report.date

        holder.btnDownload.setOnClickListener { onDownloadClick(report) }
        holder.btnShare.setOnClickListener { onShareClick(report) }
    }

    override fun getItemCount(): Int = reportList.size
}