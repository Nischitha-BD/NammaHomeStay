package com.example.nammahomestay

import android.app.DatePickerDialog
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Spinner
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import java.util.Calendar

class ContactActivity : AppCompatActivity() {

    private lateinit var db: FirebaseFirestore
    private lateinit var auth: FirebaseAuth
    private var homestayId: String = ""
    private var homestayName: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_contact)

        db = FirebaseFirestore.getInstance()
        auth = FirebaseAuth.getInstance()
        homestayId = intent.getStringExtra("HOMESTAY_ID") ?: ""
        homestayName = intent.getStringExtra("HOMESTAY_NAME") ?: ""

        val etName = findViewById<EditText>(R.id.etName)
        val etPhone = findViewById<EditText>(R.id.etPhone)
        val etNumGuests = findViewById<EditText>(R.id.etNumGuests)
        val spinnerRoom = findViewById<Spinner>(R.id.spinnerRoomSelection)
        val etCheckIn = findViewById<EditText>(R.id.etCheckIn)
        val etCheckOut = findViewById<EditText>(R.id.etCheckOut)
        val etMessage = findViewById<EditText>(R.id.etMessage)
        val btnSendMessage = findViewById<Button>(R.id.btnSendMessage)

        etCheckIn.setOnClickListener { showDatePicker(etCheckIn) }
        etCheckOut.setOnClickListener { showDatePicker(etCheckOut) }

        btnSendMessage.setOnClickListener {
            val userId = auth.currentUser?.uid
            if (userId == null) {
                Toast.makeText(this, "Please login to send inquiry", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val name = etName.text.toString().trim()
            val phone = etPhone.text.toString().trim()
            val guests = etNumGuests.text.toString().trim()
            val room = spinnerRoom.selectedItem.toString()
            val checkIn = etCheckIn.text.toString().trim()
            val checkOut = etCheckOut.text.toString().trim()
            val message = etMessage.text.toString().trim()

            if (name.isEmpty() || phone.isEmpty() || guests.isEmpty() || checkIn.isEmpty() || checkOut.isEmpty()) {
                Toast.makeText(this, "Please fill all required fields", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val inquiryRef = db.collection("inquiries").document()
            val inquiry = Inquiry(
                id = inquiryRef.id,
                travelerId = userId,
                homestayId = homestayId,
                homestayName = homestayName,
                name = name,
                phone = phone,
                message = message,
                numGuests = guests,
                roomType = room,
                checkInDate = checkIn,
                checkOutDate = checkOut,
                status = "Pending"
            )

            inquiryRef.set(inquiry)
                .addOnSuccessListener {
                    Toast.makeText(this, "Booking Request Sent! Host will contact you.", Toast.LENGTH_LONG).show()
                    finish()
                }
                .addOnFailureListener { e ->
                    Toast.makeText(this, "Error sending request: ${e.message}", Toast.LENGTH_LONG).show()
                }
        }
    }

    private fun showDatePicker(editText: EditText) {
        val calendar = Calendar.getInstance()
        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH)
        val day = calendar.get(Calendar.DAY_OF_MONTH)

        DatePickerDialog(this, { _, selectedYear, selectedMonth, selectedDay ->
            val date = "$selectedDay/${selectedMonth + 1}/$selectedYear"
            editText.setText(date)
        }, year, month, day).show()
    }
}
