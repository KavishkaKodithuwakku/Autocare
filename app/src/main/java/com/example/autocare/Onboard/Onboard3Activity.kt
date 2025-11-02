package com.example.autocare.Onboard

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.autocare.R
import com.example.autocare.Auth.LoginActivity // 🔴 Login Activity වෙත යොමු කරයි

class Onboard3Activity : AppCompatActivity() {

    private lateinit var getStartedButton: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()
        setContentView(R.layout.activity_onboard3)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        getStartedButton = findViewById(R.id.buttonGetStartedFinal)

        getStartedButton.setOnClickListener {

            // 🔴 Login තිරය වෙත යොමු කරයි.
            val intent = Intent(this, LoginActivity::class.java)
            startActivity(intent)

            // Onboarding Activity සියල්ල වසා දමයි
            finishAffinity()
        }
    }
}