package com.example.autocare

import android.graphics.Typeface
import android.os.Bundle
import android.view.Gravity
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.*

/* -----------------------------
   Minimal models (in-file for simplicity)
   ----------------------------- */
data class Mechanic(val id: Int, val name: String)
data class Review(
    val id: Int,
    val userId: Int,
    val mechanicId: Int,
    val mechanicName: String,
    val serviceType: String?,
    val rating: Int,
    val text: String,
    val date: String
)
data class CreateReviewRequest(
    val userId: Int = 1,
    val mechanicId: Int,
    val serviceType: String? = null,
    val rating: Int,
    val text: String
)

/* -----------------------------
   Retrofit interface (simple)
   ----------------------------- */
interface LocalApi {
    @GET("mechanics")
    suspend fun getMechanics(): List<Mechanic>

    @GET("reviews")
    suspend fun getReviews(@Query("userId") userId: Int? = null): List<Review>

    @POST("reviews")
    suspend fun postReview(@Body req: CreateReviewRequest): Review
}

/* -----------------------------
   Activity: FeedbackActivity (extends AppCompatActivity)
   ----------------------------- */
class FeedbackActivity : AppCompatActivity() {

    private lateinit var spinnerMechanic: Spinner
    private lateinit var etServiceType: EditText
    private lateinit var ratingBar: RatingBar
    private lateinit var etFeedback: EditText
    private lateinit var btnSubmit: Button
    private lateinit var reviewsContainer: LinearLayout
    private lateinit var btnBack: ImageView

    private lateinit var api: LocalApi
    private var mechanicsList: List<Mechanic> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_customerfeedback) // ensure this layout exists

        // find views
        spinnerMechanic = findViewById(R.id.spinnerMechanic)
        etServiceType = findViewById(R.id.etServiceType)
        ratingBar = findViewById(R.id.ratingBar)
        etFeedback = findViewById(R.id.etFeedback)
        btnSubmit = findViewById(R.id.btnSubmit)
        reviewsContainer = findViewById(R.id.reviewsContainer)
        btnBack = findViewById(R.id.btnBack)

        btnBack.setOnClickListener { finish() }

        // init retrofit (simple logging client)
        val logger = HttpLoggingInterceptor().apply { level = HttpLoggingInterceptor.Level.BODY }
        val client = OkHttpClient.Builder().addInterceptor(logger).build()

        val retrofit = Retrofit.Builder()
            .baseUrl("http://10.0.2.2:4000/") // emulator -> 10.0.2.2, change for real device
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()

        api = retrofit.create(LocalApi::class.java)

        // load mechanics & reviews
        loadMechanics()
        loadReviews()

        btnSubmit.setOnClickListener { submitReview() }
    }

    private fun loadMechanics() {
        lifecycleScope.launch {
            try {
                mechanicsList = api.getMechanics()
                val names = mechanicsList.map { it.name }
                val adapter = ArrayAdapter(
                    this@FeedbackActivity,
                    android.R.layout.simple_spinner_item,
                    names
                )
                adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
                spinnerMechanic.adapter = adapter
            } catch (e: Exception) {
                e.printStackTrace()
                Toast.makeText(this@FeedbackActivity, "Failed to load mechanics", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun loadReviews() {
        lifecycleScope.launch {
            try {
                val reviews = api.getReviews(1) // userId = 1 (demo)
                displayReviews(reviews)
            } catch (e: Exception) {
                e.printStackTrace()
                Toast.makeText(this@FeedbackActivity, "Failed to load reviews", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun submitReview() {
        val pos = spinnerMechanic.selectedItemPosition
        if (pos == AdapterView.INVALID_POSITION || pos >= mechanicsList.size) {
            Toast.makeText(this, "Choose a mechanic", Toast.LENGTH_SHORT).show()
            return
        }
        val mechId = mechanicsList[pos].id
        val service = etServiceType.text.toString().takeIf { it.isNotBlank() }
        val rating = ratingBar.rating.toInt()
        val text = etFeedback.text.toString().trim()

        if (rating == 0) {
            Toast.makeText(this, "Please give a rating", Toast.LENGTH_SHORT).show()
            return
        }

        val req = CreateReviewRequest(userId = 1, mechanicId = mechId, serviceType = service, rating = rating, text = text)

        lifecycleScope.launch {
            try {
                api.postReview(req)
                Toast.makeText(this@FeedbackActivity, "Review submitted", Toast.LENGTH_SHORT).show()
                // clear fields
                etServiceType.text.clear()
                etFeedback.text.clear()
                ratingBar.rating = 0f
                // refresh list
                val reviews = api.getReviews(1)
                displayReviews(reviews)
            } catch (e: Exception) {
                e.printStackTrace()
                Toast.makeText(this@FeedbackActivity, "Failed to submit review", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun displayReviews(reviews: List<Review>) {
        reviewsContainer.removeAllViews()

        val pad = (12 * resources.displayMetrics.density).toInt()

        for (r in reviews) {
            // outer container (card)
            val card = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                setPadding(pad)
                val params = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
                params.setMargins(0, 0, 0, pad)
                layoutParams = params
                setBackgroundResource(R.drawable.field_bg)
            }

            // avatar letter
            val avatar = TextView(this).apply {
                val size = (48 * resources.displayMetrics.density).toInt()
                layoutParams = LinearLayout.LayoutParams(size, size)
                gravity = Gravity.CENTER
                text = (r.mechanicName.firstOrNull()?.toString() ?: "A")
                setTextColor(ContextCompat.getColor(this@FeedbackActivity, android.R.color.white))
                setBackgroundResource(R.drawable.profile_bg)
                textSize = 18f
            }
            card.addView(avatar)

            // details vertical layout
            val details = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                val lp = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT)
                lp.weight = 1f
                lp.marginStart = (12 * resources.displayMetrics.density).toInt()
                layoutParams = lp
            }

            // first row (name + date)
            val rowTop = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
                gravity = Gravity.CENTER_VERTICAL
            }

            val tvName = TextView(this).apply {
                layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
                text = r.mechanicName
                setTextColor(ContextCompat.getColor(this@FeedbackActivity, android.R.color.white))
                setTypeface(null, Typeface.BOLD)
            }
            rowTop.addView(tvName)

            val tvDate = TextView(this).apply {
                layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT)
                text = r.date
                setTextColor(0xFF9CA3AF.toInt())
                textSize = 12f
            }
            rowTop.addView(tvDate)

            details.addView(rowTop)

            // stars
            val tvStars = TextView(this).apply {
                layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT)
                val stars = "★".repeat(r.rating) + "☆".repeat(5 - r.rating)
                text = stars
                setTextColor(0xFFF59E0B.toInt())
            }
            details.addView(tvStars)

            // feedback text
            val tvText = TextView(this).apply {
                layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT)
                text = r.text
                setTextColor(0xFFD1D5DB.toInt())
            }
            details.addView(tvText)

            card.addView(details)

            // actions column
            val actions = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER_VERTICAL
                layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT)
            }

            val tvHelpful = TextView(this).apply {
                text = "Helpful"
                setTextColor(0xFF9CA3AF.toInt())
                textSize = 12f
            }
            actions.addView(tvHelpful)

            val tvEdit = TextView(this).apply {
                text = "Edit"
                setTextColor(0xFF9CA3AF.toInt())
                textSize = 12f
                setOnClickListener {
                    Toast.makeText(this@FeedbackActivity, "Edit not implemented", Toast.LENGTH_SHORT).show()
                }
            }
            actions.addView(tvEdit)

            card.addView(actions)

            reviewsContainer.addView(card)
        }
    }
}
