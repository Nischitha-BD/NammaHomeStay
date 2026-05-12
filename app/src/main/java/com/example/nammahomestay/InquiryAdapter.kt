package com.example.nammahomestay

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class InquiryAdapter(
    private val inquiries: List<Inquiry>,
    private val onAccept: (Inquiry) -> Unit,
    private val onDecline: (Inquiry) -> Unit
) : RecyclerView.Adapter<InquiryAdapter.InquiryViewHolder>() {

    class InquiryViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvName: TextView = itemView.findViewById(R.id.tvInquiryName)
        val tvPhone: TextView = itemView.findViewById(R.id.tvInquiryPhone)
        val tvDetails: TextView = itemView.findViewById(R.id.tvInquiryBookingDetails)
        val tvMessage: TextView = itemView.findViewById(R.id.tvInquiryMessage)
        val tvStatus: TextView = itemView.findViewById(R.id.tvInquiryStatus)
        val btnCall: Button = itemView.findViewById(R.id.btnCallGuest)
        val btnAccept: Button = itemView.findViewById(R.id.btnAcceptInquiry)
        val btnDecline: Button = itemView.findViewById(R.id.btnDeclineInquiry)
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
        holder.tvStatus.text = "Status: ${inquiry.status}"
        
        when (inquiry.status) {
            "Accepted" -> holder.tvStatus.setTextColor(android.graphics.Color.parseColor("#4CAF50"))
            "Declined" -> holder.tvStatus.setTextColor(android.graphics.Color.parseColor("#F44336"))
            else -> holder.tvStatus.setTextColor(android.graphics.Color.parseColor("#FF9800"))
        }

        // Disable buttons if not pending
        if (inquiry.status != "Pending") {
            holder.btnAccept.isEnabled = false
            holder.btnDecline.isEnabled = false
            holder.btnAccept.alpha = 0.5f
            holder.btnDecline.alpha = 0.5f
        } else {
            holder.btnAccept.isEnabled = true
            holder.btnDecline.isEnabled = true
            holder.btnAccept.alpha = 1.0f
            holder.btnDecline.alpha = 1.0f
        }

        holder.btnCall.setOnClickListener {
            val intent = android.content.Intent(android.content.Intent.ACTION_DIAL)
            intent.data = android.net.Uri.parse("tel:${inquiry.phone}")
            holder.itemView.context.startActivity(intent)
        }

        holder.btnAccept.setOnClickListener { onAccept(inquiry) }
        holder.btnDecline.setOnClickListener { onDecline(inquiry) }
    }

    override fun getItemCount() = inquiries.size
}
