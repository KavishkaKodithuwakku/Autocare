package com.example.autocare.Auth

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.autocare.R
import com.google.android.material.textfield.TextInputEditText

// 🔴 අවශ්‍ය Firebase Imports
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.Timestamp

class SignUpActivity : AppCompatActivity() {

    private lateinit var nameEditText: TextInputEditText
    private lateinit var emailEditText: TextInputEditText
    private lateinit var passwordEditText: TextInputEditText
    private lateinit var signUpButton: Button
    private lateinit var loginPrompt: TextView

    // 🔴 Firebase Instances
    private lateinit var auth: FirebaseAuth
    private lateinit var db: FirebaseFirestore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_sign_up)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // 🔴 Firebase Instances Initialize කිරීම
        auth = FirebaseAuth.getInstance()
        db = FirebaseFirestore.getInstance()

        // UI මූලද්‍රව්‍ය Initialize කිරීම
        nameEditText = findViewById(R.id.editTextName)
        emailEditText = findViewById(R.id.editTextEmail)
        passwordEditText = findViewById(R.id.editTextPassword)
        signUpButton = findViewById(R.id.buttonSignUp)
        loginPrompt = findViewById(R.id.textLoginPrompt)

        // Sign Up බොත්තම
        signUpButton.setOnClickListener {
            performSignUp()
        }

        // Login වෙත මාරු වීම
        loginPrompt.setOnClickListener {
            val intent = Intent(this, LoginActivity::class.java)
            startActivity(intent)
            finish()
        }
    }

    private fun performSignUp() {
        val name = nameEditText.text.toString().trim()
        val email = emailEditText.text.toString().trim()
        val password = passwordEditText.text.toString().trim()

        if (name.isEmpty() || email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Please fill in all fields.", Toast.LENGTH_SHORT).show()
            return
        }

        if (password.length < 6) {
            Toast.makeText(this, "Password must be at least 6 characters.", Toast.LENGTH_SHORT).show()
            return
        }

        // 🔴 1. Firebase Authentication හරහා User ලියාපදිංචි කිරීම
        auth.createUserWithEmailAndPassword(email, password)
            .addOnCompleteListener(this) { task ->
                if (task.isSuccessful) {
                    val user = auth.currentUser
                    if (user != null) {
                        // 🔴 2. සාර්ථක නම් Firestore වල User Data Save කරන්න
                        saveUserDataToFirestore(user.uid, name, email)
                    }

                } else {
                    // අසාර්ථක වූ විට
                    Toast.makeText(this, "Registration failed: ${task.exception?.message}", Toast.LENGTH_LONG).show()
                }
            }
    }

    private fun saveUserDataToFirestore(uid: String, name: String, email: String) {
        // Map එකක් ලෙස User Data සකස් කිරීම
        val userMap = hashMapOf(
            "name" to name,
            "email" to email,
            "createdAt" to Timestamp.now()
        )

        // users Collection එකේ, User ID එක Document ID ලෙස භාවිතා කර දත්ත Save කිරීම
        db.collection("users").document(uid)
            .set(userMap)
            .addOnSuccessListener {
                Toast.makeText(this, "Registration Successful!", Toast.LENGTH_LONG).show()

                // Login Activity වෙත මාරු වී SignUp Activity වසා දමයි
                val intent = Intent(this, LoginActivity::class.java)
                startActivity(intent)
                finish()
            }
            .addOnFailureListener {
                Toast.makeText(this, "Database error: Failed to save user data.", Toast.LENGTH_LONG).show()
            }
    }
}