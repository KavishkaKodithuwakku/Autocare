package com.example.autocare.Onboard

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.appcompat.app.AppCompatActivity

import com.example.autocare.HomeFragment
import com.example.autocare.R

class SplashActivity: AppCompatActivity() {

    private val splashTimeOut: Long = 3000 // 3 seconds

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash)

        // Hide status bar for full screen
        supportActionBar?.hide()

        Handler(Looper.getMainLooper()).postDelayed({
            startActivity(Intent(this, HomeFragment::class.java))
            finish()
        }, splashTimeOut)

        // Optional: Add fade animation
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
    }
}