package com.example.autocare.mechanic

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.example.autocare.AboutAutoCareActivity
import com.example.autocare.ContactSupportActivity
import com.example.autocare.R
import com.example.autocare.Onboard.ForgotPasswordActivity
import com.example.autocare.Onboard.MechanicLoginActivity

class MechanicProfileActivity : AppCompatActivity() {

    private lateinit var tvMechanicName: TextView
    private lateinit var layoutServices: LinearLayout
    private lateinit var ratingBar: RatingBar
    private lateinit var switchAvailability: Switch

    private lateinit var btnEditProfile: LinearLayout
    private lateinit var btnAddService: LinearLayout
    private lateinit var btnLogout: Button
    private lateinit var btnChangePassword: LinearLayout
    private lateinit var btnContactSupport: LinearLayout
    private lateinit var btnAbout: LinearLayout
    private lateinit var imgAvatar: ImageView

    companion object {
        const val EDIT_PROFILE_REQUEST = 1001
        const val ADD_SERVICE_REQUEST = 1002
    }

    // Sample mechanic profile (replace with Firebase fetch in real app)
    private val mechanicProfile = MechanicProfile(
        name = "AutoCare",
        services = mutableListOf("Engine Service", "Tire Change", "Battery Replacement"),
        rating = 4.5f,
        isAvailable = true

    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.mechanic_profile)

        // Initialize views
        imgAvatar = findViewById(R.id.imgAvatar)
        tvMechanicName = findViewById(R.id.tvMechanicName)
        layoutServices = findViewById(R.id.layoutServices)
        ratingBar = findViewById(R.id.ratingBar)
        switchAvailability = findViewById(R.id.switchAvailability)

        btnEditProfile = findViewById(R.id.btnEditProfile)
        btnAddService = findViewById(R.id.btnAddService)
        btnLogout = findViewById(R.id.btnLogout)
        btnChangePassword = findViewById(R.id.btnChangePassword)
        btnContactSupport = findViewById(R.id.btnSupport)
        btnAbout = findViewById(R.id.btnAbout)

        bindProfile(mechanicProfile)

        // ----------------------------
        //        CLICK HANDLERS
        // ----------------------------

        // Edit Profile
        btnEditProfile.setOnClickListener {
            val intent = Intent(this, EditMechanicProfileActivity::class.java)
            intent.putExtra("currentName", tvMechanicName.text.toString())
            startActivityForResult(intent, EDIT_PROFILE_REQUEST)
        }

        // Add Service
        btnAddService.setOnClickListener {
            val intent = Intent(this, AddServiceActivity::class.java)
            startActivityForResult(intent, ADD_SERVICE_REQUEST)
        }

        // Logout
        btnLogout.setOnClickListener {
            Toast.makeText(this, "Logging out...", Toast.LENGTH_SHORT).show()
            val intent = Intent(this, MechanicLoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
        }

        // Change Password
        btnChangePassword.setOnClickListener {
            startActivity(Intent(this, ForgotPasswordActivity::class.java))
        }

        // Contact Support
        btnContactSupport.setOnClickListener {
            startActivity(Intent(this, ContactSupportActivity::class.java))
        }

        // About AutoCare
        btnAbout.setOnClickListener {
            startActivity(Intent(this, AboutAutoCareActivity::class.java))
        }
    }

    private fun bindProfile(profile: MechanicProfile) {
        tvMechanicName.text = profile.name
        ratingBar.rating = profile.rating
        switchAvailability.isChecked = profile.isAvailable


        // Display services
        layoutServices.removeAllViews()
        for (service in profile.services) {
            val chip = TextView(this).apply {
                text = service
                setBackgroundResource(R.drawable.bg_card_profile)
                setTextColor(resources.getColor(android.R.color.white))
                setPadding(30, 10, 30, 10)
                textSize = 14f
                val params = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                )
                params.setMargins(10, 0, 0, 0)
                layoutParams = params

                // DELETE service on long click
                setOnLongClickListener {
                    val index = layoutServices.indexOfChild(this)
                    if (index != -1) {
                        profile.services.removeAt(index)  // remove from list
                        layoutServices.removeViewAt(index) // remove from UI
                        Toast.makeText(this@MechanicProfileActivity, "Service deleted", Toast.LENGTH_SHORT).show()
                    }
                    true
                }
            }
            layoutServices.addView(chip)
        }
    }


    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == EDIT_PROFILE_REQUEST && resultCode == RESULT_OK) {
            val updatedName = data?.getStringExtra("updatedName")
            val updatedImage = data?.getStringExtra("updatedImageUrl")

            updatedName?.let { tvMechanicName.text = it }

            if (!updatedImage.isNullOrEmpty()) {
                Glide.with(this)
                    .load(updatedImage)
                    .circleCrop()
                    .into(imgAvatar)
            }
        }

        if (requestCode == ADD_SERVICE_REQUEST && resultCode == RESULT_OK) {
            val newService = data?.getStringExtra("newService")
            newService?.let {
                // Add to UI dynamically
                val chip = TextView(this).apply {
                    text = it
                    setBackgroundResource(R.drawable.bg_card_profile)
                    setTextColor(resources.getColor(android.R.color.white))
                    setPadding(30, 10, 30, 10)
                    textSize = 14f
                    val params = LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                    )
                    params.setMargins(10, 0, 0, 0)
                    layoutParams = params
                }
                layoutServices.addView(chip)

                Toast.makeText(this, "Service added: $it", Toast.LENGTH_SHORT).show()
            }
        }
    }
}

private fun List<String>.removeAt(index: Int) {}
