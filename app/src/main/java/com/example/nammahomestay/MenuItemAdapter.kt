package com.example.nammahomestay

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

class MenuItemAdapter(
    private var menuItems: List<MenuItem>,
    private val isHost: Boolean = false,
    private val onDeleteClick: ((MenuItem) -> Unit)? = null,
    private val onOrderClick: ((MenuItem) -> Unit)? = null,
    private val onEditClick: ((MenuItem) -> Unit)? = null
) : RecyclerView.Adapter<MenuItemAdapter.MenuViewHolder>() {

    class MenuViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val ivPhoto: ImageView = itemView.findViewById(R.id.ivMenuItemPhoto)
        val tvName: TextView = itemView.findViewById(R.id.tvMenuItemName)
        val tvCategory: TextView = itemView.findViewById(R.id.tvMenuItemCategory)
        val tvDescription: TextView = itemView.findViewById(R.id.tvMenuItemDescription)
        val tvPrice: TextView = itemView.findViewById(R.id.tvMenuItemPrice)
        val btnDelete: ImageButton = itemView.findViewById(R.id.btnDeleteMenuItem)
        val btnOrder: Button = itemView.findViewById(R.id.btnOrderFood)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MenuViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_menu, parent, false)
        return MenuViewHolder(view)
    }

    override fun onBindViewHolder(holder: MenuViewHolder, position: Int) {
        val item = menuItems[position]
        holder.tvName.text = item.name
        holder.tvCategory.text = item.category
        holder.tvDescription.text = item.description
        holder.tvPrice.text = "₹${item.price}"

        if (item.imageUrl.isNotEmpty()) {
            try {
                if (item.imageUrl.startsWith("http")) {
                    Glide.with(holder.itemView.context).load(item.imageUrl).into(holder.ivPhoto)
                } else {
                    val imageBytes = Base64.decode(item.imageUrl, Base64.DEFAULT)
                    Glide.with(holder.itemView.context).load(imageBytes).into(holder.ivPhoto)
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        if (isHost) {
            holder.btnDelete.visibility = View.VISIBLE
            holder.btnDelete.setOnClickListener { onDeleteClick?.invoke(item) }
            holder.btnOrder.visibility = View.GONE
            holder.itemView.setOnClickListener { onEditClick?.invoke(item) }
        } else {
            holder.btnDelete.visibility = View.GONE
            holder.btnOrder.visibility = View.VISIBLE
            holder.btnOrder.setOnClickListener { onOrderClick?.invoke(item) }
            
            // Image enlargement for travelers
            holder.ivPhoto.setOnClickListener {
                if (item.imageUrl.isNotEmpty()) {
                    val intent = android.content.Intent(holder.itemView.context, ImagePreviewActivity::class.java)
                    intent.putExtra("IMAGE_URL", item.imageUrl)
                    holder.itemView.context.startActivity(intent)
                }
            }
        }
    }

    override fun getItemCount() = menuItems.size

    fun updateData(newList: List<MenuItem>) {
        menuItems = newList
        notifyDataSetChanged()
    }
}
