package com.example.nammahomestay

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class InquiryAdapter(private val inquiries: List<Inquiry>) : RecyclerView.Adapter<InquiryAdapter.InquiryViewHolder>() {

    class InquiryViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvName: TextView = itemView.findViewById(R.id.tvInquiryName)
        val tvPhone: TextView = itemView.findViewById(R.id.tvInquiryPhone)
        val tvDetails: TextView = itemView.findViewById(R.id.tvInquiryBookingDetails)
        val tvMessage: TextView = itemView.findViewById(R.id.tvInquiryMessage)
        val btnCall: Button = itemView.findViewById(R.id.btnCallGuest)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): InquiryViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_inquiry, parent, false)
        return InquiryViewHolder(view)
    }

    override fun onBindViewHolder(holder: InquiryViewHolder, position: Int) {
        val inquiry = inquiries[position]
        holder.tvName.text = "From: ${inquiry.name}"
        holder.tvPhone.text = "Phone: ${inquiry.phone}"
        holder.tvDetails.text = "Booking: ${inquiry.numGuests} Guests • ${inquiry.roomType}\nDates: ${inquiry.checkInDate} - ${inquiry.checkOutDate}"
        holder.tvMessage.text = inquiry.message
        
        holder.btnCall.setOnClickListener {
            val intent = android.content.Intent(android.content.Intent.ACTION_DIAL)
            intent.data = android.net.Uri.parse("tel:${inquiry.phone}")
            holder.itemView.context.startActivity(intent)
        }
    }

    override fun getItemCount() = inquiries.size
}
