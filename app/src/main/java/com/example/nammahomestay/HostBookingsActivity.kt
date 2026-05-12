package com.example.nammahomestay

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query

class HostBookingsActivity : AppCompatActivity() {

    private lateinit var db: FirebaseFirestore
    private lateinit var adapter: BookingAdapter
    private val bookingsList = mutableListOf<Booking>()
    private val homestayId = "gowda_farm" // Consistent with MenuUpdateActivity

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_host_bookings)

        db = FirebaseFirestore.getInstance()

        val rv = findViewById<RecyclerView>(R.id.rvHostBookings)
        rv.layoutManager = LinearLayoutManager(this)
        adapter = BookingAdapter(bookingsList)
        rv.adapter = adapter

        fetchBookings()
    }

    private fun fetchBookings() {
        db.collection("homestays").document(homestayId).collection("bookings")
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
                    adapter.notifyDataSetChanged()
                }
            }
    }
}
