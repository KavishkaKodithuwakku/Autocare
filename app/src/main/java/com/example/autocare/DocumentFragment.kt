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

        // 🔙 BACK BUTTON
        val backBtn: ImageView = view.findViewById(R.id.backBtn)
        backBtn.setOnClickListener {
            // Go back to previous screen
            activity?.supportFragmentManager?.popBackStack()
        }

        // 📤 UPLOAD DOCUMENT BUTTON
        val btnUpload: Button = view.findViewById(R.id.btnUpload)
        btnUpload.setOnClickListener {
            Toast.makeText(requireContext(), "Document Uploading..!", Toast.LENGTH_SHORT).show()
        }

        // ===== Card Button Listeners =====

        val btnView: Button = view.findViewById(R.id.btnView)
        val btnDownload: Button = view.findViewById(R.id.btnDownload)
        val btnDelete: Button = view.findViewById(R.id.btnDelete)

        btnView.setOnClickListener {
            Toast.makeText(requireContext(), "Viewing document...", Toast.LENGTH_SHORT).show()
        }

        btnDownload.setOnClickListener {
            Toast.makeText(requireContext(), "Downloading document...", Toast.LENGTH_SHORT).show()
        }

        btnDelete.setOnClickListener {
            Toast.makeText(requireContext(), "Document deleted!", Toast.LENGTH_SHORT).show()
        }
    }

    companion object {
        fun newInstance() = DocumentFragment()
    }
}
