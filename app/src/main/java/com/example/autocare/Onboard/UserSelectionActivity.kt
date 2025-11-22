package com.example.autocare.Onboard

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.autocare.R
import com.example.autocare.Auth.LoginActivity // 🟢 LoginActivity import කරන්න

class UserSelectionActivity : AppCompatActivity() {

    // 🟢 Buttons සඳහා references සාදා ගන්න
    private lateinit var buttonUser: Button
    private lateinit var buttonMechanic: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_user_selection)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // 🟢 Layout එකෙන් Buttons සොයා ගන්න
        buttonUser = findViewById(R.id.buttonUser)
        buttonMechanic = findViewById(R.id.buttonMechanic)

        // --- 1. Vehicle Owner (USER) බොත්තම ක්ලික් කළ විට ---
        buttonUser.setOnClickListener {
            // LoginActivity වෙත යාමට Intent එක සාදන්න
            val intent = Intent(this, LoginActivity::class.java)
            startActivity(intent)

            // අවශ්‍ය නම්, UserSelectionActivity එක වසා දැමීමට finish() භාවිතා කළ හැක
            // finish()
        }

        // --- 2. Mechanic/Garage බොත්තම ක්ලික් කළ විට (අවශ්‍ය නම් වෙනත් Activity එකකට යන්න) ---
        // දැනට මෙහි කිසිවක් සිදු නොවේ.
        // buttonMechanic.setOnClickListener {
        //     val intent = Intent(this, /* Mechanic Login Activity */::class.java)
        //     startActivity(intent)
        // }
    }
}