package com.example.autocare

import android.os.Bundle
import android.util.Log
import android.widget.ImageView
import androidx.appcompat.app.AppCompatActivity
import com.example.autocare.models.Mechanic
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MarkerOptions
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.QuerySnapshot

class MapViewActivity : AppCompatActivity(), OnMapReadyCallback {

    private lateinit var mMap: GoogleMap
    private lateinit var db: FirebaseFirestore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_map_view)

        db = FirebaseFirestore.getInstance()

        val btnBack = findViewById<ImageView>(R.id.btnBack)
        btnBack.setOnClickListener { finish() }

        val mapFragment = supportFragmentManager.findFragmentById(R.id.map) as SupportMapFragment
        mapFragment.getMapAsync(this)
    }

    override fun onMapReady(googleMap: GoogleMap) {
        mMap = googleMap
        mMap.uiSettings.isZoomControlsEnabled = true

        loadMechanicMarkers()
    }

    private fun loadMechanicMarkers() {
        db.collection("mechanics")
            .get()
            .addOnSuccessListener { result: QuerySnapshot ->

                if (result.isEmpty) {
                    Log.d("MapView", "No mechanics found")
                    return@addOnSuccessListener
                }

                var firstLocation: LatLng? = null

                for (doc in result) {
                    try {
                        val mechanic = doc.toObject(Mechanic::class.java)

                        // 🚨 Show only listed
                        if (mechanic.isListed == false) continue

                        val lat = mechanic.latitude
                        val lon = mechanic.longitude

                        if (lat != 0.0 && lon != 0.0) {
                            val position = LatLng(lat, lon)

                            if (firstLocation == null) {
                                firstLocation = position
                            }

                            mMap.addMarker(
                                MarkerOptions()
                                    .position(position)
                                    .title(mechanic.garageName)
                                    .snippet("Rating: ${mechanic.rating} | Contact: ${mechanic.contact}")
                            )
                        }

                    } catch (e: Exception) {
                        Log.e("MapView", "Error parsing mechanic: ${doc.id}", e)
                    }
                }

                // Move camera to first mechanic
                firstLocation?.let {
                    mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(it, 14f))
                }
            }
            .addOnFailureListener {
                Log.e("MapView", "Firestore Error: ${it.message}")
            }
    }
}
