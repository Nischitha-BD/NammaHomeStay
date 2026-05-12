package com.example.nammahomestay

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.firestore.FirebaseFirestore

class SpotUpdateActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_spot_update)

        val etSpotName = findViewById<EditText>(R.id.etSpotName)
        val etSpotDescription = findViewById<EditText>(R.id.etSpotDescription)
        val btnSaveSpot = findViewById<Button>(R.id.btnSaveSpot)

        val db = FirebaseFirestore.getInstance()

        btnSaveSpot.setOnClickListener {
            val name = etSpotName.text.toString().trim()
            val description = etSpotDescription.text.toString().trim()

            if (name.isEmpty() || description.isEmpty()) {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val spotData = hashMapOf(
                "name" to name,
                "description" to description,
                "timestamp" to System.currentTimeMillis()
            )

            db.collection("homestays").document("gowda_farm")
                .collection("spots")
                .add(spotData)
                .addOnSuccessListener {
                    Toast.makeText(this, "Secret Spot added!", Toast.LENGTH_SHORT).show()
                    finish()
                }
                .addOnFailureListener { e ->
                    Toast.makeText(this, "Error: ${e.message}", Toast.LENGTH_LONG).show()
                }
        }
    }
}
