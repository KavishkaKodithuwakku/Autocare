package com.example.autocare

import android.os.Bundle
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class MechanicDashboardActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private lateinit var db: FirebaseFirestore
    private lateinit var welcomeTextView: TextView
    private lateinit var dashboardContainer: androidx.constraintlayout.widget.ConstraintLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_mechanic_dashboard)


        auth = FirebaseAuth.getInstance()
        db = FirebaseFirestore.getInstance()

        dashboardContainer = findViewById(R.id.mechanic_dashboard_main)
        welcomeTextView = findViewById(R.id.textViewWelcomeMechanic)

        ViewCompat.setOnApplyWindowInsetsListener(dashboardContainer) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        loadMechanicData()
    }

    private fun loadMechanicData() {
        val userId = auth.currentUser?.uid ?: return


        db.collection("mechanics").document(userId).get()
            .addOnSuccessListener { document ->
                if (document.exists()) {

                    val mechanicName = document.getString("name") ?: "Mechanic"
                    welcomeTextView.text = "Welcome, $mechanicName!"
                } else {
                    welcomeTextView.text = "Welcome, Mechanic!"
                }
            }
            .addOnFailureListener {
                welcomeTextView.text = "Welcome (Error loading data)"
            }
    }
}