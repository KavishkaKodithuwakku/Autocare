package com.example.autocare // 🔴 Onboard වෙනුවට root package එක

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.autocare.R
import com.example.autocare.Onboard.Onboard1Activity // Onboard Package එකේ Activity එකකට යොමු කරයි

class SplashActivity : AppCompatActivity() {

    private val SPLASH_TIME_OUT: Long = 3000 // තත්පර 3

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()
        setContentView(R.layout.activity_splash)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        Handler(Looper.getMainLooper()).postDelayed({

            // ඊළඟට යා යුතු තිරය
            val intent = Intent(this, Onboard1Activity::class.java)
            startActivity(intent)

            finish() // Splash Activity එක වසා දමයි
        }, SPLASH_TIME_OUT)
    }
}