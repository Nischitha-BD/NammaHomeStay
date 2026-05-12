package com.example.nammahomestay

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query

class LocalGuideActivity : AppCompatActivity() {

    private lateinit var db: FirebaseFirestore
    private lateinit var adapter: SpotAdapter
    private val spotList = mutableListOf<Spot>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_local_guide)

        db = FirebaseFirestore.getInstance()

        val rvSpots = findViewById<RecyclerView>(R.id.rvSpots)
        rvSpots.layoutManager = LinearLayoutManager(this)
        adapter = SpotAdapter(spotList)
        rvSpots.adapter = adapter

        fetchSpots()
    }

    private fun fetchSpots() {
        db.collection("homestays").document("gowda_farm")
            .collection("spots")
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshots, error ->
                if (error != null) {
                    Toast.makeText(this, "Error: ${error.message}", Toast.LENGTH_SHORT).show()
                    return@addSnapshotListener
                }

                if (snapshots != null) {
                    spotList.clear()
                    for (doc in snapshots) {
                        val spot = doc.toObject(Spot::class.java)
                        spotList.add(spot)
                    }
                    adapter.notifyDataSetChanged()
                }
            }
    }
}
