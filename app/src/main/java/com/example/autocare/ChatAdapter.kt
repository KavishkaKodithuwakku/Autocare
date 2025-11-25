package com.example.autocare

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.drawable.DrawableTransitionOptions
import com.example.autocare.R
import com.example.autocare.Message

class ChatAdapter(
    private val messages: List<Message>,
    private val currentUserId: String,
    private val onPhotoClick: (String) -> Unit,
    private val onPhotoLongPress: (Message) -> Unit,
    private val onMessageLongPress: (Message) -> Unit
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private val TYPE_INCOMING = 0
    private val TYPE_OUTGOING = 1

    inner class IncomingVH(view: View) : RecyclerView.ViewHolder(view) {
        val tvMessage: TextView = view.findViewById(R.id.msgText)
        val img: ImageView = view.findViewById(R.id.msgImage)
    }
    inner class OutgoingVH(view: View) : RecyclerView.ViewHolder(view) {
        val tvMessage: TextView = view.findViewById(R.id.msgText)
        val img: ImageView = view.findViewById(R.id.msgImage)
        val tvStatus: TextView? = view.findViewById(R.id.msgStatus)
    }

    override fun getItemViewType(position: Int): Int {
        if (position < 0 || position >= messages.size) return TYPE_INCOMING
        return if (messages[position].senderId == currentUserId) TYPE_OUTGOING else TYPE_INCOMING
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return if (viewType == TYPE_OUTGOING) {
            val v = LayoutInflater.from(parent.context).inflate(R.layout.item_message_outgoing, parent, false)
            OutgoingVH(v)
        } else {
            val v = LayoutInflater.from(parent.context).inflate(R.layout.item_message_incoming, parent, false)
            IncomingVH(v)
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        if (position < 0 || position >= messages.size) return

        val msg = messages[position]

        if (holder is OutgoingVH) {
            // Text message
            if (!msg.text.isNullOrEmpty()) {
                holder.tvMessage.visibility = View.VISIBLE
                holder.tvMessage.text = msg.text
                // Long press on text message
                holder.tvMessage.setOnLongClickListener {
                    onMessageLongPress(msg)
                    true
                }
            } else {
                holder.tvMessage.visibility = View.GONE
            }

            // Show message status (only for outgoing messages)
            holder.tvStatus?.let { statusView ->
                statusView.visibility = View.VISIBLE
                statusView.text = when (msg.status) {
                    "seen" -> "✓✓ Seen"
                    "delivered" -> "✓✓ Delivered"
                    else -> "✓ Sent"
                }
            }

            // Image message
            if (!msg.imageUrl.isNullOrEmpty()) {
                holder.img.visibility = View.VISIBLE
                Glide.with(holder.itemView.context)
                    .load(msg.imageUrl)
                    .transition(DrawableTransitionOptions.withCrossFade())
                    .placeholder(R.drawable.icon_profile)
                    .error(R.drawable.icon_profile)
                    .into(holder.img)

                // Single tap to view full screen
                holder.img.setOnClickListener {
                    val url = msg.imageUrl
                    if (!url.isNullOrEmpty()) {
                        onPhotoClick(url)
                    }
                }

                // Long press to delete
                holder.img.setOnLongClickListener {
                    onPhotoLongPress(msg)
                    true
                }
            } else {
                holder.img.visibility = View.GONE
            }

        } else if (holder is IncomingVH) {
            // Text message
            if (!msg.text.isNullOrEmpty()) {
                holder.tvMessage.visibility = View.VISIBLE
                holder.tvMessage.text = msg.text
                // Long press on text message
                holder.tvMessage.setOnLongClickListener {
                    onMessageLongPress(msg)
                    true
                }
            } else {
                holder.tvMessage.visibility = View.GONE
            }

            // Image message
            if (!msg.imageUrl.isNullOrEmpty()) {
                holder.img.visibility = View.VISIBLE
                Glide.with(holder.itemView.context)
                    .load(msg.imageUrl)
                    .transition(DrawableTransitionOptions.withCrossFade())
                    .placeholder(R.drawable.icon_profile)
                    .error(R.drawable.icon_profile)
                    .into(holder.img)

                // Single tap to view full screen
                holder.img.setOnClickListener {
                    val url = msg.imageUrl
                    if (!url.isNullOrEmpty()) {
                        onPhotoClick(url)
                    }
                }

                // Long press to delete (only for own messages)
                if (msg.senderId == currentUserId) {
                    holder.img.setOnLongClickListener {
                        onPhotoLongPress(msg)
                        true
                    }
                } else {
                    holder.img.setOnLongClickListener(null)
                }
            } else {
                holder.img.visibility = View.GONE
            }
        }
    }

    override fun getItemCount(): Int = messages.size
}