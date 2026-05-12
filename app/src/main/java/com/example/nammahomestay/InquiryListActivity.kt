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
    private var homestayId: String = "gowda_farm"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_inquiry_list)

        db = FirebaseFirestore.getInstance()
        homestayId = intent.getStringExtra("HOMESTAY_ID") ?: "gowda_farm"

        val rvInquiries = findViewById<RecyclerView>(R.id.rvInquiries)
        rvInquiries.layoutManager = LinearLayoutManager(this)
        adapter = InquiryAdapter(inquiryList, 
            onAccept = { inquiry -> acceptInquiry(inquiry) },
            onDecline = { inquiry -> declineInquiry(inquiry) }
        )
        rvInquiries.adapter = adapter

        fetchInquiries()
    }

    private fun acceptInquiry(inquiry: Inquiry) {
        db.collection("inquiries").document(inquiry.id)
            .update("status", "Accepted")
            .addOnSuccessListener {
                createBooking(inquiry)
            }
            .addOnFailureListener {
                Toast.makeText(this, "Failed to accept: ${it.message}", Toast.LENGTH_SHORT).show()
            }
    }

    private fun declineInquiry(inquiry: Inquiry) {
        db.collection("inquiries").document(inquiry.id)
            .update("status", "Declined")
            .addOnSuccessListener {
                Toast.makeText(this, "Inquiry Declined", Toast.LENGTH_SHORT).show()
            }
    }

    private fun createBooking(inquiry: Inquiry) {
        val bookingData = hashMapOf(
            "travelerId" to inquiry.travelerId,
            "travelerName" to inquiry.name,
            "homestayId" to inquiry.homestayId,
            "homestayName" to inquiry.homestayName,
            "roomType" to inquiry.roomType,
            "price" to "To be settled",
            "checkInDate" to inquiry.checkInDate,
            "checkOutDate" to inquiry.checkOutDate,
            "status" to "Confirmed",
            "timestamp" to System.currentTimeMillis()
        )

        // Add to Homestay's bookings for host to see
        db.collection("homestays").document(inquiry.homestayId).collection("bookings")
            .add(bookingData)
            .addOnSuccessListener {
                // Also add to User's private bookings for traveler to see
                db.collection("users").document(inquiry.travelerId).collection("bookings")
                    .add(bookingData)
                    .addOnSuccessListener {
                        Toast.makeText(this, "Inquiry Accepted & Booking Created", Toast.LENGTH_SHORT).show()
                    }
            }
            .addOnFailureListener {
                Toast.makeText(this, "Error creating booking: ${it.message}", Toast.LENGTH_SHORT).show()
            }
    }

    private fun fetchInquiries() {
        db.collection("inquiries")
            .whereEqualTo("homestayId", homestayId)
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshots, error ->
                if (error != null) {
                    Toast.makeText(this, "Error fetching inquiries: ${error.message}", Toast.LENGTH_SHORT).show()
                    return@addSnapshotListener
                }

                if (snapshots != null) {
                    inquiryList.clear()
                    for (doc in snapshots) {
                        val inquiry = doc.toObject(Inquiry::class.java).copy(id = doc.id)
                        inquiryList.add(inquiry)
                    }
                    adapter.notifyDataSetChanged()
                }
            }
    }
}
