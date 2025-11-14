package com.example.autocare

import android.content.Intent
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout

class HomeFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_home, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val cardDocument = view.findViewById<View>(R.id.documentsCard)
        val cardGenerateReport = view.findViewById<View>(R.id.reportCard)

        // 📄 Document page
        cardDocument.setOnClickListener {
            (activity as? DashboardActivity)?.replaceFragment(DocumentFragment())
        }

        // Report Generate card

        cardGenerateReport.setOnClickListener {
            val intent = Intent(requireContext(), GenerateReportActivity::class.java)
            startActivity(intent)
        }
    }
}