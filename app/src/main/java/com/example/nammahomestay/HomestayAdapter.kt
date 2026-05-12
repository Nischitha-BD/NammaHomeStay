package com.example.nammahomestay

import android.util.Base64
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide

class HomestayAdapter(
    private var homestays: List<Homestay>,
    private val onItemClick: (Homestay) -> Unit,
    private val onWishlistClick: (Homestay) -> Unit
) : RecyclerView.Adapter<HomestayAdapter.HomestayViewHolder>() {

    class HomestayViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val imgHome: ImageView = itemView.findViewById(R.id.imgHome)
        val ivWishlist: ImageView = itemView.findViewById(R.id.ivWishlist)
        val tvName: TextView = itemView.findViewById(R.id.tvHomeName)
        val tvLocation: TextView = itemView.findViewById(R.id.tvLocation)
        val tvRating: TextView = itemView.findViewById(R.id.tvRating)
        val tvPrice: TextView = itemView.findViewById(R.id.tvPrice)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HomestayViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_homestay, parent, false)
        return HomestayViewHolder(view)
    }

    override fun onBindViewHolder(holder: HomestayViewHolder, position: Int) {
        val homestay = homestays[position]
        holder.tvName.text = homestay.name
        holder.tvLocation.text = homestay.location
        holder.tvRating.text = "★ ${homestay.rating}"
        holder.tvPrice.text = "₹${homestay.price}"

        if (homestay.imageUrl.isNotEmpty()) {
            try {
                if (homestay.imageUrl.startsWith("http")) {
                    Glide.with(holder.itemView.context)
                        .load(homestay.imageUrl)
                        .placeholder(R.drawable.ic_logo_namma)
                        .into(holder.imgHome)
                } else {
                    val imageBytes = Base64.decode(homestay.imageUrl, Base64.DEFAULT)
                    Glide.with(holder.itemView.context)
                        .load(imageBytes)
                        .placeholder(R.drawable.ic_logo_namma)
                        .into(holder.imgHome)
                }
            } catch (e: Exception) {
                holder.imgHome.setImageResource(R.drawable.ic_logo_namma)
            }
        } else {
            holder.imgHome.setImageResource(R.drawable.ic_logo_namma)
        }

        if (homestay.isWishlisted) {
            holder.ivWishlist.setImageResource(android.R.drawable.btn_star_big_on)
        } else {
            holder.ivWishlist.setImageResource(android.R.drawable.btn_star_big_off)
        }

        holder.itemView.setOnClickListener { onItemClick(homestay) }
        holder.ivWishlist.setOnClickListener { onWishlistClick(homestay) }
    }

    override fun getItemCount() = homestays.size

    fun updateData(newList: List<Homestay>) {
        homestays = newList
        notifyDataSetChanged()
    }
}
