package com.example.nammahomestay

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.firebase.auth.FirebaseAuth

class HostDashboardActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_host_dashboard)

        findViewById<CardView>(R.id.cvUpdateHomestay).setOnClickListener {
            startActivity(Intent(this, MenuUpdateActivity::class.java))
        }

        findViewById<CardView>(R.id.cvHostBookings).setOnClickListener {
            startActivity(Intent(this, HostBookingsActivity::class.java))
        }

        findViewById<CardView>(R.id.cvViewInquiries).setOnClickListener {
            startActivity(Intent(this, InquiryListActivity::class.java))
        }

        findViewById<CardView>(R.id.cvGuestReviews).setOnClickListener {
            startActivity(Intent(this, ManageReviewsActivity::class.java))
        }

        findViewById<BottomNavigationView>(R.id.hostBottomNav).setOnItemSelectedListener { item ->
            if (item.itemId == R.id.nav_logout) {
                FirebaseAuth.getInstance().signOut()
                Toast.makeText(this, "Logged Out", Toast.LENGTH_SHORT).show()
                startActivity(Intent(this, RoleSelectionActivity::class.java))
                finishAffinity()
                true
            } else {
                false
            }
        }
    }
}
