package com.example.autocare.mechanic

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.autocare.R

class MechanicDashboardAdapter(
    private val list: List<MechanicDashboardModel>
) : RecyclerView.Adapter<MechanicDashboardAdapter.ViewHolder>() {

    inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val img: ImageView = view.findViewById(R.id.imgVehicle)
        val title: TextView = view.findViewById(R.id.txtVehicle)
        val message: TextView = view.findViewById(R.id.txtMessage)
        val time: TextView = view.findViewById(R.id.txtTime)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_mechanicdashboard, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, pos: Int) {
        val item = list[pos]

        holder.title.text = item.vehicle
        holder.message.text = item.lastMsg
        holder.time.text = item.time
        holder.img.setImageResource(item.image)
    }

    override fun getItemCount(): Int = list.size
}
