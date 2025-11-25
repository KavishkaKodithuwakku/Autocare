package com.example.autocare

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.view.View
import android.widget.EditText
import android.widget.ImageButton
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.autocare.ChatAdapter
import com.example.autocare.Message
import com.example.autocare.ChatRepository
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class ChatBoxActivity : AppCompatActivity() {
    private val PICK_IMAGE = 2001
    private val repo = ChatRepository()
    private val db = FirebaseFirestore.getInstance()

    private lateinit var recycler: RecyclerView
    private lateinit var input: EditText
    private lateinit var sendBtn: ImageButton
    private lateinit var photoBtn: ImageButton
    private val messages = mutableListOf<Message>()
    private lateinit var adapter: ChatAdapter

    private lateinit var myId: String
    private lateinit var myRole: String
    private lateinit var otherId: String
    private lateinit var chatId: String
    private var messageListener: ListenerRegistration? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_chatbox)

        // Read session (uid + role)
        val uid = SessionManager.getUserId(this)
        val role = SessionManager.getUserRole(this)
        if (uid.isNullOrEmpty() || role.isNullOrEmpty()) {
            Toast.makeText(this, "Please select user type and login first.", Toast.LENGTH_SHORT).show()
            val i = Intent(this, com.example.autocare.Onboard.UserSelectionActivity::class.java)
            startActivity(i)
            finish()
            return
        }
        myId = uid
        myRole = role

        // Get otherId from intent
        otherId = intent.getStringExtra("otherId") ?: ""
        if (otherId.isEmpty()) {
            Toast.makeText(this, "Invalid chat partner.", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        // chat id + ensure chat doc
        chatId = makeChatId(myId, otherId)
        repo.ensureChatExists(chatId, listOf(myId, otherId))

        // views
        recycler = findViewById(R.id.recyclerMessages)
        input = findViewById(R.id.messageInput)
        sendBtn = findViewById(R.id.sendButton)
        photoBtn = findViewById(R.id.photoButton)

        adapter = ChatAdapter(
            messages = messages,
            currentUserId = myId,
            onPhotoClick = { imageUrl ->
                // Open full screen image viewer
                if (!imageUrl.isNullOrEmpty()) {
                    try {
                        val intent = Intent(this, FullScreenImageActivity::class.java)
                        intent.putExtra("imageUrl", imageUrl)
                        startActivity(intent)
                    } catch (e: Exception) {
                        e.printStackTrace()
                        Toast.makeText(this, "Unable to open image", Toast.LENGTH_SHORT).show()
                    }
                }
            },
            onPhotoLongPress = { message ->
                // Show delete confirmation for photo
                if (message.senderId == myId) {
                    showDeleteConfirmation(message, isPhoto = true)
                }
            },
            onMessageLongPress = { message ->
                // Show delete confirmation for message
                if (message.senderId == myId) {
                    showDeleteConfirmation(message, isPhoto = false)
                }
            }
        )
        recycler.layoutManager = LinearLayoutManager(this)
        recycler.adapter = adapter

        // Photo button click - open image picker
        photoBtn.setOnClickListener {
            pickImage()
        }

        // Send button click - send text message
        sendBtn.setOnClickListener {
            val txt = input.text.toString().trim()
            if (txt.isNotEmpty()) {
                val msg = Message(
                    senderId = myId,
                    senderRole = myRole,
                    text = txt,
                    timestamp = System.currentTimeMillis(),
                    status = "sent"
                )
                repo.sendMessage(chatId, msg) { ok, ex ->
                    if (ok) runOnUiThread { input.text.clear() }
                    else {
                        ex?.printStackTrace()
                        runOnUiThread {
                            Toast.makeText(this, "Send failed: ${ex?.localizedMessage ?: ""}", Toast.LENGTH_SHORT).show()
                        }
                    }
                }
            }
        }

        // Load messages with real-time listener
        messageListener = repo.listenMessages(chatId) { list ->
            runOnUiThread {
                try {
                    messages.clear()
                    messages.addAll(list)
                    adapter.notifyDataSetChanged()
                    if (messages.isNotEmpty()) {
                        recycler.scrollToPosition(messages.size - 1)
                        // Mark incoming messages as delivered and seen
                        markIncomingMessagesAsSeen(list)
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        }

        // header info - try users collection first, then mechanics
        val profileThumb = findViewById<android.widget.ImageView>(R.id.profileThumb)
        val chatName = findViewById<android.widget.TextView>(R.id.chatName)
        db.collection("users").document(otherId).get().addOnSuccessListener { doc ->
            if (doc.exists()) {
                chatName.text = doc.getString("name") ?: otherId
                val url = doc.getString("profileUrl")
                if (!url.isNullOrEmpty()) {
                    com.bumptech.glide.Glide.with(this).load(url).into(profileThumb)
                }
            } else {
                // Try mechanics collection
                db.collection("mechanics").document(otherId).get().addOnSuccessListener { mechanicDoc ->
                    if (mechanicDoc.exists()) {
                        chatName.text = mechanicDoc.getString("name") ?: otherId
                        val url = mechanicDoc.getString("profileUrl") ?: mechanicDoc.getString("profileImageUrl")
                        if (!url.isNullOrEmpty()) {
                            com.bumptech.glide.Glide.with(this).load(url).into(profileThumb)
                        }
                    } else {
                        chatName.text = otherId
                    }
                }
            }
        }
        findViewById<View?>(R.id.btnBack)?.setOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }
    }

    private fun makeChatId(a: String, b: String): String {
        return if (a < b) "${a}${b}" else "${b}${a}"
    }

    private fun pickImage() {
        val i = Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
        startActivityForResult(i, PICK_IMAGE)
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (resultCode != Activity.RESULT_OK || data == null) return
        if (requestCode == PICK_IMAGE) {
            val uri: Uri = data.data ?: return
            val inputStream = contentResolver.openInputStream(uri) ?: return
            val bytes = inputStream.readBytes()
            lifecycleScope.launch {
                try {
                    val imageUrl = withContext(Dispatchers.IO) {
                        repo.uploadImage(chatId, bytes)
                    }
                    val msg = Message(
                        senderId = myId,
                        senderRole = myRole,
                        text = null,
                        imageUrl = imageUrl,
                        timestamp = System.currentTimeMillis(),
                        status = "sent"
                    )
                    repo.sendMessage(chatId, msg) { ok, ex ->
                        if (!ok) {
                            ex?.printStackTrace()
                            runOnUiThread {
                                Toast.makeText(this@ChatBoxActivity, "Image send failed", Toast.LENGTH_SHORT).show()
                            }
                        }
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                    runOnUiThread {
                        Toast.makeText(this@ChatBoxActivity, "Image upload failed", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }
    }

    private fun showDeleteConfirmation(message: Message, isPhoto: Boolean) {
        val messageText = if (isPhoto) "this photo" else "this message"
        AlertDialog.Builder(this)
            .setTitle("Delete Message")
            .setMessage("Are you sure you want to delete $messageText?")
            .setPositiveButton("Yes") { _, _ ->
                deleteMessage(message)
            }
            .setNegativeButton("No", null)
            .show()
    }

    private fun markIncomingMessagesAsSeen(messages: List<Message>) {
        // Mark all incoming messages as seen
        messages.forEach { msg ->
            if (msg.senderId != myId && msg.status != "seen" && msg.id.isNotEmpty()) {
                repo.updateMessageStatus(chatId, msg.id, "seen") { _, _ -> }
            }
        }
    }

    private fun deleteMessage(message: Message) {
        if (message.id.isEmpty()) {
            Toast.makeText(this, "Cannot delete message", Toast.LENGTH_SHORT).show()
            return
        }

        repo.deleteMessage(chatId, message.id) { success, exception ->
            runOnUiThread {
                if (success) {
                    Toast.makeText(this, "Message deleted", Toast.LENGTH_SHORT).show()
                } else {
                    exception?.printStackTrace()
                    Toast.makeText(this, "Failed to delete message", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        messageListener?.remove()
        messageListener = null
    }
}