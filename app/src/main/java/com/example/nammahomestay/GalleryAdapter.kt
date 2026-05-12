package com.example.nammahomestay

import android.util.Base64
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.ImageView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide

class GalleryAdapter(
    private var images: List<GalleryImage>,
    private val isHost: Boolean = false,
    private val onDeleteClick: ((GalleryImage) -> Unit)? = null,
    private val onImageClick: ((GalleryImage) -> Unit)? = null
) : RecyclerView.Adapter<GalleryAdapter.GalleryViewHolder>() {

    class GalleryViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val imageView: ImageView = itemView.findViewById(R.id.ivGalleryItem)
        val btnDelete: ImageButton = itemView.findViewById(R.id.btnDeleteGalleryPhoto)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): GalleryViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_gallery, parent, false)
        return GalleryViewHolder(view)
    }

    override fun onBindViewHolder(holder: GalleryViewHolder, position: Int) {
        val galleryImage = images[position]
        val imageUrl = galleryImage.imageUrl

        if (imageUrl.startsWith("http")) {
            Glide.with(holder.itemView.context).load(imageUrl).into(holder.imageView)
        } else {
            try {
                val imageBytes = Base64.decode(imageUrl, Base64.DEFAULT)
                Glide.with(holder.itemView.context).load(imageBytes).into(holder.imageView)
            } catch (e: Exception) {
                holder.imageView.setImageResource(R.drawable.ic_logo_namma)
            }
        }

        if (isHost) {
            holder.btnDelete.visibility = View.VISIBLE
            holder.btnDelete.setOnClickListener { onDeleteClick?.invoke(galleryImage) }
        } else {
            holder.btnDelete.visibility = View.GONE
            holder.itemView.setOnClickListener { onImageClick?.invoke(galleryImage) }
        }
    }

    override fun getItemCount() = images.size

    fun updateData(newList: List<GalleryImage>) {
        images = newList
        notifyDataSetChanged()
    }
}
