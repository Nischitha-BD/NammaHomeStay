package com.example.nammahomestay

import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.firestore.FirebaseFirestore

class RoomManageActivity : AppCompatActivity() {

    private lateinit var db: FirebaseFirestore
    private lateinit var adapter: RoomAdapter
    private val roomList = mutableListOf<Room>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_room_manage)

        db = FirebaseFirestore.getInstance()

        val spinnerRoomType = findViewById<Spinner>(R.id.spinnerRoomType)
        val etRoomPrice = findViewById<EditText>(R.id.etRoomPrice)
        val etRoomCount = findViewById<EditText>(R.id.etRoomCount)
        val btnAddRoom = findViewById<Button>(R.id.btnAddRoom)
        val rvRooms = findViewById<RecyclerView>(R.id.rvRoomsHost)

        rvRooms.layoutManager = LinearLayoutManager(this)
        adapter = RoomAdapter(roomList, true) { room ->
            deleteRoom(room)
        }
        rvRooms.adapter = adapter

        fetchRooms()

        btnAddRoom.setOnClickListener {
            val type = spinnerRoomType.selectedItem.toString()
            val price = etRoomPrice.text.toString().trim()
            val countStr = etRoomCount.text.toString().trim()

            if (price.isEmpty() || countStr.isEmpty()) {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val room = Room(id = type.replace(" ", "_").lowercase(), type = type, price = price, count = countStr.toInt())

            db.collection("homestays").document("gowda_farm")
                .collection("rooms").document(room.id)
                .set(room)
                .addOnSuccessListener {
                    Toast.makeText(this, "Room Updated!", Toast.LENGTH_SHORT).show()
                }
        }
    }

    private fun fetchRooms() {
        db.collection("homestays").document("gowda_farm")
            .collection("rooms")
            .addSnapshotListener { snapshots, _ ->
                if (snapshots != null) {
                    roomList.clear()
                    for (doc in snapshots) {
                        roomList.add(doc.toObject(Room::class.java))
                    }
                    adapter.notifyDataSetChanged()
                }
            }
    }

    private fun deleteRoom(room: Room) {
        db.collection("homestays").document("gowda_farm")
            .collection("rooms").document(room.id)
            .delete()
            .addOnSuccessListener {
                Toast.makeText(this, "Room Deleted", Toast.LENGTH_SHORT).show()
            }
    }
}
