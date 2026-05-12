package com.example.nammahomestay

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Base64
import android.view.View
import android.widget.*
import android.app.DatePickerDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup
import java.util.*
import java.text.SimpleDateFormat

class HomestayDetailsActivity : AppCompatActivity() {

    private lateinit var db: FirebaseFirestore
    private lateinit var auth: FirebaseAuth
    private lateinit var roomAdapter: RoomAdapter
    private val roomList = mutableListOf<Room>()
    
    private lateinit var menuAdapter: MenuItemAdapter
    private val menuList = mutableListOf<MenuItem>()
    
    private lateinit var reviewAdapter: ReviewAdapter
    private val reviewList = mutableListOf<Review>()
    
    private lateinit var galleryAdapter: GalleryAdapter
    private val galleryList = mutableListOf<GalleryImage>()

    private lateinit var spotAdapter: SpotAdapter
    private val spotList = mutableListOf<Spot>()
    
    private var fullMenuList = mutableListOf<MenuItem>()
    private var fullRoomList = mutableListOf<Room>()
    private var fullSpotList = mutableListOf<Spot>()

    private var homestayId = "gowda_farm"

    private var checkInDate: Calendar? = null
    private var checkOutDate: Calendar? = null
    private val dateFormat = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_homestay_details)

        db = FirebaseFirestore.getInstance()
        auth = FirebaseAuth.getInstance()

        homestayId = intent.getStringExtra("HOMESTAY_ID") ?: "gowda_farm"

        val tvHomeName = findViewById<TextView>(R.id.tvHomeNameDetail)
        val tvAbout = findViewById<TextView>(R.id.tvAboutDetail)
        val tvPrice = findViewById<TextView>(R.id.tvPriceDetail)
        val tvRules = findViewById<TextView>(R.id.tvRulesDetail)
        val tvCleanBadge = findViewById<TextView>(R.id.tvCleanBadgeDetail)
        val tvWaterBadge = findViewById<TextView>(R.id.tvWaterBadgeDetail)
        val btnInquiry = findViewById<Button>(R.id.btnInquiryDetail)
        val btnLocalGuide = findViewById<Button>(R.id.btnLocalGuideDetail)
        val imgHome = findViewById<ImageView>(R.id.imgHomeDetail)
        
        val btnCheckIn = findViewById<Button>(R.id.btnCheckInDate)
        val btnCheckOut = findViewById<Button>(R.id.btnCheckOutDate)

        btnCheckIn.setOnClickListener { showDatePicker { cal -> 
            checkInDate = cal
            btnCheckIn.text = dateFormat.format(cal.time)
        }}

        btnCheckOut.setOnClickListener { showDatePicker { cal -> 
            checkOutDate = cal
            btnCheckOut.text = dateFormat.format(cal.time)
        }}
        
        // Rooms RV
        val rvRooms = findViewById<RecyclerView>(R.id.rvRoomsDetail)
        rvRooms.layoutManager = LinearLayoutManager(this)
        roomAdapter = RoomAdapter(roomList, false, onBook = { room ->
            showBookingDialog(room)
        })
        rvRooms.adapter = roomAdapter

        // Menu RV
        val rvMenu = findViewById<RecyclerView>(R.id.rvMenuDetail)
        rvMenu.layoutManager = LinearLayoutManager(this)
        menuAdapter = MenuItemAdapter(menuList, false, onOrderClick = { item ->
            orderFood(item)
        })
        rvMenu.adapter = menuAdapter

        // Menu Filtering
        val cgMenu = findViewById<ChipGroup>(R.id.cgMenuCategories)
        cgMenu.setOnCheckedChangeListener { group, checkedId ->
            val chip = group.findViewById<Chip>(checkedId)
            val category = chip?.text?.toString() ?: "Breakfast"
            filterMenu(category)
        }

        // Room Filtering
        val cgRooms = findViewById<ChipGroup>(R.id.cgRoomTypes)
        cgRooms.setOnCheckedChangeListener { group, checkedId ->
            val chip = group.findViewById<Chip>(checkedId)
            val type = chip?.text?.toString() ?: "AC Room"
            filterRooms(type)
        }

        // Spot Filtering
        val cgSpots = findViewById<ChipGroup>(R.id.cgSpotCategories)
        cgSpots.setOnCheckedChangeListener { group, checkedId ->
            val chip = group.findViewById<Chip>(checkedId)
            val category = chip?.text?.toString() ?: "Waterfalls"
            filterSpots(category)
        }
        
        // Reviews RV
        val rvReviews = findViewById<RecyclerView>(R.id.rvReviewsDetail)
        rvReviews.layoutManager = LinearLayoutManager(this)
        reviewAdapter = ReviewAdapter(reviewList, false)
        rvReviews.adapter = reviewAdapter

        // Gallery RV
        val rvGallery = findViewById<RecyclerView>(R.id.rvHomestayGallery)
        rvGallery.layoutManager = LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
        galleryAdapter = GalleryAdapter(galleryList, false, onImageClick = { galleryImage ->
            val intent = Intent(this, ImagePreviewActivity::class.java)
            intent.putExtra("IMAGE_URL", galleryImage.imageUrl)
            startActivity(intent)
        })
        rvGallery.adapter = galleryAdapter

        // Spots RV (Local Secrets)
        val rvSpots = findViewById<RecyclerView>(R.id.rvSpotsDetail)
        rvSpots.layoutManager = LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
        spotAdapter = SpotAdapter(spotList)
        rvSpots.adapter = spotAdapter

        btnLocalGuide.setOnClickListener {
            startActivity(Intent(this, LocalGuideActivity::class.java))
        }

        btnInquiry.setOnClickListener {
            val intent = Intent(this, ContactActivity::class.java)
            intent.putExtra("HOMESTAY_ID", homestayId)
            intent.putExtra("HOMESTAY_NAME", findViewById<TextView>(R.id.tvHomeNameDetail).text.toString())
            startActivity(intent)
        }

        findViewById<ImageButton>(R.id.btnGetDirections).setOnClickListener {
            val location = findViewById<TextView>(R.id.tvLocationDetail).text.toString()
            val gmmIntentUri = Uri.parse("geo:0,0?q=$location")
            val mapIntent = Intent(Intent.ACTION_VIEW, gmmIntentUri)
            mapIntent.setPackage("com.google.android.apps.maps")
            startActivity(mapIntent)
        }
        
        findViewById<Button>(R.id.btnSubmitReview).setOnClickListener {
            submitReview()
        }

        fetchHomestayDetails(tvHomeName, tvAbout, tvPrice, tvRules, tvCleanBadge, tvWaterBadge, imgHome)
        fetchRooms()
        fetchMenu()
        fetchReviews()
        fetchGallery()
        fetchSpots()
    }

    private fun showDatePicker(onDateSelected: (Calendar) -> Unit) {
        val calendar = Calendar.getInstance()
        DatePickerDialog(this, { _, year, month, dayOfMonth ->
            val selected = Calendar.getInstance()
            selected.set(year, month, dayOfMonth)
            onDateSelected(selected)
        }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH)).show()
    }

    private fun showBookingDialog(room: Room) {
        if (auth.currentUser == null) {
            Toast.makeText(this, "Please login to book", Toast.LENGTH_SHORT).show()
            return
        }

        if (checkInDate == null || checkOutDate == null) {
            Toast.makeText(this, "Please select Check-In and Check-Out dates", Toast.LENGTH_SHORT).show()
            return
        }

        if (checkOutDate!!.before(checkInDate)) {
            Toast.makeText(this, "Check-Out must be after Check-In", Toast.LENGTH_SHORT).show()
            return
        }

        val nights = ((checkOutDate!!.timeInMillis - checkInDate!!.timeInMillis) / (1000 * 60 * 60 * 24)).toInt()
        val totalNights = if (nights <= 0) 1 else nights

        val intent = Intent(this, PaymentActivity::class.java)
        intent.putExtra("ROOM_TYPE", room.type)
        intent.putExtra("ROOM_PRICE", room.price)
        intent.putExtra("CHECK_IN", dateFormat.format(checkInDate!!.time))
        intent.putExtra("CHECK_OUT", dateFormat.format(checkOutDate!!.time))
        intent.putExtra("NIGHTS", totalNights)
        startActivity(intent)
    }

    private fun filterMenu(category: String) {
        val filtered = fullMenuList.filter { it.category == category }
        menuAdapter.updateData(filtered)
    }

    private fun filterRooms(type: String) {
        val filtered = fullRoomList.filter { it.type == type }
        roomAdapter.notifyDataSetChanged() // Wait, roomAdapter doesn't have updateData
        // Let's update the list used by adapter
        roomList.clear()
        roomList.addAll(filtered)
        roomAdapter.notifyDataSetChanged()
    }

    private fun filterSpots(category: String) {
        val filtered = fullSpotList.filter { it.category == category }
        spotList.clear()
        spotList.addAll(filtered)
        spotAdapter.notifyDataSetChanged()
    }

    private fun orderFood(item: MenuItem) {
        val userId = auth.currentUser?.uid ?: run {
            Toast.makeText(this, "Login to order food", Toast.LENGTH_SHORT).show()
            return
        }
        
        val orderData = hashMapOf(
            "travelerId" to userId,
            "dishName" to item.name,
            "price" to item.price,
            "status" to "Pending",
            "timestamp" to System.currentTimeMillis()
        )
        
        db.collection("homestays").document(homestayId).collection("food_orders")
            .add(orderData)
            .addOnSuccessListener {
                Toast.makeText(this, "Order placed: ${item.name}", Toast.LENGTH_SHORT).show()
                NotificationHelper.showBookingNotification(this, "Food Order", "Your order for ${item.name} is placed!")
            }
    }

    private fun fetchHomestayDetails(
        tvHomeName: TextView,
        tvAbout: TextView,
        tvPrice: TextView,
        tvRules: TextView,
        tvCleanBadge: TextView,
        tvWaterBadge: TextView,
        imgHome: ImageView
    ) {
        db.collection("homestays").document(homestayId)
            .addSnapshotListener { document, error ->
                if (error != null) {
                    Toast.makeText(this, "Firebase Error: ${error.message}", Toast.LENGTH_LONG).show()
                    return@addSnapshotListener
                }

                if (document != null && document.exists()) {
                    val name = document.getString("name") ?: "No Name"
                    val about = document.getString("about") ?: "No description provided."
                    val price = document.getString("price") ?: "No Price"
                    val rules = document.getString("rules") ?: "No rules specified."
                    val imageUrl = document.getString("imageUrl")
                    val isClean = document.getBoolean("isClean") ?: false
                    val hasWater = document.getBoolean("hasWater") ?: false

                    tvHomeName.text = name
                    tvAbout.text = about
                    tvPrice.text = "From ₹$price"
                    tvRules.text = rules

                    val amenities = document.get("amenities") as? List<String>
                    if (amenities != null) {
                        findViewById<TextView>(R.id.tvAmenitiesDetail).text = amenities.joinToString(" • ")
                    }

                    tvCleanBadge.visibility = if (isClean) View.VISIBLE else View.GONE
                    tvWaterBadge.visibility = if (hasWater) View.VISIBLE else View.GONE

                    if (!imageUrl.isNullOrEmpty()) {
                        try {
                            if (imageUrl.startsWith("http")) {
                                Glide.with(this).load(imageUrl).into(imgHome)
                            } else {
                                val imageBytes = Base64.decode(imageUrl, Base64.DEFAULT)
                                Glide.with(this).load(imageBytes).into(imgHome)
                            }
                        } catch (e: Exception) {
                            e.printStackTrace()
                        }
                    }
                }
            }
    }

    private fun fetchRooms() {
        db.collection("homestays").document(homestayId)
            .collection("rooms")
            .addSnapshotListener { snapshots, _ ->
                if (snapshots != null) {
                    fullRoomList.clear()
                    for (doc in snapshots) {
                        fullRoomList.add(doc.toObject(Room::class.java))
                    }
                    filterRooms("AC Room")
                }
            }
    }

    private fun fetchMenu() {
        db.collection("homestays").document(homestayId)
            .collection("menu_items")
            .addSnapshotListener { snapshots, _ ->
                if (snapshots != null) {
                    fullMenuList.clear()
                    for (doc in snapshots) {
                        fullMenuList.add(doc.toObject(MenuItem::class.java))
                    }
                    filterMenu("Breakfast")
                }
            }
    }
    
    private fun fetchGallery() {
        db.collection("homestays").document(homestayId).collection("gallery")
            .orderBy("timestamp")
            .addSnapshotListener { snapshot, _ ->
                if (snapshot != null) {
                    galleryList.clear()
                    for (doc in snapshot.documents) {
                        val url = doc.getString("imageUrl") ?: ""
                        galleryList.add(GalleryImage(id = doc.id, imageUrl = url))
                    }
                    galleryAdapter.updateData(galleryList)
                }
            }
    }

    private fun fetchSpots() {
        db.collection("homestays").document(homestayId).collection("spots")
            .addSnapshotListener { snapshot, _ ->
                if (snapshot != null) {
                    fullSpotList.clear()
                    for (doc in snapshot.documents) {
                        val spot = doc.toObject(Spot::class.java)
                        if (spot != null) fullSpotList.add(spot)
                    }
                    filterSpots("Waterfalls")
                }
            }
    }
    private fun fetchReviews() {
        db.collection("homestays").document(homestayId)
            .collection("reviews")
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshots, _ ->
                if (snapshots != null) {
                    reviewList.clear()
                    var totalRating = 0f
                    for (doc in snapshots) {
                        val review = doc.toObject(Review::class.java).copy(id = doc.id)
                        reviewList.add(review)
                        totalRating += review.rating
                    }
                    reviewAdapter.updateData(reviewList)
                    
                    if (reviewList.isNotEmpty()) {
                        val avg = totalRating / reviewList.size
                        updateAverageUI(avg, reviewList.size)
                    }
                }
            }
    }

    private fun updateAverageUI(avg: Float, count: Int) {
        val tvRatingSummary = findViewById<TextView>(R.id.tvRatingSummary)
        tvRatingSummary.text = String.format("★ %.1f (%d reviews)", avg, count)
        
        // Also update the main document for the list view to see
        db.collection("homestays").document(homestayId).update("rating", avg.toDouble())
    }
    
    private fun submitReview() {
        val userId = auth.currentUser?.uid ?: return
        val ratingBar = findViewById<RatingBar>(R.id.rbSubmitRating)
        val etComment = findViewById<EditText>(R.id.etReviewComment)
        
        val rating = ratingBar.rating
        val comment = etComment.text.toString().trim()
        
        if (rating == 0f) {
            Toast.makeText(this, "Please select a rating", Toast.LENGTH_SHORT).show()
            return
        }
        
        // Fetch traveler name from users collection
        db.collection("users").document(userId).get().addOnSuccessListener { userDoc ->
            val travelerName = userDoc.getString("name") ?: "Anonymous"
            
            val reviewData = hashMapOf(
                "travelerId" to userId,
                "travelerName" to travelerName,
                "rating" to rating,
                "comment" to comment,
                "timestamp" to System.currentTimeMillis(),
                "hostReply" to ""
            )
            
            db.collection("homestays").document(homestayId).collection("reviews")
                .add(reviewData)
                .addOnSuccessListener {
                    etComment.text.clear()
                    ratingBar.rating = 0f
                    Toast.makeText(this, "Review posted!", Toast.LENGTH_SHORT).show()
                }
        }
    }
}
