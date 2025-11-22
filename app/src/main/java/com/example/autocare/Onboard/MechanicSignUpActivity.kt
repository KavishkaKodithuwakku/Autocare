package com.example.autocare.Onboard

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.autocare.R
import com.google.android.material.textfield.TextInputEditText
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import java.util.Locale


class MechanicSignUpActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private lateinit var db: FirebaseFirestore
    private lateinit var emailEditText: TextInputEditText
    private lateinit var passwordEditText: TextInputEditText
    private lateinit var garageNameEditText: TextInputEditText
    private lateinit var locationEditText: TextInputEditText
    private lateinit var signUpButton: Button
    private lateinit var loginLink: TextView
    private lateinit var selectLocationButton: Button

    private var selectedLatitude: Double? = null
    private var selectedLongitude: Double? = null

    // ස්ථානය තේරීමේ ක්‍රියාකාරකමෙන් ප්‍රතිඵල ලබා ගැනීමට Launcher එක
    private val locationPickerLauncher = registerForActivityResult(
        androidx.activity.result.contract.ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            val data: Intent? = result.data
            // MapPickerActivity වෙතින් යවන ලද ඛණ්ඩාංක ලබා ගැනීම
            val lat = data?.getDoubleExtra("latitude", 0.0)
            val lon = data?.getDoubleExtra("longitude", 0.0)

            if (lat != null && lon != null && lat != 0.0 && lon != 0.0) {
                selectedLatitude = lat
                selectedLongitude = lon
                // Locale.US භාවිතා කරමින් ඛණ්ඩාංක පෙන්වීම
                val locationText = String.format(Locale.US, "%.4f, %.4f", lat, lon)
                locationEditText.setText(locationText)
            } else {
                Toast.makeText(this, "Location selection failed. Please try again.", Toast.LENGTH_SHORT).show()
                selectedLatitude = null
                selectedLongitude = null
                locationEditText.setText("")
            }
        }
    }


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_mechanic_sign_up)

        auth = FirebaseAuth.getInstance()
        db = FirebaseFirestore.getInstance()

        // Initialize Views
        emailEditText = findViewById(R.id.editTextEmailMech)
        passwordEditText = findViewById(R.id.editTextPasswordMech)
        garageNameEditText = findViewById(R.id.editTextGarageName)
        locationEditText = findViewById(R.id.editTextLocation)
        signUpButton = findViewById(R.id.buttonMechanicSignUp)
        loginLink = findViewById(R.id.textViewLoginLinkMech)
        selectLocationButton = findViewById(R.id.buttonSelectLocation)

        signUpButton.setOnClickListener {
            registerMechanic()
        }

        // 'Select Location on Map' බොත්තම ක්ලික් කිරීම
        selectLocationButton.setOnClickListener {
            val intent = Intent(this, MapPickerActivity::class.java)
            locationPickerLauncher.launch(intent)
        }

        // locationEditText එක අතින් වෙනස් කිරීම වැළැක්වීමට
        locationEditText.keyListener = null
        locationEditText.isFocusable = false

        // Login Link
        loginLink.setOnClickListener {
            val intent = Intent(this, MechanicLoginActivity::class.java)
            startActivity(intent)
            finish()
        }
    }

    private fun registerMechanic() {
        val email = emailEditText.text.toString().trim()
        val password = passwordEditText.text.toString().trim()
        val garageName = garageNameEditText.text.toString().trim()

        if (email.isEmpty() || password.isEmpty() || garageName.isEmpty()) {
            Toast.makeText(this, "Please fill all fields.", Toast.LENGTH_SHORT).show()
            return
        }

        if (selectedLatitude == null || selectedLongitude == null) {
            Toast.makeText(this, "Please select your garage location on the map.", Toast.LENGTH_SHORT).show()
            return
        }

        if (password.length < 6) {
            Toast.makeText(this, "Password must be at least 6 characters.", Toast.LENGTH_SHORT).show()
            return
        }

        auth.createUserWithEmailAndPassword(email, password)
            .addOnCompleteListener(this) { task ->
                if (task.isSuccessful) {
                    val user = auth.currentUser
                    user?.let {
                        saveMechanicDetailsToFirestore(it.uid, email, garageName, selectedLatitude!!, selectedLongitude!!)
                    }
                } else {
                    Toast.makeText(this, "Registration failed: ${task.exception?.message}", Toast.LENGTH_LONG).show()
                }
            }
    }

    private fun saveMechanicDetailsToFirestore(uid: String, email: String, name: String, latitude: Double, longitude: Double) {

        val mechanic = hashMapOf(
            "email" to email,
            "name" to name,
            "latitude" to latitude,
            "longitude" to longitude,
            "rating" to 0.0,
            "contact" to ""
        )

        db.collection("mechanics").document(uid)
            .set(mechanic)
            .addOnSuccessListener {
                Toast.makeText(this, "Garage registration successful. Please log in.", Toast.LENGTH_SHORT).show()

                val intent = Intent(this, MechanicLoginActivity::class.java)
                startActivity(intent)
                finish()
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Database error: ${e.message}", Toast.LENGTH_LONG).show()
                auth.currentUser?.delete()
            }
    }
}