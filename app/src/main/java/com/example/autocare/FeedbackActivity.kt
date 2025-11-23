package com.example.autocare

import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.autocare.models.ReviewModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import java.text.SimpleDateFormat
import java.util.*
import kotlin.collections.ArrayList

class FeedbackActivity : AppCompatActivity() {

    private lateinit var spinner: Spinner
    private lateinit var etService: EditText
    private lateinit var etFeedback: EditText
    private lateinit var ratingBar: RatingBar
    private lateinit var btnSubmit: Button
    private lateinit var recycler: RecyclerView

    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    private val reviewList = ArrayList<ReviewModel>()
    private lateinit var adapter: ReviewAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.feedback_activity)

        spinner = findViewById(R.id.spinnerMechanic)
        etService = findViewById(R.id.etServiceType)
        etFeedback = findViewById(R.id.etFeedback)
        ratingBar = findViewById(R.id.ratingBar)
        btnSubmit = findViewById(R.id.btnSubmit)
        recycler = findViewById(R.id.reviewRecycler)

        adapter = ReviewAdapter(reviewList, ::onEditClick, ::onDeleteClick)
        recycler.layoutManager = LinearLayoutManager(this)
        recycler.adapter = adapter

        loadMechanics()
        loadReviews()

        btnSubmit.setOnClickListener { submitFeedback() }
    }

    private fun loadMechanics() {
        db.collection("mechanics").get().addOnSuccessListener {
            val names = it.map { doc -> doc.getString("name")!! }
            val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, names)
            spinner.adapter = adapter
        }
    }

    private fun submitFeedback() {
        val mech = spinner.selectedItem.toString()
        val service = etService.text.toString()
        val feedback = etFeedback.text.toString()
        val rating = ratingBar.rating

        val id = db.collection("reviews").document().id

        val data = ReviewModel(
            reviewId = id,
            userId = auth.uid!!,
            mechanic = mech,
            serviceType = service,
            feedback = feedback,
            rating = rating,
            date = System.currentTimeMillis()
        )

        db.collection("reviews").document(id).set(data)
            .addOnSuccessListener {
                Toast.makeText(this, "Feedback submitted!", Toast.LENGTH_SHORT).show()
                etFeedback.setText("")
                ratingBar.rating = 0f
            }
    }

    private fun loadReviews() {
        db.collection("reviews")
            .whereEqualTo("userId", auth.uid)
            .addSnapshotListener { snapshot, _ ->
                reviewList.clear()
                snapshot?.forEach { reviewList.add(it.toObject(ReviewModel::class.java)) }
                adapter.notifyDataSetChanged()
            }
    }

    private fun onDeleteClick(review: ReviewModel) {
        db.collection("reviews").document(review.reviewId).delete()
    }

    private fun onEditClick(review: ReviewModel) {
        val dialog = AlertDialog.Builder(this)
        val input = EditText(this)
        input.setText(review.feedback)

        dialog.setTitle("Edit Feedback")
        dialog.setView(input)

        dialog.setPositiveButton("Update") { _, _ ->
            db.collection("reviews").document(review.reviewId)
                .update("feedback", input.text.toString())
        }
        dialog.setNegativeButton("Cancel", null)
        dialog.show()
    }
}
