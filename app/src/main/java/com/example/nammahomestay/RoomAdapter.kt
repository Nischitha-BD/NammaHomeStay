package com.example.nammahomestay

import android.content.Intent
import android.util.Base64
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide

class RoomAdapter(
    private val rooms: List<Room>,
    private val isHost: Boolean = false,
    private val onDelete: ((Room) -> Unit)? = null,
    private val onBook: ((Room) -> Unit)? = null,
    private val onEdit: ((Room) -> Unit)? = null
) : RecyclerView.Adapter<RoomAdapter.RoomViewHolder>() {

    class RoomViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val ivPhoto: ImageView = itemView.findViewById(R.id.ivRoomItemPhoto)
        val tvType: TextView = itemView.findViewById(R.id.tvRoomType)
        val tvPrice: TextView = itemView.findViewById(R.id.tvRoomPrice)
        val tvCount: TextView = itemView.findViewById(R.id.tvRoomCount)
        val btnDelete: ImageButton = itemView.findViewById(R.id.btnDeleteRoom)
        val btnBook: Button = itemView.findViewById(R.id.btnBookRoom)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RoomViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_room, parent, false)
        return RoomViewHolder(view)
    }

    override fun onBindViewHolder(holder: RoomViewHolder, position: Int) {
        val room = rooms[position]
        holder.tvType.text = room.type
        holder.tvPrice.text = "₹${room.price} / night"
        holder.tvCount.text = "Rooms available: ${room.count}"

        if (room.imageUrl.isNotEmpty()) {
            try {
                if (room.imageUrl.startsWith("http")) {
                    Glide.with(holder.itemView.context).load(room.imageUrl).into(holder.ivPhoto)
                } else {
                    val imageBytes = Base64.decode(room.imageUrl, Base64.DEFAULT)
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
            holder.btnDelete.setOnClickListener { onDelete?.invoke(room) }
            holder.btnBook.visibility = View.GONE
            holder.itemView.setOnClickListener { onEdit?.invoke(room) }
        } else {
            holder.btnDelete.visibility = View.GONE
            holder.btnBook.visibility = if (room.count > 0) View.VISIBLE else View.GONE
            holder.btnBook.setOnClickListener { onBook?.invoke(room) }
            
            // Image enlargement for travelers
            holder.ivPhoto.setOnClickListener {
                if (room.imageUrl.isNotEmpty()) {
                    val intent = Intent(holder.itemView.context, ImagePreviewActivity::class.java)
                    intent.putExtra("IMAGE_URL", room.imageUrl)
                    holder.itemView.context.startActivity(intent)
                }
            }
        }
    }

    override fun getItemCount() = rooms.size
}
