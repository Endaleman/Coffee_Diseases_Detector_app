package com.project.coffeediseasedetectapp.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.project.coffeediseasedetectapp.R
import com.project.coffeediseasedetectapp.data.DetectionHistory
import java.text.SimpleDateFormat
import java.util.*

class HistoryAdapter(
    private val onItemClick: (DetectionHistory) -> Unit
) : ListAdapter<DetectionHistory, HistoryAdapter.ViewHolder>(DiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_detection_history, parent, false)
        return ViewHolder(view, onItemClick)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class ViewHolder(
        itemView: View,
        private val onItemClick: (DetectionHistory) -> Unit
    ) : RecyclerView.ViewHolder(itemView) {
        private val imageView: ImageView = itemView.findViewById(R.id.imageView)
        private val diseaseTextView: TextView = itemView.findViewById(R.id.diseaseTextView)
        private val confidenceTextView: TextView = itemView.findViewById(R.id.confidenceTextView)
        private val dateTextView: TextView = itemView.findViewById(R.id.dateTextView)
        
        private val dateFormat = SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault())

        fun bind(history: DetectionHistory) {
            // Load image using Glide
            Glide.with(itemView.context)
                .load(history.imagePath)
                .placeholder(android.R.drawable.ic_menu_gallery)
                .error(android.R.drawable.ic_dialog_alert)
                .into(imageView)

            // Set text views
            diseaseTextView.text = history.disease
            confidenceTextView.text = itemView.context.getString(
                R.string.confidence_level,
                String.format("%.2f", history.confidence)
            )
            dateTextView.text = dateFormat.format(Date(history.timestamp))

            // Set click listener
            itemView.setOnClickListener { onItemClick(history) }
        }
    }

    private class DiffCallback : DiffUtil.ItemCallback<DetectionHistory>() {
        override fun areItemsTheSame(oldItem: DetectionHistory, newItem: DetectionHistory): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: DetectionHistory, newItem: DetectionHistory): Boolean {
            return oldItem == newItem
        }
    }
}
