package com.example.autocare

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.LinearLayoutManager
import android.widget.Button


class DocumentsActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_documents)

        val recycler = findViewById<RecyclerView>(R.id.recyclerDocuments)
        recycler.layoutManager = LinearLayoutManager(this)

        val btnUpload = findViewById<Button>(R.id.btnUpload)
        btnUpload.setOnClickListener {
            Toast.makeText(this, "Upload Screen Open Here", Toast.LENGTH_SHORT).show()
        }


        val documents = arrayListOf(
            Document("Vehicle Registration", "2010 Toyota Axio\n2.3 MB\nUploaded: 12/01/2024\nExpires: 30/12/2025", "Valid"),
            Document("Vehicle Registration", "2010 Toyota Axio\n2.3 MB\nUploaded: 12/01/2024\nExpires: 30/12/2025", "Valid"),
            Document("Vehicle Registration", "2010 Toyota Axio\n2.3 MB\nUploaded: 12/01/2024\nExpires: 30/12/2025", "Expiring")
        )

        recycler.adapter = DocumentsAdapter(documents)
    }
}
