package com.example.autocare

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import android.graphics.Color
import android.widget.Button
import android.widget.TextView
import java.util.ArrayList // Or just `import kotlin.collections.ArrayList` if it's a Kotlin-specific list


class DocumentsAdapter(private val list: ArrayList<Document>) :
    RecyclerView.Adapter<DocumentsAdapter.ViewHolder>() {

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvTitle = itemView.findViewById<TextView>(R.id.tvTitle)
        val tvInfo = itemView.findViewById<TextView>(R.id.tvInfo)
        val tvStatus = itemView.findViewById<TextView>(R.id.tvStatus)
        val btnView = itemView.findViewById<Button>(R.id.btnView)
        val btnDownload = itemView.findViewById<Button>(R.id.btnDownload)
        val btnDelete = itemView.findViewById<Button>(R.id.btnDelete)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) = ViewHolder(
        LayoutInflater.from(parent.context).inflate(R.layout.item_document, parent, false)
    )

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {val doc = list[position]
        holder.tvTitle.text = doc.title
        holder.tvInfo.text = doc.details
        holder.tvStatus.text = doc.status

        val context = holder.itemView.context // Get context from the item view
        val colorRes = when (doc.status) {
            "Valid" -> R.color.statusValid
            "Expiring" -> R.color.statusExpiring
            else -> R.color.statusDefault // Handle other cases gracefully
        }
        holder.tvStatus.setBackgroundResource(colorRes) // Use setBackgroundResource for color resources
    }


    override fun getItemCount() = list.size
}
