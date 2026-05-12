package com.example.nammahomestay

import android.os.Bundle
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query

class ManageReviewsActivity : AppCompatActivity() {

    private lateinit var db: FirebaseFirestore
    private lateinit var adapter: ReviewAdapter
    private val reviewList = mutableListOf<Review>()
    private val homestayId = "gowda_farm"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_manage_reviews)

        db = FirebaseFirestore.getInstance()

        val rv = findViewById<RecyclerView>(R.id.rvManageReviews)
        rv.layoutManager = LinearLayoutManager(this)
        adapter = ReviewAdapter(reviewList, true) { review ->
            showReplyDialog(review)
        }
        rv.adapter = adapter

        fetchReviews()
    }

    private fun fetchReviews() {
        db.collection("homestays").document(homestayId)
            .collection("reviews")
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, _ ->
                if (snapshot != null) {
                    reviewList.clear()
                    for (doc in snapshot.documents) {
                        val review = doc.toObject(Review::class.java)?.copy(id = doc.id)
                        if (review != null) reviewList.add(review)
                    }
                    adapter.updateData(reviewList)
                }
            }
    }

    private fun showReplyDialog(review: Review) {
        val editText = EditText(this)
        editText.hint = "Type your reply..."
        
        AlertDialog.Builder(this)
            .setTitle("Reply to ${review.travelerName}")
            .setView(editText)
            .setPositiveButton("Reply") { _, _ ->
                val reply = editText.text.toString().trim()
                if (reply.isNotEmpty()) {
                    submitReply(review.id, reply)
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun submitReply(reviewId: String, reply: String) {
        val replyData = hashMapOf(
            "hostReply" to reply,
            "replyTimestamp" to System.currentTimeMillis()
        )

        db.collection("homestays").document(homestayId)
            .collection("reviews").document(reviewId)
            .update(replyData as Map<String, Any>)
            .addOnSuccessListener {
                Toast.makeText(this, "Reply posted!", Toast.LENGTH_SHORT).show()
            }
    }
}
