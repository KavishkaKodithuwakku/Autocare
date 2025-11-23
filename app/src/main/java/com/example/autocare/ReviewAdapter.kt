package com.example.autocare

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.RatingBar
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.autocare.models.ReviewModel
import com.example.autocare.R
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ReviewAdapter(
    private val list: ArrayList<ReviewModel>,
    private val onEdit: (ReviewModel) -> Unit,
    private val onDelete: (ReviewModel) -> Unit
) : RecyclerView.Adapter<ReviewAdapter.ViewHolder>() {

    inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val txtName: TextView = view.findViewById(R.id.txtMechanicName)
        val txtFeedback: TextView = view.findViewById(R.id.txtFeedback)
        val txtDate: TextView = view.findViewById(R.id.txtDate)
        val rating: RatingBar = view.findViewById(R.id.itemRating)
        val editBtn: ImageView = view.findViewById(R.id.btnEdit)
        val deleteBtn: ImageView = view.findViewById(R.id.btnDelete)
        val avatar: TextView = view.findViewById(R.id.txtAvatar)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.review_item, parent, false)
        return ViewHolder(view)
    }

    override fun getItemCount() = list.size

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = list[position]
        holder.txtName.text = item.mechanic
        holder.txtFeedback.text = item.feedback
        holder.rating.rating = item.rating
        holder.avatar.text = item.mechanic.first().toString()

        holder.txtDate.text = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
            .format(Date(item.date))

        holder.editBtn.setOnClickListener { onEdit(item) }
        holder.deleteBtn.setOnClickListener { onDelete(item) }
    }
}