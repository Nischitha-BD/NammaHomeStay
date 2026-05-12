package com.example.nammahomestay

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity

class RoleSelectionActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_role_selection)

        val btnTraveler = findViewById<Button>(R.id.btnTraveler)
        val btnHost = findViewById<Button>(R.id.btnHost)

        btnTraveler.setOnClickListener {
            // Traveler goes to MainActivity (we will keep this as the Traveler view)
            startActivity(Intent(this, MainActivity::class.java))
        }

        btnHost.setOnClickListener {
            // Host goes to Login Screen first
            startActivity(Intent(this, HostLoginActivity::class.java))
        }
    }
}
