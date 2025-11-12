package com.example.autocare

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.view.*
import android.widget.*
import androidx.fragment.app.Fragment
import coil.load
import coil.transform.CircleCropTransformation
import com.example.autocare.Auth.LoginActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*

class ProfileFragment : Fragment() {

    private lateinit var imageAvatar: ImageView
    private lateinit var tvUserName: TextView
    private lateinit var databaseRef: DatabaseReference
    private lateinit var auth: FirebaseAuth

    private val EDIT_PROFILE_REQUEST = 1001

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_profile, container, false)

        imageAvatar = view.findViewById(R.id.imgAvatar)
        tvUserName = view.findViewById(R.id.tvUserName)
        auth = FirebaseAuth.getInstance()
        databaseRef = FirebaseDatabase.getInstance().getReference("users")

        // Get current user ID
        val uid = auth.currentUser?.uid ?: return view

        // Real-time update listener
        databaseRef.child(uid).addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val name = snapshot.child("name").getValue(String::class.java)
                val imageUrl = snapshot.child("profileImageUrl").getValue(String::class.java)

                // Update UI
                tvUserName.text = name ?: "User"

                if (!imageUrl.isNullOrEmpty()) {
                    imageAvatar.load(imageUrl) {
                        transformations(CircleCropTransformation()) // Make image circular
                        placeholder(R.drawable.ic_user_avatar) // Optional placeholder
                        error(R.drawable.ic_user_avatar)       // Optional error image
                    }
                } else {
                    imageAvatar.setImageResource(R.drawable.ic_user_avatar)
                }
            }

            override fun onCancelled(error: DatabaseError) {
                // Optional: show a toast or log error
            }
        })

        // Edit Profile button click
        view.findViewById<View>(R.id.btnEditProfile)?.setOnClickListener {
            val intent = Intent(requireContext(), EditProfileActivity::class.java)
            intent.putExtra("currentName", tvUserName.text.toString())
            startActivityForResult(intent, EDIT_PROFILE_REQUEST)
        }

        // Logout button click
        view.findViewById<View>(R.id.btnLogout)?.setOnClickListener {
            auth.signOut()
            val intent = Intent(requireContext(), LoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
        }

        return view
    }

    // Update UI immediately after returning from EditProfileActivity
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == EDIT_PROFILE_REQUEST && resultCode == Activity.RESULT_OK && data != null) {
            data.getStringExtra("updatedName")?.let { tvUserName.text = it }
            data.getStringExtra("updatedImageUrl")?.let { url ->
                if (url.isNotEmpty()) {
                    imageAvatar.load(url) {
                        transformations(CircleCropTransformation())
                        placeholder(R.drawable.ic_user_avatar)
                        error(R.drawable.ic_user_avatar)
                    }
                }
            }
        }
    }
}
