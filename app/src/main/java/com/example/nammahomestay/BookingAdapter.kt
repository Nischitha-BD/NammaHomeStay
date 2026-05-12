package com.example.nammahomestay

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class BookingAdapter(private val bookings: List<Booking>) : RecyclerView.Adapter<BookingAdapter.BookingViewHolder>() {

    class BookingViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvHomestayName: TextView = itemView.findViewById(R.id.tvBookingHomestayName)
        val tvTravelerName: TextView = itemView.findViewById(R.id.tvBookingTravelerName)
        val tvRoomType: TextView = itemView.findViewById(R.id.tvBookingRoomType)
        val tvDates: TextView = itemView.findViewById(R.id.tvBookingDates)
        val tvPrice: TextView = itemView.findViewById(R.id.tvBookingPrice)
        val tvStatus: TextView = itemView.findViewById(R.id.tvBookingStatus)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BookingViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_booking, parent, false)
        return BookingViewHolder(view)
    }

    override fun onBindViewHolder(holder: BookingViewHolder, position: Int) {
        val booking = bookings[position]
        holder.tvHomestayName.text = booking.homestayName
        holder.tvTravelerName.text = "Traveler: ${booking.travelerName}"
        holder.tvRoomType.text = "Room: ${booking.roomType}"
        holder.tvDates.text = "Dates: ${booking.checkInDate} - ${booking.checkOutDate}"
        holder.tvPrice.text = "Amount: ₹${booking.price}"
        holder.tvStatus.text = "Status: ${booking.status}"
    }

    override fun getItemCount() = bookings.size
}
