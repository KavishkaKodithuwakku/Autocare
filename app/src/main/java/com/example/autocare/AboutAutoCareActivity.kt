package com.example.autocare

import android.os.Bundle
import android.widget.ImageView
import androidx.appcompat.app.AppCompatActivity

class AboutAutoCareActivity : AppCompatActivity() {

    private lateinit var btnBack: ImageView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_about_autocare)

        btnBack = findViewById(R.id.btnBack)
        btnBack.setOnClickListener { finish() }
    }
}
