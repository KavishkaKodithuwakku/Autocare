package com.example.autocare.Onboard

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.autocare.R

class Onboard2Activity : AppCompatActivity() {

    // Onboard 2 හි 'NEXT' බොත්තම - XML හි 'buttonGetStarted' ලෙස නම් කර ඇත.
    private lateinit var getStartedButton: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()
        setContentView(R.layout.activity_onboard2)

        // R.id.main නිවැරදිව පරීක්ෂා කර ඇත (මෙය NullPointerException එක විසඳයි)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // 🔴 නිවැරදි කිරීම: XML එකේ ID එකට ගැලපේ
        getStartedButton = findViewById(R.id.buttonGetStarted)

        // Onboard 3 වෙත යොමු කරයි
        getStartedButton.setOnClickListener {
            val intent = Intent(this, Onboard3Activity::class.java)
            startActivity(intent)
        }
    }
}