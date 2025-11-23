package com.example.autocare

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.widget.TextView
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.model.Marker
import com.example.autocare.R // ✅ R class  import

class CustomInfoWindowAdapter(context: Context) : GoogleMap.InfoWindowAdapter {

    private val window: View = LayoutInflater.from(context).inflate(R.layout.activity_custom_info_window_adapter, null)

    private fun render(marker: Marker, view: View) {
        val titleView = view.findViewById<TextView>(R.id.info_window_title)
        val snippetView = view.findViewById<TextView>(R.id.info_window_snippet)

        // Title
        titleView.text = marker.title

        // Snippet
        snippetView.text = marker.snippet
    }

    override fun getInfoWindow(marker: Marker): View {
        render(marker, window)
        return window
    }

    override fun getInfoContents(marker: Marker): View? {
        return null
    }
}