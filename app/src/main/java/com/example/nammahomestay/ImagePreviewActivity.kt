package com.example.nammahomestay

import android.os.Bundle
import android.util.Base64
import android.widget.ImageButton
import android.widget.ImageView
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide

class ImagePreviewActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_image_preview)

        val imageUrl = intent.getStringExtra("IMAGE_URL") ?: ""
        val imageView = findViewById<ImageView>(R.id.ivFullPreview)
        val btnClose = findViewById<ImageButton>(R.id.btnClosePreview)

        if (imageUrl.isNotEmpty()) {
            if (imageUrl.startsWith("http")) {
                Glide.with(this).load(imageUrl).into(imageView)
            } else {
                try {
                    val imageBytes = Base64.decode(imageUrl, Base64.DEFAULT)
                    Glide.with(this).load(imageBytes).into(imageView)
                } catch (e: Exception) {
                    imageView.setImageResource(R.drawable.ic_logo_namma)
                }
            }
        }

        btnClose.setOnClickListener {
            finish()
        }
    }
}
