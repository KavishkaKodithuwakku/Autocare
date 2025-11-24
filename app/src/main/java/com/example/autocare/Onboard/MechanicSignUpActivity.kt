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

class MechanicSignUpActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private lateinit var db: FirebaseFirestore

    private lateinit var emailEditText: TextInputEditText
    private lateinit var passwordEditText: TextInputEditText
    private lateinit var garageNameEditText: TextInputEditText
    private lateinit var contactEditText: TextInputEditText
    private lateinit var signUpButton: Button
    private lateinit var loginLink: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_mechanic_sign_up)

        auth = FirebaseAuth.getInstance()
        db = FirebaseFirestore.getInstance()

        emailEditText = findViewById(R.id.editTextEmailMech)
        passwordEditText = findViewById(R.id.editTextPasswordMech)
        garageNameEditText = findViewById(R.id.editTextGarageName)
        contactEditText = findViewById(R.id.editTextContact)
        signUpButton = findViewById(R.id.buttonMechanicSignUp)
        loginLink = findViewById(R.id.textViewLoginLinkMech)

        signUpButton.setOnClickListener {
            registerMechanic()
        }

        loginLink.setOnClickListener {
            startActivity(Intent(this, MechanicLoginActivity::class.java))
            finish()
        }
    }

    private fun registerMechanic() {
        val email = emailEditText.text.toString().trim()
        val password = passwordEditText.text.toString().trim()
        val garageName = garageNameEditText.text.toString().trim()
        val contactNumber = contactEditText.text.toString().trim()

        if (email.isEmpty() || password.isEmpty() || garageName.isEmpty() || contactNumber.isEmpty()) {
            Toast.makeText(this, "Please fill all fields.", Toast.LENGTH_SHORT).show()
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
                        saveMechanicDetailsToFirestore(it.uid, email, garageName, contactNumber)
                    }
                } else {
                    Toast.makeText(this, "Registration failed: ${task.exception?.message}", Toast.LENGTH_LONG).show()
                }
            }
    }

    private fun saveMechanicDetailsToFirestore(uid: String, email: String, name: String, contact: String) {

        val mechanic = hashMapOf(
            "email" to email,
            "name" to name,
            "contact" to contact,
            "rating" to 0.0,
            "isListed" to false
        )

        db.collection("mechanics").document(uid)
            .set(mechanic)
            .addOnSuccessListener {
                Toast.makeText(this, "Registration successful. Please log in.", Toast.LENGTH_SHORT).show()
                startActivity(Intent(this, MechanicLoginActivity::class.java))
                finish()
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Database error: ${e.message}", Toast.LENGTH_LONG).show()
                auth.currentUser?.delete()
            }
    }
}
