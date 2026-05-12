package com.example.nammahomestay

import android.os.Bundle
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query

class BookingsActivity : AppCompatActivity() {

    private lateinit var db: FirebaseFirestore
    private lateinit var auth: FirebaseAuth
    private lateinit var adapter: BookingAdapter
    private val bookingsList = mutableListOf<Booking>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_bookings)

        db = FirebaseFirestore.getInstance()
        auth = FirebaseAuth.getInstance()

        val rv = findViewById<RecyclerView>(R.id.rvTravelerBookings)
        val tvEmpty = findViewById<TextView>(R.id.tvNoBookings)
        
        rv.layoutManager = LinearLayoutManager(this)
        adapter = BookingAdapter(bookingsList)
        rv.adapter = adapter

        fetchUserBookings(rv, tvEmpty)
    }

    private fun fetchUserBookings(rv: RecyclerView, tvEmpty: TextView) {
        val userId = auth.currentUser?.uid ?: return
        
        db.collection("users").document(userId).collection("bookings")
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, e ->
                if (e != null) {
                    Toast.makeText(this, "Error fetching bookings", Toast.LENGTH_SHORT).show()
                    return@addSnapshotListener
                }

                if (snapshot != null) {
                    bookingsList.clear()
                    for (doc in snapshot.documents) {
                        val booking = doc.toObject(Booking::class.java)?.copy(id = doc.id)
                        if (booking != null) {
                            bookingsList.add(booking)
                        }
                    }
                    
                    if (bookingsList.isEmpty()) {
                        tvEmpty.visibility = View.VISIBLE
                        rv.visibility = View.GONE
                    } else {
                        tvEmpty.visibility = View.GONE
                        rv.visibility = View.VISIBLE
                    }
                    adapter.notifyDataSetChanged()
                }
            }
    }
}
