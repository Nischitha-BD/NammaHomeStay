package com.example.nammahomestay

import android.net.Uri
import android.os.Bundle
import android.util.Base64
import android.widget.*
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.google.firebase.firestore.FirebaseFirestore
import java.io.ByteArrayOutputStream

class MenuUpdateActivity : AppCompatActivity() {

    private var selectedImageUri: Uri? = null
    private var selectedSpotImageUri: Uri? = null
    private var selectedRoomImageUri: Uri? = null
    private var selectedCoverImageUri: Uri? = null
    private lateinit var ivDishPhoto: ImageView
    private lateinit var ivSpotPhoto: ImageView
    private lateinit var ivRoomPhoto: ImageView
    private lateinit var ivHomestayCover: ImageView
    private lateinit var etHomestayName: EditText
    private lateinit var etHomestayLocation: EditText
    private lateinit var etAboutHomestay: EditText
    private lateinit var etStayRules: EditText
    
    // Dish Fields
    private lateinit var spinnerMealCategory: Spinner
    private lateinit var etDishName: EditText
    private lateinit var etDishDescription: EditText
    private lateinit var etDishPrice: EditText
    private lateinit var menuAdapter: MenuItemAdapter
    private var menuItemsList = mutableListOf<MenuItem>()
    private var editingMenuItemId: String? = null

    // Room Fields
    private lateinit var spinnerRoomType: Spinner
    private lateinit var etRoomPrice: EditText
    private lateinit var etRoomCount: EditText
    private lateinit var roomAdapter: RoomAdapter
    private var roomList = mutableListOf<Room>()

    // Spot Fields
    private lateinit var spinnerSpotCategory: Spinner
    private lateinit var etSpotName: EditText
    private lateinit var etSpotDescription: EditText
    private lateinit var spotAdapter: SpotAdapter
    private var spotList = mutableListOf<Spot>()

    // Gallery Fields
    private lateinit var galleryAdapter: GalleryAdapter
    private val galleryList = mutableListOf<GalleryImage>()

    private val db = FirebaseFirestore.getInstance()
    private val homestayId = "gowda_farm"

