package com.example.nammahomestay

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class PaymentActivity : AppCompatActivity() {

    private lateinit var db: FirebaseFirestore
    private lateinit var auth: FirebaseAuth
    private var roomType: String = ""
    private var price: String = ""
    private var checkIn: String = ""
    private var checkOut: String = ""
    private var nights: Int = 1
    private val homestayId = "gowda_farm"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_payment)

        db = FirebaseFirestore.getInstance()
        auth = FirebaseAuth.getInstance()

        roomType = intent.getStringExtra("ROOM_TYPE") ?: ""
        price = intent.getStringExtra("ROOM_PRICE") ?: ""
        checkIn = intent.getStringExtra("CHECK_IN") ?: ""
        checkOut = intent.getStringExtra("CHECK_OUT") ?: ""
        nights = intent.getIntExtra("NIGHTS", 1)

        val totalAmount = price.toInt() * nights

        findViewById<TextView>(R.id.tvPaymentRoomType).text = "$roomType ($nights Nights)"
        findViewById<TextView>(R.id.tvPaymentPrice).text = "₹$price x $nights"
        findViewById<TextView>(R.id.tvPaymentTotal).text = "₹$totalAmount"

        findViewById<Button>(R.id.btnPayNow).setOnClickListener {
            processFinalBooking(totalAmount)
        }
    }

    private fun processFinalBooking(totalAmount: Int) {
        val userId = auth.currentUser?.uid ?: return
        
        findViewById<Button>(R.id.btnPayNow).isEnabled = false
        findViewById<Button>(R.id.btnPayNow).text = "Processing..."

        db.collection("users").document(userId).get().addOnSuccessListener { userDoc ->
            val travelerName = userDoc.getString("name") ?: "Guest"
            
            val bookingData = hashMapOf(
                "travelerId" to userId,
                "travelerName" to travelerName,
                "roomType" to roomType,
                "price" to totalAmount.toString(),
                "checkInDate" to checkIn, 
                "checkOutDate" to checkOut,
                "status" to "Confirmed",
                "timestamp" to System.currentTimeMillis()
            )

            // Add to Homestay's bookings for host to see
            db.collection("homestays").document(homestayId).collection("bookings")
                .add(bookingData)
                .addOnSuccessListener {
                    // Also add to User's private bookings for traveler to see
                    db.collection("users").document(userId).collection("bookings")
                        .add(bookingData)
                        .addOnSuccessListener {
                            NotificationHelper.showBookingNotification(
                                this,
                                "Booking Confirmed!",
                                "Your stay in $roomType has been booked successfully."
                            )
                            Toast.makeText(this, "Payment Successful! Booking Confirmed.", Toast.LENGTH_LONG).show()
                            val intent = Intent(this, MainActivity::class.java)
                            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                            startActivity(intent)
                        }
                }
        }
    }
}
