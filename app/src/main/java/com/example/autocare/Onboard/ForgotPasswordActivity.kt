package com.example.autocare.Auth

import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.autocare.R
import com.google.android.material.textfield.TextInputEditText

// 🔴 Firebase Import
import com.google.firebase.auth.FirebaseAuth

class ForgotPasswordActivity : AppCompatActivity() {

    private lateinit var emailEditText: TextInputEditText
    private lateinit var resetButton: Button

    // 🔴 Firebase Auth Instance
    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_forgot_password)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // 🔴 Initialize Firebase Auth
        auth = FirebaseAuth.getInstance()

        emailEditText = findViewById(R.id.editTextEmailReset)
        resetButton = findViewById(R.id.buttonResetPassword)

        resetButton.setOnClickListener {
            sendResetLink()
        }
    }

    private fun sendResetLink() {
        val email = emailEditText.text.toString().trim()

        if (email.isEmpty()) {
            Toast.makeText(this, "Please enter your email address.", Toast.LENGTH_SHORT).show()
            return
        }

        // 🔴 Firebase Authentication හරහා Password Reset Email එක යවයි
        auth.sendPasswordResetEmail(email)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    // සාර්ථකව Email එක යැවූ පසු
                    Toast.makeText(
                        this,
                        "Password reset link sent to $email. Check your inbox.",
                        Toast.LENGTH_LONG
                    ).show()

                    // සාර්ථකව Email එක යැවීමෙන් පසු, නැවත Login තිරයට යොමු කරයි
                    finish()
                } else {
                    // අසාර්ථක වූ විට (උදා: එවැනි Email එකක් ලියාපදිංචි වී නොමැති නම්)
                    val errorMessage = task.exception?.message ?: "Failed to send reset email. Please try again."
                    Toast.makeText(this, errorMessage, Toast.LENGTH_LONG).show()
                }
            }
    }
}