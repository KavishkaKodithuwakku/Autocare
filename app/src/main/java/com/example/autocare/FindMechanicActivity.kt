package com.example.autocare

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Location
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.Toast
import androidx.annotation.RequiresPermission
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import com.example.autocare.models.Mechanic
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.Marker
import com.google.android.gms.maps.model.MarkerOptions
import com.google.firebase.firestore.FirebaseFirestore

// GoogleMap.OnMarkerClickListener
class FindMechanicActivity : AppCompatActivity(), OnMapReadyCallback, GoogleMap.OnMarkerClickListener {

    // Properties Initialization
    private lateinit var googleMap: GoogleMap
    private lateinit var fusedLocationClient: FusedLocationProviderClient
    private lateinit var db: FirebaseFirestore
    private lateinit var searchButton: Button

    // Constants
    private val LOCATION_PERMISSION_REQUEST_CODE = 1
    private val DEFAULT_ZOOM = 14f
    // ඔබගේ Default Location එක Colombo
    private val DEFAULT_LOCATION = LatLng(6.9271, 79.8612)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_find_mechanic)

        // Firebase සහ Location Clients Initialization
        db = FirebaseFirestore.getInstance()
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)

        // Map Fragment  initialize
        val mapFragment = supportFragmentManager
            .findFragmentById(R.id.map_fragment) as SupportMapFragment?
        mapFragment?.getMapAsync(this)

        searchButton = findViewById(R.id.searchButton)

        // Button eka click  Location  Mechanics  search
        searchButton.setOnClickListener {
            // true: Map Current Location
            getDeviceLocation(true)
        }
    }

    override fun onMapReady(map: GoogleMap) {
        googleMap = map
        googleMap.uiSettings.isZoomControlsEnabled = true
        googleMap.setOnMarkerClickListener(this) // Marker Click Listener එක set කිරීම
        checkLocationPermission()
    }

    // ---Location Permission Check and Request ---
    private fun checkLocationPermission() {
        if (ActivityCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED)
        {
            // Permissions
            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.ACCESS_FINE_LOCATION),
                LOCATION_PERMISSION_REQUEST_CODE
            )
            return
        }

        // Permissions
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
                fetchMechanicsFromFirestore(null) // Default area වටා search කරන්න (Location: null)
            }
        }
    }

    // --- Get Current Location ---
    private fun getDeviceLocation(moveMap: Boolean) {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            checkLocationPermission()
            return
        }

        fusedLocationClient.lastLocation.addOnSuccessListener { location: Location? ->
            val currentLatLng = if (location != null) {
                LatLng(location.latitude, location.longitude)
            } else {
                DEFAULT_LOCATION
            }


            if (moveMap) {
                googleMap.moveCamera(CameraUpdateFactory.newLatLngZoom(currentLatLng, DEFAULT_ZOOM))
            }


            fetchMechanicsFromFirestore(location)
        }
            .addOnFailureListener {
                Toast.makeText(this, "Location not available. Showing default area.", Toast.LENGTH_SHORT).show()
                googleMap.moveCamera(CameraUpdateFactory.newLatLngZoom(DEFAULT_LOCATION, 10f))
                fetchMechanicsFromFirestore(null)
            }
    }


    private fun fetchMechanicsFromFirestore(userLocation: Location? = null) {
        googleMap.clear() // කලින් Markers අයින් කරන්න

        val maxDistanceMeters = 10000.0 // කි.මී. 10 ක සීමාව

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
                        val mechanic = document.toObject(Mechanic::class.java)

                        if (mechanic.latitude != 0.0 && mechanic.longitude != 0.0) {

                            // දුර ගණනය කිරීම (පරිශීලක Location තිබේ නම්)
                            val distance: Float? = if (userLocation != null) {
                                val mechanicLocation = Location("Mechanic").apply {
                                    latitude = mechanic.latitude
                                    longitude = mechanic.longitude
                                }
                                userLocation.distanceTo(mechanicLocation)
                            } else {
                                null
                            }


                            if (distance == null || distance <= maxDistanceMeters) {
                                val mechanicLatLng = LatLng(mechanic.latitude, mechanic.longitude)

                                // Snippet එක සකස් කිරීම
                                val distanceText = if (distance != null) {
                                    "Distance: ${"%.1f".format(distance / 1000)} km | "
                                } else {
                                    ""
                                }

                                googleMap.addMarker(
                                    MarkerOptions()
                                        .position(mechanicLatLng)
                                        .title(mechanic.name)
                                        // Snippet එකේ Contact අංකය පහසුවෙන් extract කිරීමට "Contact:" ලෙස භාවිතා කර ඇත
                                        .snippet("${distanceText}Rating: ${mechanic.rating} / 5.0 | Contact: ${mechanic.contact}")
                                )
                                foundCount++
                            }
                        }
                    } catch (e: Exception) {
                        Log.e("FindMechanic", "Error parsing mechanic document: ${document.id}", e)
                    }
                }

                val searchScope = if (userLocation != null) "within 10 km" else "in database (Default)"
                Toast.makeText(this, "Found $foundCount verified mechanics $searchScope.", Toast.LENGTH_SHORT).show()
            }
            .addOnFailureListener { exception ->
                Log.w("FindMechanic", "Error fetching mechanics: ", exception)
                Toast.makeText(this, "Error fetching data. Check your network.", Toast.LENGTH_LONG).show()
            }
    }

    // --- 4. Handle Marker Click (Call Mechanic) ---
    override fun onMarkerClick(marker: Marker): Boolean {
        // Snippet එකෙන් Contact අංකය ලබා ගන්න
        val snippet = marker.snippet
        // "Contact: +94xxxxxxxxxx" වැනි format එකකින් අංකය extract කිරීමට
        val contactRegex = "Contact: (\\+?\\d+)".toRegex()
        val match = contactRegex.find(snippet ?: "")
        val contactNumber = match?.groups?.get(1)?.value

        if (contactNumber.isNullOrEmpty()) {
            Toast.makeText(this, "Contact details not available.", Toast.LENGTH_SHORT).show()
            return false // Info Window පෙන්වීමට ඉඩ දෙන්න
        }


        val intent = Intent(Intent.ACTION_DIAL).apply {
            data = Uri.parse("tel:$contactNumber")
        }
        startActivity(intent)

        return true // Event එක handle කළ බව දැක්වීම (Info Window පෙන්වන්නේ නැත)
    }
}