package com.example.autocare

import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.EditText
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class ChatBoxActivity : AppCompatActivity() {

    private lateinit var chatLayout: LinearLayout
    private lateinit var messageInput: EditText
    private lateinit var scrollView: ScrollView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_chatbox)

        chatLayout = findViewById(R.id.chatLayout)
        messageInput = findViewById(R.id.messageInput)
        scrollView = findViewById(R.id.scrollView)

        val sendButton = findViewById<ImageButton>(R.id.sendButton)
        val btnBack = findViewById<ImageView>(R.id.btnBack)

        btnBack.setOnClickListener { finish() }

        // Example messages
        addMessage("Hello!", false)
        addMessage("Hello! How can I assist you today?", true)
        addMessage("I need help with my car", false)
        addMessage("What seems to be the issue?", true)
        addMessage("The check engine light is on", false)

        sendButton.setOnClickListener {
            val text = messageInput.text.toString().trim()
            if (text.isNotEmpty()) {
                addMessage(text, false)
                messageInput.text.clear()
            }
        }
    }

    private fun addMessage(text: String, isReceived: Boolean) {
        val messageView = TextView(this)
        messageView.text = text
        messageView.setPadding(20, 14, 20, 14)
        messageView.textSize = 15f

        val params = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.WRAP_CONTENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        )

        if (isReceived) {
            params.gravity = Gravity.START
            messageView.setBackgroundResource(R.drawable.received_message_bg)
            messageView.setTextColor(resources.getColor(android.R.color.white))
        } else {
            params.gravity = Gravity.END
            messageView.setBackgroundResource(R.drawable.sent_message_bg)
            messageView.setTextColor(resources.getColor(android.R.color.white))
        }

        params.setMargins(0, 10, 0, 10)
        messageView.layoutParams = params

        chatLayout.addView(messageView)
        scrollView.post { scrollView.fullScroll(View.FOCUS_DOWN) }
    }
}