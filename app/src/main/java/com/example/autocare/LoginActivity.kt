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
import com.example.autocare.DashboardActivity
import com.example.autocare.HomeFragment
import com.example.autocare.R
import com.example.autocare.MainActivity
import com.example.autocare.Onboard.ForgotPasswordActivity
import com.google.android.material.textfield.TextInputEditText

// 🔴 අවශ්‍ය Firebase Import
import com.google.firebase.auth.FirebaseAuth

class LoginActivity : AppCompatActivity() {

    private lateinit var emailEditText: TextInputEditText
    private lateinit var passwordEditText: TextInputEditText
    private lateinit var loginButton: Button
    private lateinit var signUpPrompt: TextView
    private lateinit var forgotPasswordPrompt: TextView

    // 🔴 Firebase Instance
    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_login)

        // 🔴 Firebase Auth Initialize කිරීම
        auth = FirebaseAuth.getInstance()

        // Edge-to-Edge display සදහා padding සපයයි
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // 1. UI මූලද්‍රව්‍ය සොයා ගැනීම (Initialize)
        emailEditText = findViewById(R.id.editTextEmail)
        passwordEditText = findViewById(R.id.editTextPassword)
        loginButton = findViewById(R.id.buttonLogin)
        signUpPrompt = findViewById(R.id.textSignUpPrompt)
        forgotPasswordPrompt = findViewById(R.id.textViewForgotPassword)

        // 2. Login බොත්තම Click Listener
        loginButton.setOnClickListener {
            performLogin()
        }

        // 3. Sign Up වෙත මාරු වීම
        signUpPrompt.setOnClickListener {
            val intent = Intent(this, SignUpActivity::class.java)
            startActivity(intent)
        }

        // 4. Forgot Password වෙත මාරු වීම
        forgotPasswordPrompt.setOnClickListener {
            val intent = Intent(this, ForgotPasswordActivity::class.java)
            startActivity(intent)
        }
    }

    private fun performLogin() {
        val email = emailEditText.text.toString().trim()
        val password = passwordEditText.text.toString().trim()

        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Please fill in both email and password.", Toast.LENGTH_SHORT).show()
            return
        }

        // 🔴 Firebase Authentication හරහා Login කිරීම
        auth.signInWithEmailAndPassword(email, password)
            .addOnCompleteListener(this) { task ->
                if (task.isSuccessful) {
                    // සාර්ථකව පිවිසීම
                    Toast.makeText(this, "Login Successful!", Toast.LENGTH_LONG).show()

                    // MainActivity වෙත යොමු කරයි
                    val intent = Intent(this, DashboardActivity::class.java)
                    // පෙර තිබූ Activities ඉවත් කරයි.
                    intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    startActivity(intent)
                    finish()
                } else {
                    // අසාර්ථක වූ විට (වැරදි Email හෝ Password)
                    Toast.makeText(this, "Login Failed. Check your email or password.", Toast.LENGTH_LONG).show()
                }
            }
    }
}