package com.example.autocare.mechanic

import android.content.Intent
import android.os.Bundle
import android.widget.ImageView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.autocare.R
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*

class MechanicDashboardActivity : AppCompatActivity() {

    private lateinit var recycler: RecyclerView
    private lateinit var adapter: MechanicDashboardAdapter
    private lateinit var imgProfile: ImageView   // profile image view

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_messages)

        recycler = findViewById(R.id.recyclerMessages)
        recycler.layoutManager = LinearLayoutManager(this)

        imgProfile = findViewById(R.id.imgmecProfile)
        imgProfile.setOnClickListener {
            val intent = Intent(this, MechanicProfileActivity::class.java)
            startActivity(intent)
        }

        loadMechanicProfileImage()  // 🔹 load profile image

        val dataList = listOf(
            MechanicDashboardModel("KM-2829  Gtr", "The check engine light is on", "08:43", R.drawable.ic_car),
            MechanicDashboardModel("CAH-2525  Alto", "Hello", "Tue", R.drawable.ic_car),
            MechanicDashboardModel("CCA-2545  BYD", "How much", "Sun", R.drawable.ic_car),
            MechanicDashboardModel("KM-8798  Premio", "Okay no problem", "23 Mar", R.drawable.ic_car)
        )

        adapter = MechanicDashboardAdapter(dataList)
        recycler.adapter = adapter
    }

    private fun loadMechanicProfileImage() {
        val mechanicId = FirebaseAuth.getInstance().currentUser?.uid ?: return
        val dbRef = FirebaseDatabase.getInstance().getReference("mechanics").child(mechanicId)

        dbRef.addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val profileUrl = snapshot.child("profileImageUrl").getValue(String::class.java)
                if (!profileUrl.isNullOrEmpty()) {
                    Glide.with(this@MechanicDashboardActivity)
                        .load(profileUrl)
                        .circleCrop()  // make it circular
                        .placeholder(R.drawable.ic_user_avatar)  // default placeholder
                        .into(imgProfile)
                }
            }

            override fun onCancelled(error: DatabaseError) {
                // optional: log error
            }
        })
    }
}
