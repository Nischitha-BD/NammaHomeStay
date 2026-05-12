package com.example.nammahomestay

import android.util.Base64
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide

class SpotAdapter(
    private var spots: List<Spot>,
    private val isHost: Boolean = false,
    private val onDeleteClick: ((Spot) -> Unit)? = null,
    private val onEditClick: ((Spot) -> Unit)? = null
) : RecyclerView.Adapter<SpotAdapter.SpotViewHolder>() {

    class SpotViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val ivPhoto: ImageView = itemView.findViewById(R.id.ivSpotItemPhoto)
        val tvName: TextView = itemView.findViewById(R.id.tvSpotName)
        val tvDescription: TextView = itemView.findViewById(R.id.tvSpotDescription)
        val btnDelete: ImageButton = itemView.findViewById(R.id.btnDeleteSpot)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SpotViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_spot, parent, false)
        return SpotViewHolder(view)
    }

    override fun onBindViewHolder(holder: SpotViewHolder, position: Int) {
        val spot = spots[position]
        holder.tvName.text = spot.name
        holder.tvDescription.text = spot.description

        if (spot.imageUrl.isNotEmpty()) {
            try {
                if (spot.imageUrl.startsWith("http")) {
                    Glide.with(holder.itemView.context).load(spot.imageUrl).into(holder.ivPhoto)
                } else {
                    val imageBytes = Base64.decode(spot.imageUrl, Base64.DEFAULT)
                    Glide.with(holder.itemView.context).load(imageBytes).into(holder.ivPhoto)
                }
            } catch (e: Exception) {
                holder.ivPhoto.setImageResource(R.drawable.ic_logo_namma)
            }
        } else {
            holder.ivPhoto.setImageResource(R.drawable.ic_logo_namma)
        }

        if (isHost) {
            holder.btnDelete.visibility = View.VISIBLE
            holder.btnDelete.setOnClickListener { onDeleteClick?.invoke(spot) }
            holder.itemView.setOnClickListener { onEditClick?.invoke(spot) }
        } else {
            holder.btnDelete.visibility = View.GONE
            // Image enlargement for travelers
            holder.ivPhoto.setOnClickListener {
                if (spot.imageUrl.isNotEmpty()) {
                    val intent = android.content.Intent(holder.itemView.context, ImagePreviewActivity::class.java)
                    intent.putExtra("IMAGE_URL", spot.imageUrl)
                    holder.itemView.context.startActivity(intent)
                }
            }
        }
    }

    override fun getItemCount() = spots.size

    fun updateData(newList: List<Spot>) {
        spots = newList
        notifyDataSetChanged()
    }
}
