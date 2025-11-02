package com.example.autocare.Onboard

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.autocare.R

class Onboard1Activity : AppCompatActivity() {

    private lateinit var nextButton: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // ඔබ තවමත් Onboard2Activity.kt ගොනුව නිර්මාණය කර නොමැති නම්,
        // මෙම Activity එකෙන් Onboard2Activity වෙත යන විට යෙදුම නැවතත් crash විය හැක.

        enableEdgeToEdge()
        setContentView(R.layout.activity_onboard1)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        nextButton = findViewById(R.id.buttonNext1)

        // Next Button Click Listener - Onboarding 2 වෙත යොමු කරයි
        nextButton.setOnClickListener {
            val intent = Intent(this, Onboard2Activity::class.java)
            startActivity(intent)
        }
    }
}