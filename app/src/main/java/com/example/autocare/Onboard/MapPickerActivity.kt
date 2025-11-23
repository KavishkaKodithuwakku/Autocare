package com.example.autocare.Onboard

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.autocare.R
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.Marker
import com.google.android.gms.maps.model.MarkerOptions
import java.util.Locale

class MapPickerActivity : AppCompatActivity(), OnMapReadyCallback {

    private lateinit var googleMap: GoogleMap
    private lateinit var confirmButton: Button
    private lateinit var locationTextView: TextView

    private var selectedLat: Double = 0.0
    private var selectedLon: Double = 0.0
    private var marker: Marker? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_map_picker)

        confirmButton = findViewById(R.id.buttonConfirmLocation)
        locationTextView = findViewById(R.id.textViewSelectedLocation)


        val mapFragment = supportFragmentManager.findFragmentById(R.id.map) as SupportMapFragment
        mapFragment.getMapAsync(this)


        confirmButton.setOnClickListener {
            if (selectedLat != 0.0 && selectedLon != 0.0) {
                val resultIntent = Intent()
                resultIntent.putExtra("latitude", selectedLat)
                resultIntent.putExtra("longitude", selectedLon)
                setResult(RESULT_OK, resultIntent)
                finish()
            } else {
                Toast.makeText(this, "Please tap on the map to select a location.", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onMapReady(map: GoogleMap) {
        googleMap = map


        val sriLanka = LatLng(7.8731, 80.7718)
        googleMap.moveCamera(CameraUpdateFactory.newLatLngZoom(sriLanka, 7f))


        googleMap.setOnMapClickListener { latLng ->
            selectedLat = latLng.latitude
            selectedLon = latLng.longitude


            marker?.remove()
            val markerOptions = MarkerOptions().position(latLng).title("Garage Location")
            marker = googleMap.addMarker(markerOptions)


            val locationText = String.format(Locale.US, "Selected: %.4f, %.4f", selectedLat, selectedLon)
            locationTextView.text = locationText
        }
    }
}