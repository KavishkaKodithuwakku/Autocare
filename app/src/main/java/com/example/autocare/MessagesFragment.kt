package com.example.autocare

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.autocare.R
import com.example.autocare.MessageAdapter
import com.example.autocare.Message

class MessagesFragment : Fragment() {

    private lateinit var recyclerMessages: RecyclerView

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_messages, container, false)
        recyclerMessages = view.findViewById(R.id.recyclerMessages)

        val messages = listOf(
            Message("Sujith Auto", "The check engine light is on", "08:43", R.drawable.sujithauto),
            Message("Royal Auto Distributors", "hello", "Tue", R.drawable.royalauto),
            Message("Unique Auto", "How much", "Sun", R.drawable.uniqueauto),
            Message("Auto Miraj", "Okay no problem", "23 Mar", R.drawable.automiraj),
            Message("Auto Repair", "😄", "18 Mar", R.drawable.autorepair)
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