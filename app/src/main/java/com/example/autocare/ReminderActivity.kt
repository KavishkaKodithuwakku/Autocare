package com.example.autocare

import android.os.Bundle
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.autocare.databinding.ActivityRemindersBinding
import com.example.autocare.databinding.ItemReminderBinding
import com.google.android.material.snackbar.Snackbar

class ReminderActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRemindersBinding
    private lateinit var adapter: ReminderAdapter
    private val reminders = mutableListOf<Reminder>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRemindersBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupRecyclerView()
        setupAddButton()
        loadSampleData()
    }

    private fun setupRecyclerView() {
        adapter = ReminderAdapter(reminders) { reminder ->
            markAsDone(reminder)
        }
        binding.reminderRecyclerView.layoutManager = LinearLayoutManager(this)
        binding.reminderRecyclerView.adapter = adapter
    }

    private fun setupAddButton() {
        binding.btnAddReminder.setOnClickListener {
            Snackbar.make(binding.root, "Add new reminder clicked!", Snackbar.LENGTH_SHORT).show()
        }
    }

    // In ReminderActivity
    private fun markAsDone(reminder: Reminder) {
        val position = reminders.indexOf(reminder)
        if (position != -1) {
            reminders.removeAt(position)
            adapter.notifyItemRemoved(position)
            adapter.notifyItemRangeChanged(position, reminders.size) // To update subsequent item positions
            Snackbar.make(binding.root, "${reminder.title} marked as done!", Snackbar.LENGTH_SHORT).show()
            // TODO: Also remove from your database here
        }
    }


    private fun loadSampleData() {
        reminders.addAll(
            listOf(
                Reminder(
                    "Emission Test",
                    "2020 Honda Civic",
                    "20/01/2025",
                    "Emission",
                    "Annual emission testing",
                    "Overdue"
                ),
                Reminder(
                    "Oil Change",
                    "2020 Honda Civic",
                    "20/01/2025",
                    "Emission",
                    "Annual Oil Change",
                    "Due"
                ),
                Reminder(
                    "Tire Rotation",
                    "2020 Honda Civic",
                    "20/01/2025",
                    "Emission",
                    "Annual Tire Rotation",
                    "Upcoming"
                )
            )
        )
        adapter.notifyDataSetChanged()
    }

    // ---------------------- Adapter Inside ----------------------
    inner class ReminderAdapter(
        private val reminderList: MutableList<Reminder>,
        private val onMarkDoneClicked: (Reminder) -> Unit
    ) : RecyclerView.Adapter<ReminderAdapter.ReminderViewHolder>() {

        inner class ReminderViewHolder(val binding: ItemReminderBinding) :
            RecyclerView.ViewHolder(binding.root)

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ReminderViewHolder {
            val binding = ItemReminderBinding.inflate(LayoutInflater.from(parent.context), parent, false)
            return ReminderViewHolder(binding)
        }

        override fun onBindViewHolder(holder: ReminderViewHolder, position: Int) {
            val reminder = reminderList[position]
            with(holder.binding) {
                tvReminderTitle.text = reminder.title
                tvVehicle.text = reminder.vehicle
                tvDetails.text = "Due : ${reminder.dueDate}   Type : ${reminder.type}"
                tvDescription.text = reminder.description
                tvStatus.text = reminder.status

                // Badge color change
                when (reminder.status.lowercase()) {
                    "overdue" -> tvStatus.setBackgroundResource(R.drawable.status_overdue_bg)
                    "due" -> tvStatus.setBackgroundResource(R.drawable.status_due_bg)
                    "upcoming" -> tvStatus.setBackgroundResource(R.drawable.status_upcoming_bg)
                }

                btnMarkDone.setOnClickListener {
                    onMarkDoneClicked(reminder)
                }
            }
        }

        override fun getItemCount(): Int = reminderList.size
    }

    // ---------------------- Data Model Inside ----------------------
    data class Reminder(
        val title: String,
        val vehicle: String,
        val dueDate: String,
        val type: String,
        val description: String,
        val status: String
    )
}
