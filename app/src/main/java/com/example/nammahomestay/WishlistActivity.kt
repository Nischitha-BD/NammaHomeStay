package com.example.nammahomestay

import android.os.Bundle
import android.widget.ImageView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class WishlistActivity : AppCompatActivity() {

    private lateinit var db: FirebaseFirestore
    private lateinit var auth: FirebaseAuth
    private lateinit var adapter: HomestayAdapter
    private var wishlistList = mutableListOf<Homestay>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_wishlist)

        db = FirebaseFirestore.getInstance()
        auth = FirebaseAuth.getInstance()

        findViewById<ImageView>(R.id.ivBack).setOnClickListener { finish() }

        setupRecyclerView()
        fetchWishlist()
    }

    private fun setupRecyclerView() {
        val rv = findViewById<RecyclerView>(R.id.rvWishlist)
        rv.layoutManager = LinearLayoutManager(this)
        adapter = HomestayAdapter(wishlistList, { homestay ->
            // Open details
        }, { homestay ->
            removeFromWishlist(homestay)
        })
        rv.adapter = adapter
    }

    private fun fetchWishlist() {
        val userId = auth.currentUser?.uid ?: "guest_user"
        db.collection("users").document(userId).collection("wishlist")
            .addSnapshotListener { snapshot, _ ->
                val ids = snapshot?.documents?.map { it.id } ?: emptyList()
                if (ids.isEmpty()) {
                    wishlistList.clear()
                    adapter.updateData(wishlistList)
                    return@addSnapshotListener
                }
                
                // Fetch details for these IDs
                db.collection("homestays")
                    .whereIn("__name__", ids)
                    .get()
                    .addOnSuccessListener { homestaySnapshot ->
                        wishlistList.clear()
                        for (doc in homestaySnapshot.documents) {
                            val homestay = doc.toObject(Homestay::class.java)?.copy(id = doc.id)
                            if (homestay != null) {
                                homestay.isWishlisted = true
                                wishlistList.add(homestay)
                            }
                        }
                        adapter.updateData(wishlistList)
                    }
            }
    }

    private fun removeFromWishlist(homestay: Homestay) {
        val userId = auth.currentUser?.uid ?: "guest_user"
        db.collection("users").document(userId).collection("wishlist").document(homestay.id)
            .delete()
            .addOnSuccessListener {
                Toast.makeText(this, "Removed from wishlist", Toast.LENGTH_SHORT).show()
            }
    }
}
