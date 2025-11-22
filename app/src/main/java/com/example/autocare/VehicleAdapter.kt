package com.example.autocare

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class VehicleAdapter(
    private val vehicleList: List<Vehicle>,
    private val onDeleteClick: (Vehicle) -> Unit   // <-- Delete callback
) : RecyclerView.Adapter<VehicleAdapter.VehicleViewHolder>() {

    class VehicleViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvVehicleName: TextView = itemView.findViewById(R.id.tvVehicleName)
        val tvVehicleDetails: TextView = itemView.findViewById(R.id.tvVehicleDetails)
        val tvVehicleMileage: TextView = itemView.findViewById(R.id.tvVehicleMileage)
        val tvServiceDate: TextView = itemView.findViewById(R.id.tvServiceDate)
        val btnDelete: ImageView = itemView.findViewById(R.id.btnDelete)  // <-- Delete Button
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VehicleViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_vehicle, parent, false)
        return VehicleViewHolder(view)
    }

    override fun onBindViewHolder(holder: VehicleViewHolder, position: Int) {
        val v = vehicleList[position]

        holder.tvVehicleName.text = "${v.year} ${v.make} ${v.model}"
        holder.tvVehicleDetails.text = "${v.color} - ${v.licensePlate}"
        holder.tvVehicleMileage.text = "${v.mileage} miles"
        holder.tvServiceDate.text = "Service: ${v.serviceDate}"


        holder.btnDelete.setOnClickListener {
            onDeleteClick(v)
        }
    }

    override fun getItemCount(): Int = vehicleList.size
}
