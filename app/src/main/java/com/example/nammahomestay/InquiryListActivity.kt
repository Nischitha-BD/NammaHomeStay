package com.example.nammahomestay

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query

class InquiryListActivity : AppCompatActivity() {

    private lateinit var db: FirebaseFirestore
    private lateinit var adapter: InquiryAdapter
    private val inquiryList = mutableListOf<Inquiry>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_inquiry_list)

        db = FirebaseFirestore.getInstance()

        val rvInquiries = findViewById<RecyclerView>(R.id.rvInquiries)
        rvInquiries.layoutManager = LinearLayoutManager(this)
        adapter = InquiryAdapter(inquiryList)
        rvInquiries.adapter = adapter

        fetchInquiries()
    }

    private fun fetchInquiries() {
        db.collection("inquiries")
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshots, error ->
                if (error != null) {
                    Toast.makeText(this, "Error fetching inquiries: ${error.message}", Toast.LENGTH_SHORT).show()
                    return@addSnapshotListener
                }

                if (snapshots != null) {
                    inquiryList.clear()
                    for (doc in snapshots) {
                        val inquiry = doc.toObject(Inquiry::class.java)
                        inquiryList.add(inquiry)
                    }
                    adapter.notifyDataSetChanged()
                }
            }
    }
}
