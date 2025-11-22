package com.example.autocare

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.Toast
import androidx.fragment.app.Fragment

class DocumentFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_document, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        view.findViewById<ImageView>(R.id.backBtn).setOnClickListener {
            activity?.supportFragmentManager?.popBackStack()
        }

        view.findViewById<Button>(R.id.btnUpload).setOnClickListener {
            Toast.makeText(requireContext(), "Upload Document...", Toast.LENGTH_SHORT).show()
        }

        val btnView: Button = view.findViewById(R.id.btnView)
        val btnDownload: Button = view.findViewById(R.id.btnDownload)
        val btnDelete: Button = view.findViewById(R.id.btnDelete)

        btnView.setOnClickListener { Toast.makeText(requireContext(), "View Document", Toast.LENGTH_SHORT).show() }
        btnDownload.setOnClickListener { Toast.makeText(requireContext(), "Download Document", Toast.LENGTH_SHORT).show() }
        btnDelete.setOnClickListener { Toast.makeText(requireContext(), "Document Deleted", Toast.LENGTH_SHORT).show() }
    }
}