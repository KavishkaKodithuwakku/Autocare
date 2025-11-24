package com.example.autocare

// 🛑 නිවැරදි කළ Imports 🛑
import com.example.autocare.models.Mechanic
import com.example.autocare.BookingActivity
import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Location
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.Toast
import androidx.annotation.RequiresPermission
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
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
import com.google.firebase.firestore.QuerySnapshot // Type inference

class FindMechanicActivity : AppCompatActivity(), OnMapReadyCallback, GoogleMap.OnMarkerClickListener {

    private lateinit var googleMap: GoogleMap
    private lateinit var fusedLocationClient: FusedLocationProviderClient
    private lateinit var db: FirebaseFirestore
    private lateinit var searchButton: Button

    private val LOCATION_PERMISSION_REQUEST_CODE = 1
    private val DEFAULT_ZOOM = 14f
    private val DEFAULT_LOCATION = LatLng(6.9271, 79.8612)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_find_mechanic)

        db = FirebaseFirestore.getInstance()
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)

        val mapFragment = supportFragmentManager
            .findFragmentById(R.id.map_fragment) as SupportMapFragment?
        mapFragment?.getMapAsync(this)

        searchButton = findViewById(R.id.searchButton)

        searchButton.setOnClickListener {
            getDeviceLocation(true)
        }
    }

    override fun onMapReady(map: GoogleMap) {
        googleMap = map
        googleMap.uiSettings.isZoomControlsEnabled = true




        googleMap.setOnInfoWindowClickListener { infoWindowMarker ->

            val mechanicName = infoWindowMarker.title
            val snippet = infoWindowMarker.snippet


            val contactRegex = "Contact: (\\+?\\d+)".toRegex()
            val match = contactRegex.find(snippet ?: "")
            val contactNumber = match?.groups?.get(1)?.value

            // Booking Activity
            val intent = Intent(this, BookingActivity::class.java).apply {
                putExtra("MECHANIC_NAME", mechanicName)
                putExtra("MECHANIC_CONTACT", contactNumber)
            }
            startActivity(intent)
        }

        googleMap.setOnMarkerClickListener(this)
        checkLocationPermission()
    }

    // --- Location Permission Methods ---
    private fun checkLocationPermission() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED)
        {
            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.ACCESS_FINE_LOCATION), LOCATION_PERMISSION_REQUEST_CODE)
            return
        }
        googleMap.isMyLocationEnabled = true
        getDeviceLocation(false)
    }

    @RequiresPermission(allOf = [Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION])
    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == LOCATION_PERMISSION_REQUEST_CODE) {
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                googleMap.isMyLocationEnabled = true
                getDeviceLocation(true)
            } else {
                Toast.makeText(this, "Location permission denied. Showing default area.", Toast.LENGTH_LONG).show()
                googleMap.moveCamera(CameraUpdateFactory.newLatLngZoom(DEFAULT_LOCATION, 10f))
                fetchMechanicsFromFirestore(null)
            }
        }
    }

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

    // --- Data Fetch and Filtering Logic ---
    private fun fetchMechanicsFromFirestore(userLocation: Location? = null) {
        googleMap.clear()
        val maxDistanceMeters = 10000.0

        db.collection("mechanics")
            .get()
            .addOnSuccessListener { result: QuerySnapshot -> // 🛑 QuerySnapshot type  explicit ලෙස දීම
                if (result.isEmpty) {
                    Toast.makeText(this, "No verified mechanics found in the database.", Toast.LENGTH_LONG).show()
                    return@addOnSuccessListener
                }

                var foundCount = 0
                for (document in result) {
                    try {
                        // 🛑 Mechanic Model  Path
                        val mechanic = document.toObject(Mechanic::class.java)

                        // පෙරීම: isListed = true add map
                        if (mechanic.isListed == false) {
                            continue
                        }

                        if (mechanic.latitude != 0.0 && mechanic.longitude != 0.0) {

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

                                val distanceText = if (distance != null) {
                                    "Distance: ${"%.1f".format(distance / 1000)} km | "
                                } else {
                                    ""
                                }

                                googleMap.addMarker(
                                    MarkerOptions()
                                        .position(mechanicLatLng)
                                        .title(mechanic.garageName)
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
            .addOnFailureListener { exception: Exception ->
                Log.w("FindMechanic", "Error fetching mechanics: ", exception)
                Toast.makeText(this, "Error fetching data. Check your network.", Toast.LENGTH_LONG).show()
            }
    }

    // --- Handle Marker Click ---
    override fun onMarkerClick(marker: Marker): Boolean {
        marker.showInfoWindow()
        return true
    }
}