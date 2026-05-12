package com.example.nammahomestay

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ImageButton
import android.widget.PopupMenu
import android.widget.Toast
import android.os.Build
import android.Manifest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query

class MainActivity : AppCompatActivity() {

    private lateinit var db: FirebaseFirestore
    private lateinit var auth: FirebaseAuth
    private lateinit var adapter: HomestayAdapter
    private var homestayList = mutableListOf<Homestay>()
    private var wishlistIds = mutableSetOf<String>()

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        if (!isGranted) {
            Toast.makeText(this, "Notifications enabled for booking updates", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        db = FirebaseFirestore.getInstance()
        auth = FirebaseAuth.getInstance()

        askNotificationPermission()
        setupRecyclerView()
        setupNavigation()
        fetchWishlist()

        findViewById<ImageButton>(R.id.ivSort).setOnClickListener { view ->
            showSortMenu(view)
        }
    }

    private fun askNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    private fun setupRecyclerView() {
        val rv = findViewById<RecyclerView>(R.id.rvHomestays)
        rv.layoutManager = LinearLayoutManager(this)
        adapter = HomestayAdapter(homestayList, { homestay ->
            val intent = Intent(this, HomestayDetailsActivity::class.java)
            intent.putExtra("HOMESTAY_ID", homestay.id)
            startActivity(intent)
        }, { homestay ->
            toggleWishlist(homestay)
        })
        rv.adapter = adapter
    }

    private fun setupNavigation() {
        val bottomNav = findViewById<BottomNavigationView>(R.id.bottomNavigation)
        bottomNav.selectedItemId = R.id.nav_home
        bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> true
                R.id.nav_wishlist -> {
                    startActivity(Intent(this, WishlistActivity::class.java))
                    false // Don't highlight this as the current item because we're starting a new activity
                }
                R.id.nav_bookings -> {
                    startActivity(Intent(this, BookingsActivity::class.java))
                    false
                }
                R.id.nav_profile -> {
                    startActivity(Intent(this, ProfileActivity::class.java))
                    false
                }
                else -> false
            }
        }
    }

    private fun fetchWishlist() {
        val userId = auth.currentUser?.uid ?: "guest_user"
        db.collection("users").document(userId).collection("wishlist")
            .addSnapshotListener { snapshot, _ ->
                wishlistIds.clear()
                snapshot?.documents?.forEach { wishlistIds.add(it.id) }
                fetchHomestays()
            }
    }

    private fun fetchHomestays(sortBy: String = "timestamp", direction: Query.Direction = Query.Direction.DESCENDING) {
        db.collection("homestays")
            .get()
            .addOnSuccessListener { snapshot ->
                homestayList.clear()
                for (doc in snapshot.documents) {
                    try {
                        val homestay = doc.toObject(Homestay::class.java)?.copy(id = doc.id)
                        if (homestay != null) {
                            homestay.isWishlisted = wishlistIds.contains(homestay.id)
                            homestayList.add(homestay)
                        }
                    } catch (e: Exception) {
                        android.util.Log.e("FirestoreError", "Error mapping homestay: ${e.message}")
                    }
                }
                
                // Sort manually if timestamp exists
                if (sortBy == "timestamp") {
                    homestayList.sortByDescending { it.timestamp }
                }

                adapter.updateData(homestayList)
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Fetch failed: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }

    private fun showSortMenu(view: View) {
        val popup = PopupMenu(this, view)
        popup.menu.add("Price: Low to High")
        popup.menu.add("Price: High to Low")
        popup.menu.add("Popularity")
        popup.menu.add("New to App")

        popup.setOnMenuItemClickListener { item ->
            when (item.title) {
                "Price: Low to High" -> fetchHomestays("price", Query.Direction.ASCENDING)
                "Price: High to Low" -> fetchHomestays("price", Query.Direction.DESCENDING)
                "Popularity" -> fetchHomestays("popularity", Query.Direction.DESCENDING)
                "New to App" -> fetchHomestays("timestamp", Query.Direction.DESCENDING)
            }
            true
        }
        popup.show()
    }

    private fun toggleWishlist(homestay: Homestay) {
        val userId = auth.currentUser?.uid ?: "guest_user"
        val wishlistRef = db.collection("users").document(userId).collection("wishlist").document(homestay.id)

        if (homestay.isWishlisted) {
            wishlistRef.delete().addOnSuccessListener {
                Toast.makeText(this, "Removed from wishlist", Toast.LENGTH_SHORT).show()
            }
        } else {
            val data = hashMapOf("addedAt" to System.currentTimeMillis())
            wishlistRef.set(data).addOnSuccessListener {
                Toast.makeText(this, "Added to wishlist", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
