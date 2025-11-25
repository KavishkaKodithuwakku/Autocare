package com.example.autocare

import com.example.autocare.Message
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.storage.FirebaseStorage
import kotlinx.coroutines.tasks.await
import java.util.UUID

class ChatRepository {
    private val db = FirebaseFirestore.getInstance()
    private val storage = FirebaseStorage.getInstance()

    fun listenMessages(chatId: String, onChange: (List<Message>) -> Unit): ListenerRegistration {
        return db.collection("chats").document(chatId)
            .collection("messages")
            .orderBy("timestamp")
            .addSnapshotListener { snap, err ->
                if (err != null) {
                    err.printStackTrace()
                    return@addSnapshotListener
                }
                val list = snap?.documents?.mapNotNull { doc ->
                    val msg = doc.toObject(Message::class.java)
                    // Ensure message has the document ID for delete functionality
                    msg?.copy(id = doc.id)
                } ?: emptyList()
                onChange(list)
            }
    }

    fun sendMessage(chatId: String, message: Message, callback: (Boolean, Exception?) -> Unit) {
        val ref = db.collection("chats").document(chatId).collection("messages").document()
        val msg = message.copy(id = ref.id, status = "sent")
        ref.set(msg)
            .addOnSuccessListener {
                // Mark as delivered immediately after sending
                updateMessageStatus(chatId, ref.id, "delivered") { _, _ -> }
                callback(true, null)
            }
            .addOnFailureListener { e -> callback(false, e) }
    }

    fun updateMessageStatus(chatId: String, messageId: String, status: String, callback: (Boolean, Exception?) -> Unit) {
        db.collection("chats").document(chatId)
            .collection("messages")
            .document(messageId)
            .update("status", status)
            .addOnSuccessListener { callback(true, null) }
            .addOnFailureListener { e -> callback(false, e) }
    }

    suspend fun uploadImage(chatId: String, bytes: ByteArray): String {
        val path = "chat_images/$chatId/${UUID.randomUUID()}.jpg"
        val ref = storage.reference.child(path)
        ref.putBytes(bytes).await()
        return ref.downloadUrl.await().toString()
    }

    fun ensureChatExists(chatId: String, participants: List<String>) {
        val docRef = db.collection("chats").document(chatId)
        docRef.get().addOnSuccessListener { snap ->
            if (!snap.exists()) {
                val map = hashMapOf(
                    "participants" to participants,
                    "createdAt" to com.google.firebase.Timestamp.now()
                )
                docRef.set(map)
            }
        }
    }

    fun deleteMessage(chatId: String, messageId: String, callback: (Boolean, Exception?) -> Unit) {
        db.collection("chats").document(chatId)
            .collection("messages")
            .document(messageId)
            .delete()
            .addOnSuccessListener { callback(true, null) }
            .addOnFailureListener { e -> callback(false, e) }
    }

    fun deleteChat(chatId: String, callback: (Boolean, Exception?) -> Unit) {
        // Delete all messages in the chat first
        db.collection("chats").document(chatId)
            .collection("messages")
            .get()
            .addOnSuccessListener { messagesSnapshot ->
                val batch = db.batch()
                messagesSnapshot.documents.forEach { doc ->
                    batch.delete(doc.reference)
                }
                // Delete the chat document
                batch.delete(db.collection("chats").document(chatId))
                batch.commit()
                    .addOnSuccessListener { callback(true, null) }
                    .addOnFailureListener { e -> callback(false, e) }
            }
            .addOnFailureListener { e -> callback(false, e) }
    }
}