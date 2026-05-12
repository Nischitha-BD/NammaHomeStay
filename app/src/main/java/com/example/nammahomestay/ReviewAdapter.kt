package com.example.nammahomestay

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class ReviewAdapter(
    private var reviews: List<Review>,
    private val isHost: Boolean = false,
    private val onReplyClick: ((Review) -> Unit)? = null
) : RecyclerView.Adapter<ReviewAdapter.ReviewViewHolder>() {

    class ReviewViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvName: TextView = itemView.findViewById(R.id.tvReviewerName)
        val tvRating: TextView = itemView.findViewById(R.id.tvReviewRating)
        val tvComment: TextView = itemView.findViewById(R.id.tvReviewComment)
        val llReply: LinearLayout = itemView.findViewById(R.id.llHostReply)
        val tvReplyText: TextView = itemView.findViewById(R.id.tvHostReplyText)
        val btnReply: Button = itemView.findViewById(R.id.btnReplyReview)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ReviewViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_review, parent, false)
        return ReviewViewHolder(view)
    }

    override fun onBindViewHolder(holder: ReviewViewHolder, position: Int) {
        val review = reviews[position]
        holder.tvName.text = review.travelerName
        holder.tvRating.text = "★ ${review.rating}"
        holder.tvComment.text = review.comment

        if (review.hostReply.isNotEmpty()) {
            holder.llReply.visibility = View.VISIBLE
            holder.tvReplyText.text = review.hostReply
            holder.btnReply.visibility = View.GONE
        } else {
            holder.llReply.visibility = View.GONE
            if (isHost) {
                holder.btnReply.visibility = View.VISIBLE
                holder.btnReply.setOnClickListener { onReplyClick?.invoke(review) }
            } else {
                holder.btnReply.visibility = View.GONE
            }
        }
    }

    override fun getItemCount() = reviews.size

    fun updateData(newList: List<Review>) {
        reviews = newList
        notifyDataSetChanged()
    }
}
