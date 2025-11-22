package com.example.autocare

import android.Manifest
import android.content.pm.PackageManager
import android.location.Location
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.Toast
import androidx.annotation.RequiresPermission
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import com.example.autocare.models.Mechanic // ඔබගේ Mechanic Data Class එක
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MarkerOptions
import com.google.firebase.firestore.FirebaseFirestore

class FindMechanicActivity : AppCompatActivity(), OnMapReadyCallback {

    // Properties Initialization
    private lateinit var googleMap: GoogleMap
    private lateinit var fusedLocationClient: FusedLocationProviderClient
    private lateinit var db: FirebaseFirestore
    private lateinit var searchButton: Button

    // Constants
    private val LOCATION_PERMISSION_REQUEST_CODE = 1
    private val DEFAULT_ZOOM = 14f
    // ඔබගේ Default Location එක Colombo (6.9271, 79.8612) ලෙස භාවිතා කර ඇත.
    private val DEFAULT_LOCATION = LatLng(6.9271, 79.8612)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_find_mechanic)

        // Firebase සහ Location Clients Initialization
        db = FirebaseFirestore.getInstance()
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)

        // Map Fragment eka initialize කිරීම. (XML ID එක R.id.map_fragment)
        val mapFragment = supportFragmentManager
            .findFragmentById(R.id.map_fragment) as SupportMapFragment?
        mapFragment?.getMapAsync(this)

        searchButton = findViewById(R.id.searchButton)

        // Button eka click කළ විට Location එක ගෙන Mechanics ලා search කරන්න.
        searchButton.setOnClickListener {
            getDeviceLocation(true) // True යැවීමට හේතුව: Location ලැබුණු විට Map එක Move කර Mechanics ලා load කිරීමට.
        }
    }

    override fun onMapReady(map: GoogleMap) {
        googleMap = map
        googleMap.uiSettings.isZoomControlsEnabled = true
        checkLocationPermission()
    }

    // --- 1. Location Permission Check and Request ---
    private fun checkLocationPermission() {
        if (ActivityCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED)
        {
            // Permissions නැතිනම්, ඉල්ලා සිටින්න
            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.ACCESS_FINE_LOCATION),
                LOCATION_PERMISSION_REQUEST_CODE
            )
            return
        }

        // Permissions තිබේ නම්
        googleMap.isMyLocationEnabled = true
        // App එක load වන විට, Location එක ගන්න (Map එක move නොකර, Initial Load එක සඳහා)
        getDeviceLocation(false)
    }

    @RequiresPermission(allOf = [Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION])
    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == LOCATION_PERMISSION_REQUEST_CODE) {
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                googleMap.isMyLocationEnabled = true
                getDeviceLocation(true) // Permission ලැබුණා, Map එක move කර Mechanics ලා load කරන්න.
            } else {
                Toast.makeText(this, "Location permission denied. Showing default area.", Toast.LENGTH_LONG).show()
                googleMap.moveCamera(CameraUpdateFactory.newLatLngZoom(DEFAULT_LOCATION, 10f))
                fetchMechanicsFromFirestore() // Default area වටා search කරන්න
            }
        }
    }

    // --- 2. Get Current Location ---
    private fun getDeviceLocation(moveMap: Boolean) {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            // Permission නැතිනම්, නැවත ඉල්ලන්න (Check එකක් දමන්නේ ආරක්ෂාවට)
            checkLocationPermission()
            return
        }

        fusedLocationClient.lastLocation.addOnSuccessListener { location: Location? ->
            val currentLatLng = if (location != null) {
                LatLng(location.latitude, location.longitude)
            } else {
                DEFAULT_LOCATION
            }

            // Button Click කළ විට පමණක් Map එක Current Location එකට move කරන්න.
            if (moveMap) {
                googleMap.moveCamera(CameraUpdateFactory.newLatLngZoom(currentLatLng, DEFAULT_ZOOM))
            }

            // 3. Firestore එකෙන් Mechanic ලා සොයන්න
            fetchMechanicsFromFirestore()
        }
            .addOnFailureListener {
                Toast.makeText(this, "Location not available. Showing default area.", Toast.LENGTH_SHORT).show()
                googleMap.moveCamera(CameraUpdateFactory.newLatLngZoom(DEFAULT_LOCATION, 10f))
                fetchMechanicsFromFirestore()
            }
    }

    // --- 3. Fetch Mechanics from Firestore & Display ---
    private fun fetchMechanicsFromFirestore() {
        googleMap.clear() // කලින් Markers අයින් කරන්න

        db.collection("mechanics")
            .get()
            .addOnSuccessListener { result ->
                if (result.isEmpty) {
                    Toast.makeText(this, "No verified mechanics found in the database.", Toast.LENGTH_LONG).show()
                    return@addOnSuccessListener
                }

                var foundCount = 0
                for (document in result) {
                    try {
                        // Mechanic data class එකට map කරන්න
                        val mechanic = document.toObject(Mechanic::class.java)

                        if (mechanic.latitude != 0.0 && mechanic.longitude != 0.0) {
                            val mechanicLatLng = LatLng(mechanic.latitude, mechanic.longitude)
                            googleMap.addMarker(
                                MarkerOptions()
                                    .position(mechanicLatLng)
                                    .title(mechanic.name)
                                    .snippet("Rating: ${mechanic.rating} / 5.0 | Contact: ${mechanic.contact}")
                            )
                            foundCount++
                        }
                    } catch (e: Exception) {
                        Log.e("FindMechanic", "Error parsing mechanic document: ${document.id}", e)
                    }
                }
                Toast.makeText(this, "Found $foundCount verified mechanics on the map.", Toast.LENGTH_SHORT).show()
            }
            .addOnFailureListener { exception ->
                Log.w("FindMechanic", "Error fetching mechanics: ", exception)
                Toast.makeText(this, "Error fetching data. Check your network.", Toast.LENGTH_LONG).show()
            }
    }
}