package com.example.autocare

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.autocare.adapters.ChatListAdapter
import com.example.autocare.models.ChatListItem
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.*
import kotlinx.coroutines.tasks.await

class MessagesFragment : Fragment() {

    private val db = FirebaseFirestore.getInstance()
    private lateinit var recyclerChats: RecyclerView
    private val chatItems = mutableListOf<ChatListItem>()
    private lateinit var adapter: ChatListAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_messages, container, false)

        // Get current user info using SessionManager singleton
        val currentUid = SessionManager.getUserId(requireContext()) ?: ""
        val currentType = SessionManager.getUserRole(requireContext()) ?: "user"

        recyclerChats = view.findViewById(R.id.recyclerMessages)

        adapter = ChatListAdapter(chatItems) { item ->
            val i = Intent(requireContext(), ChatBoxActivity::class.java)
            i.putExtra("otherId", item.otherId)
            startActivity(i)
        }

        recyclerChats.layoutManager = LinearLayoutManager(requireContext())
        recyclerChats.adapter = adapter

        loadChatsForCurrentUser(currentUid, currentType)

        view.findViewById<View>(R.id.btnBack)?.setOnClickListener {
            requireActivity().onBackPressed()
        }

        return view
    }

    private fun loadChatsForCurrentUser(currentUid: String, currentType: String) {
        db.collection("chats")
            .whereArrayContains("participants", currentUid)
            .addSnapshotListener { snap, exc ->
                if (exc != null || snap == null) return@addSnapshotListener

                chatItems.clear()

                snap.documents.forEach { doc ->
                    val chatId = doc.id
                    val participants = doc.get("participants") as? List<*>
                    val otherId = participants?.firstOrNull { it != currentUid }?.toString() ?: ""
                    if (otherId.isEmpty()) return@forEach

                    GlobalScope.launch(Dispatchers.Main) {
                        try {
                            val userSnap = db.collection("users").document(otherId).get().await()
                            val otherType = userSnap.getString("type") ?: "user"
                            val otherName = userSnap.getString("name") ?: otherId
                            val profileUrl = userSnap.getString("profileUrl")

                            // Filter: only user ↔ mechanic chats
                            if ((currentType == "user" && otherType == "mechanic") ||
                                (currentType == "mechanic" && otherType == "user")
                            ) {
                                val lastMsgSnap = db.collection("chats").document(chatId)
                                    .collection("messages")
                                    .orderBy("timestamp")
                                    .limitToLast(1)
                                    .get()
                                    .await()

                                val lastDoc = lastMsgSnap.documents.firstOrNull()
                                val lastText = lastDoc?.getString("text")
                                    ?: if (lastDoc?.getString("imageUrl") != null) "[Image]" else ""
                                val ts = lastDoc?.getLong("timestamp") ?: 0L
                                val time = if (ts > 0L) java.text.SimpleDateFormat("hh:mm a").format(java.util.Date(ts)) else ""

                                chatItems.add(
                                    ChatListItem(
                                        chatId = chatId,
                                        otherId = otherId,
                                        name = otherName,
                                        lastMessage = lastText,
                                        time = time,
                                        profileUrl = profileUrl
                                    )
                                )
                                adapter.notifyDataSetChanged()
                            }

                        } catch (e: Exception) {
                            e.printStackTrace()
                        }
                    }
                }
            }
    }
}
