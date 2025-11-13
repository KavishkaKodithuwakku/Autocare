package com.example.autocare

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.ImageView
import android.widget.LinearLayout
import androidx.appcompat.app.AppCompatActivity

class ContactSupportActivity : AppCompatActivity() {

    private lateinit var btnBack: ImageView
    private lateinit var emailCard: LinearLayout
    private lateinit var phoneCard: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_contact_support)

        btnBack = findViewById(R.id.btnBack)
        emailCard = findViewById(R.id.emailCard)
        phoneCard = findViewById(R.id.phoneCard)

        btnBack.setOnClickListener { finish() }

        // Open email client
        emailCard.setOnClickListener {
            val intent = Intent(Intent.ACTION_SENDTO).apply {
                data = Uri.parse("mailto:support@autocare.com")
                putExtra(Intent.EXTRA_SUBJECT, "Support Request")
                putExtra(Intent.EXTRA_TEXT, "Hi AutoCare Team,\n\nI need help regarding...")
            }
            startActivity(intent)
        }

        // Dial phone number
        phoneCard.setOnClickListener {
            val intent = Intent(Intent.ACTION_DIAL).apply {
                data = Uri.parse("tel:+94771234567")
            }
            startActivity(intent)
        }
    }
}