    private val pickImageLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        if (uri != null) {
            selectedImageUri = uri
            Glide.with(this).load(uri).into(ivDishPhoto)
        }
    }

    private val pickSpotImageLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        if (uri != null) {
            selectedSpotImageUri = uri
            Glide.with(this).load(uri).into(ivSpotPhoto)
        }
    }

    private val pickRoomImageLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        if (uri != null) {
            selectedRoomImageUri = uri
            Glide.with(this).load(uri).into(ivRoomPhoto)
        }
    }

    private val pickCoverImageLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        if (uri != null) {
            selectedCoverImageUri = uri
            Glide.with(this).load(uri).into(ivHomestayCover)
        }
    }

    private val pickGalleryImageLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        if (uri != null) {
            val base64 = compressImageToBase64(uri)
            uploadGalleryPhoto(base64)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_menu_update)

        // Basic Info Views
        etHomestayName = findViewById(R.id.etHomestayName)
        etHomestayLocation = findViewById(R.id.etHomestayLocation)
        etAboutHomestay = findViewById(R.id.etAboutHomestay)
        etStayRules = findViewById(R.id.etStayRules)
        ivHomestayCover = findViewById(R.id.ivHomestayCover)
        val btnSelectCoverPhoto = findViewById<Button>(R.id.btnSelectCoverPhoto)
        val btnSaveBasic = findViewById<Button>(R.id.btnSaveAllChanges)

        // Room Views
        spinnerRoomType = findViewById(R.id.spinnerRoomType)
        etRoomPrice = findViewById(R.id.etRoomPrice)
        etRoomCount = findViewById(R.id.etRoomCount)
        ivRoomPhoto = findViewById(R.id.ivRoomPhoto)
        val btnSelectRoomPhoto = findViewById<Button>(R.id.btnSelectRoomPhoto)
        val btnAddRoom = findViewById<Button>(R.id.btnAddRoom)
        val rvRooms = findViewById<RecyclerView>(R.id.rvRoomsManage)
        rvRooms.layoutManager = LinearLayoutManager(this)
        roomAdapter = RoomAdapter(roomList, true, onDelete = { roomToDelete ->
            deleteRoom(roomToDelete)
        }, onEdit = { roomToEdit ->
            editRoom(roomToEdit)
        })
        rvRooms.adapter = roomAdapter

        // Spot Views
        spinnerSpotCategory = findViewById(R.id.spinnerSpotCategory)
        etSpotName = findViewById(R.id.etSpotName)
        etSpotDescription = findViewById(R.id.etSpotDescription)
        ivSpotPhoto = findViewById(R.id.ivSpotPhoto)
        val btnSelectSpotPhoto = findViewById<Button>(R.id.btnSelectSpotPhoto)
        val btnAddSpot = findViewById<Button>(R.id.btnAddSpot)
        val rvSpots = findViewById<RecyclerView>(R.id.rvSpotsManage)
        rvSpots.layoutManager = LinearLayoutManager(this)
        spotAdapter = SpotAdapter(spotList, true, onDeleteClick = { spotToDelete ->
            deleteSpot(spotToDelete)
        }, onEditClick = { spotToEdit ->
            editSpot(spotToEdit)
        })
        rvSpots.adapter = spotAdapter

        // Dish Views
        spinnerMealCategory = findViewById(R.id.spinnerMealCategory)
        etDishName = findViewById(R.id.etDishName)
        etDishDescription = findViewById(R.id.etDishDescription)
        etDishPrice = findViewById(R.id.etDishPrice)
        ivDishPhoto = findViewById(R.id.ivDishPhoto)
        val btnSelectPhoto = findViewById<Button>(R.id.btnSelectDishPhoto)
        val btnAddDish = findViewById<Button>(R.id.btnAddDish)

        // Menu RV Setup
        val rvMenu = findViewById<RecyclerView>(R.id.rvMenuList)
        rvMenu.layoutManager = LinearLayoutManager(this)
        menuAdapter = MenuItemAdapter(menuItemsList, true, onDeleteClick = { itemToDelete ->
            deleteMenuItem(itemToDelete)
        }, onEditClick = { itemToEdit ->
            editMenuItem(itemToEdit)
        })
        rvMenu.adapter = menuAdapter

        // Gallery RV Setup
        val rvGallery = findViewById<RecyclerView>(R.id.rvGallery)
        rvGallery.layoutManager = LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
        galleryAdapter = GalleryAdapter(galleryList, true) { imageToDelete ->
            deleteGalleryPhoto(imageToDelete)
        }
        rvGallery.adapter = galleryAdapter

        loadData()

        btnSelectPhoto.setOnClickListener { pickImageLauncher.launch("image/*") }
        btnSelectSpotPhoto.setOnClickListener { pickSpotImageLauncher.launch("image/*") }
        btnSelectRoomPhoto.setOnClickListener { pickRoomImageLauncher.launch("image/*") }
        btnSelectCoverPhoto.setOnClickListener { pickCoverImageLauncher.launch("image/*") }
        findViewById<Button>(R.id.btnAddGalleryPhoto).setOnClickListener { pickGalleryImageLauncher.launch("image/*") }
        btnAddDish.setOnClickListener { addOrUpdateMenuItem() }
        btnAddRoom.setOnClickListener { addOrUpdateRoom() }
        btnAddSpot.setOnClickListener { addOrUpdateSpot() }
        btnSaveBasic.setOnClickListener { saveBasicInfo() }
    }

    private fun loadData() {
        // Load Basic Info
        db.collection("homestays").document(homestayId).get().addOnSuccessListener { doc ->
            if (doc.exists()) {
                etHomestayName.setText(doc.getString("name"))
                etHomestayLocation.setText(doc.getString("location"))
                etAboutHomestay.setText(doc.getString("about"))
                etStayRules.setText(doc.getString("rules"))
                
                val coverUrl = doc.getString("imageUrl")
                if (!coverUrl.isNullOrEmpty()) {
                    val imageBytes = Base64.decode(coverUrl, Base64.DEFAULT)
                    Glide.with(this).load(imageBytes).into(ivHomestayCover)
                }

                val amenities = doc.get("amenities") as? List<String>
                if (amenities != null) {
                    if (amenities.contains("Wi-Fi")) findViewById<CheckBox>(R.id.cbWifi).isChecked = true
                    if (amenities.contains("Parking")) findViewById<CheckBox>(R.id.cbParking).isChecked = true
                    if (amenities.contains("Hot Water")) findViewById<CheckBox>(R.id.cbHotWater).isChecked = true
                    if (amenities.contains("Home Food")) findViewById<CheckBox>(R.id.cbFood).isChecked = true
                    if (amenities.contains("Farm View")) findViewById<CheckBox>(R.id.cbView).isChecked = true
                    if (amenities.contains("Campfire")) findViewById<CheckBox>(R.id.cbCampfire).isChecked = true
                }
            }
        }

        // Load Gallery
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

        // Load Menu Items
        db.collection("homestays").document(homestayId).collection("menu_items")
            .addSnapshotListener { snapshot, _ ->
                if (snapshot != null) {
                    menuItemsList.clear()
                    for (doc in snapshot.documents) {
                        val item = doc.toObject(MenuItem::class.java)?.copy(id = doc.id)
                        if (item != null) menuItemsList.add(item)
                    }
                    menuAdapter.updateData(menuItemsList)
                }
            }

        // Load Rooms
        db.collection("homestays").document(homestayId).collection("rooms")
            .addSnapshotListener { snapshot, _ ->
                if (snapshot != null) {
                    roomList.clear()
                    for (doc in snapshot.documents) {
                        val room = doc.toObject(Room::class.java)
                        if (room != null) roomList.add(room)
                    }
                    roomAdapter.notifyDataSetChanged()
                }
            }

        // Load Spots
        db.collection("homestays").document(homestayId).collection("spots")
            .addSnapshotListener { snapshot, _ ->
                if (snapshot != null) {
                    spotList.clear()
                    for (doc in snapshot.documents) {
                        val spot = doc.toObject(Spot::class.java)?.copy(id = doc.id)
                        if (spot != null) spotList.add(spot)
                    }
                    spotAdapter.updateData(spotList)
                }
            }
    }

    private fun uploadGalleryPhoto(base64: String) {
        val data = hashMapOf("imageUrl" to base64, "timestamp" to System.currentTimeMillis())
        db.collection("homestays").document(homestayId).collection("gallery").add(data)
            .addOnSuccessListener {
                Toast.makeText(this, "Gallery photo uploaded!", Toast.LENGTH_SHORT).show()
            }
    }

    private fun deleteGalleryPhoto(image: GalleryImage) {
        db.collection("homestays").document(homestayId).collection("gallery").document(image.id)
            .delete()
            .addOnSuccessListener {
                Toast.makeText(this, "Photo removed from gallery", Toast.LENGTH_SHORT).show()
            }
    }

    private fun editRoom(room: Room) {
        val types = resources.getStringArray(R.array.room_types)
        val index = types.indexOf(room.type)
        if (index >= 0) spinnerRoomType.setSelection(index)
        etRoomPrice.setText(room.price)
        etRoomCount.setText(room.count.toString())
        if (room.imageUrl.isNotEmpty()) {
            val imageBytes = Base64.decode(room.imageUrl, Base64.DEFAULT)
            Glide.with(this).load(imageBytes).into(ivRoomPhoto)
        } else {
            ivRoomPhoto.setImageResource(0)
        }
        findViewById<Button>(R.id.btnAddRoom).text = "Update Room"
    }

    private fun addOrUpdateRoom() {
        val type = spinnerRoomType.selectedItem.toString()
        val price = etRoomPrice.text.toString().trim()
        val countStr = etRoomCount.text.toString().trim()

        if (price.isEmpty() || countStr.isEmpty()) {
            Toast.makeText(this, "Please enter room price and count", Toast.LENGTH_SHORT).show()
            return
        }

        var base64 = ""
        if (selectedRoomImageUri != null) {
            base64 = compressImageToBase64(selectedRoomImageUri!!)
        } else {
            // Check if we already have an image from editing
            val currentRoom = roomList.find { it.type == type }
            if (currentRoom != null) base64 = currentRoom.imageUrl
        }

        val room = Room(
            id = type.replace(" ", "_").lowercase(),
            type = type,
            price = price,
            count = countStr.toInt(),
            imageUrl = base64
        )

        db.collection("homestays").document(homestayId)
            .collection("rooms").document(room.id)
            .set(room)
            .addOnSuccessListener {
                etRoomPrice.text.clear()
                etRoomCount.text.clear()
                ivRoomPhoto.setImageResource(0)
                selectedRoomImageUri = null
                findViewById<Button>(R.id.btnAddRoom).text = "Add / Update Room"
                Toast.makeText(this, "Room Information Updated!", Toast.LENGTH_SHORT).show()
            }
    }

    private fun deleteRoom(room: Room) {
        db.collection("homestays").document(homestayId)
            .collection("rooms").document(room.id)
            .delete()
            .addOnSuccessListener {
                Toast.makeText(this, "Room Deleted", Toast.LENGTH_SHORT).show()
            }
    }

    private fun editSpot(spot: Spot) {
        val categories = resources.getStringArray(R.array.spot_categories)
        val index = categories.indexOf(spot.category)
        if (index >= 0) spinnerSpotCategory.setSelection(index)
        etSpotName.setText(spot.name)
        etSpotDescription.setText(spot.description)
        if (spot.imageUrl.isNotEmpty()) {
            val imageBytes = Base64.decode(spot.imageUrl, Base64.DEFAULT)
            Glide.with(this).load(imageBytes).into(ivSpotPhoto)
        } else {
            ivSpotPhoto.setImageResource(0)
        }
        findViewById<Button>(R.id.btnAddSpot).text = "Update Secret Spot"
    }

    private fun addOrUpdateSpot() {
        val category = spinnerSpotCategory.selectedItem.toString()
        val name = etSpotName.text.toString().trim()
        val desc = etSpotDescription.text.toString().trim()

        if (name.isEmpty()) {
            Toast.makeText(this, "Please enter spot name", Toast.LENGTH_SHORT).show()
            return
        }

        findViewById<Button>(R.id.btnAddSpot).isEnabled = false
        findViewById<Button>(R.id.btnAddSpot).text = "Processing..."

        var base64 = ""
        if (selectedSpotImageUri != null) {
            base64 = compressImageToBase64(selectedSpotImageUri!!)
        } else {
            val currentSpot = spotList.find { it.name == name }
            if (currentSpot != null) base64 = currentSpot.imageUrl
        }

        val spot = Spot(
            id = name.lowercase().replace(" ", "_"), 
            name = name, 
            description = desc, 
            imageUrl = base64,
            category = category
        )
        db.collection("homestays").document(homestayId).collection("spots").document(spot.id)
            .set(spot)
            .addOnSuccessListener {
                etSpotName.text.clear()
                etSpotDescription.text.clear()
                ivSpotPhoto.setImageResource(0)
                selectedSpotImageUri = null
                findViewById<Button>(R.id.btnAddSpot).isEnabled = true
                findViewById<Button>(R.id.btnAddSpot).text = "Add Secret Spot"
                Toast.makeText(this, "Secret Spot Updated!", Toast.LENGTH_SHORT).show()
            }
            .addOnFailureListener {
                findViewById<Button>(R.id.btnAddSpot).isEnabled = true
                findViewById<Button>(R.id.btnAddSpot).text = "Add Secret Spot"
            }
    }

    private fun deleteSpot(spot: Spot) {
        db.collection("homestays").document(homestayId).collection("spots").document(spot.id)
            .delete()
            .addOnSuccessListener {
                Toast.makeText(this, "Spot Deleted", Toast.LENGTH_SHORT).show()
            }
    }

    private fun editMenuItem(item: MenuItem) {
        val categories = resources.getStringArray(R.array.meal_types)
        val index = categories.indexOf(item.category)
        if (index >= 0) spinnerMealCategory.setSelection(index)
        etDishName.setText(item.name)
        etDishDescription.setText(item.description)
        etDishPrice.setText(item.price)
        if (item.imageUrl.isNotEmpty()) {
            val imageBytes = Base64.decode(item.imageUrl, Base64.DEFAULT)
            Glide.with(this).load(imageBytes).into(ivDishPhoto)
        } else {
            ivDishPhoto.setImageResource(0)
        }
        editingMenuItemId = item.id
        findViewById<Button>(R.id.btnAddDish).text = "Update Dish"
    }

    private fun addOrUpdateMenuItem() {
        val category = spinnerMealCategory.selectedItem.toString()
        val name = etDishName.text.toString().trim()
        val desc = etDishDescription.text.toString().trim()
        val price = etDishPrice.text.toString().trim()

        if (name.isEmpty() || price.isEmpty()) {
            Toast.makeText(this, "Please enter dish name and price", Toast.LENGTH_SHORT).show()
            return
        }

        findViewById<Button>(R.id.btnAddDish).isEnabled = false
        findViewById<Button>(R.id.btnAddDish).text = "Processing..."

        var base64 = ""
        if (selectedImageUri != null) {
            base64 = compressImageToBase64(selectedImageUri!!)
        } else if (editingMenuItemId != null) {
            val current = menuItemsList.find { it.id == editingMenuItemId }
            if (current != null) base64 = current.imageUrl
        }

        val itemData = hashMapOf(
            "name" to name,
            "description" to desc,
            "price" to price,
            "imageUrl" to base64,
            "category" to category
        )

        val collection = db.collection("homestays").document(homestayId).collection("menu_items")
        val task = if (editingMenuItemId != null) {
            collection.document(editingMenuItemId!!).set(itemData)
        } else {
            collection.add(itemData)
        }

        task.addOnSuccessListener {
            resetAddItemForm()
            editingMenuItemId = null
            findViewById<Button>(R.id.btnAddDish).text = "Upload Dish to Menu"
            Toast.makeText(this, "Menu Updated!", Toast.LENGTH_SHORT).show()
        }.addOnFailureListener { e ->
            Toast.makeText(this, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            findViewById<Button>(R.id.btnAddDish).isEnabled = true
        }
    }

    private fun deleteMenuItem(item: MenuItem) {
        db.collection("homestays").document(homestayId).collection("menu_items").document(item.id)
            .delete()
            .addOnSuccessListener {
                Toast.makeText(this, "Item deleted", Toast.LENGTH_SHORT).show()
            }
    }

    private fun saveBasicInfo() {
        val name = etHomestayName.text.toString().trim()
        val location = etHomestayLocation.text.toString().trim()
        val about = etAboutHomestay.text.toString().trim()
        val rules = etStayRules.text.toString().trim()
        
        val amenities = mutableListOf<String>()
        if (findViewById<CheckBox>(R.id.cbWifi).isChecked) amenities.add("Wi-Fi")
        if (findViewById<CheckBox>(R.id.cbParking).isChecked) amenities.add("Parking")
        if (findViewById<CheckBox>(R.id.cbHotWater).isChecked) amenities.add("Hot Water")
        if (findViewById<CheckBox>(R.id.cbFood).isChecked) amenities.add("Home Food")
        if (findViewById<CheckBox>(R.id.cbView).isChecked) amenities.add("Farm View")
        if (findViewById<CheckBox>(R.id.cbCampfire).isChecked) amenities.add("Campfire")

        if (name.isEmpty()) {
            Toast.makeText(this, "Homestay name cannot be empty", Toast.LENGTH_SHORT).show()
            return
        }

        var coverBase64 = ""
        if (selectedCoverImageUri != null) {
            coverBase64 = compressImageToBase64(selectedCoverImageUri!!)
        }

        // Find minimum price from rooms to show as starting price
        var minPrice = "0"
        if (roomList.isNotEmpty()) {
            val prices = roomList.mapNotNull { it.price.toIntOrNull() }
            if (prices.isNotEmpty()) {
                minPrice = prices.minOrNull().toString()
            }
        }

        val data = hashMapOf(
            "name" to name,
            "location" to location,
            "about" to about,
            "rules" to rules,
            "amenities" to amenities,
            "price" to minPrice,
            "timestamp" to System.currentTimeMillis()
        )
        
        if (coverBase64.isNotEmpty()) {
            data["imageUrl"] = coverBase64
        }

        db.collection("homestays").document(homestayId)
            .set(data, com.google.firebase.firestore.SetOptions.merge())
            .addOnSuccessListener {
                Toast.makeText(this, "Homestay info updated!", Toast.LENGTH_SHORT).show()
            }
    }

    private fun resetAddItemForm() {
        etDishName.text.clear()
        etDishDescription.text.clear()
        etDishPrice.text.clear()
        ivDishPhoto.setImageResource(0)
        selectedImageUri = null
        val btnAdd = findViewById<Button>(R.id.btnAddDish)
        btnAdd.isEnabled = true
        btnAdd.text = "Upload Dish to Menu"
    }

    private fun compressImageToBase64(uri: Uri): String {
        return try {
            val inputStream = contentResolver.openInputStream(uri)
            val originalBitmap = android.graphics.BitmapFactory.decodeStream(inputStream)
            val scaledBitmap = android.graphics.Bitmap.createScaledBitmap(originalBitmap, 400, 400, true)
            val outputStream = ByteArrayOutputStream()
            scaledBitmap.compress(android.graphics.Bitmap.CompressFormat.JPEG, 60, outputStream)
            val imageBytes = outputStream.toByteArray()
            Base64.encodeToString(imageBytes, Base64.DEFAULT)
        } catch (e: Exception) {
            ""
        }
    }
}
