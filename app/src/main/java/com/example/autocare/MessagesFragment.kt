package com.example.autocare.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.autocare.R
import com.example.autocare.adapter.MessageAdapter
import com.example.autocare.model.Message

class MessagesFragment : Fragment() {

    private lateinit var recyclerMessages: RecyclerView

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_messages, container, false)
        recyclerMessages = view.findViewById(R.id.recyclerMessages)

        val messages = listOf(
            Message("Sujith Auto", "The check engine light is on", "08:43", R.drawable.ic_profile),
            Message("Royal Auto Distributors", "hello", "Tue", R.drawable.ic_car1),
            Message("Unique Auto", "How much", "Sun", R.drawable.ic_car2),
            Message("Auto Miraj", "Okay no problem", "23 Mar", R.drawable.ic_car3),
            Message("P&D Mechanics", "😄", "18 Mar", R.drawable.ic_car4)
        )

        recyclerMessages.layoutManager = LinearLayoutManager(requireContext())
        recyclerMessages.adapter = MessageAdapter(messages) { message ->
            // Handle message click → e.g. open ChatActivity
        }

        view.findViewById<View>(R.id.btnBack).setOnClickListener {
            requireActivity().onBackPressed()
        }

        return view
    }
}
