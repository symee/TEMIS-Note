package com.temisnote.ui.dashboard

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.temisnote.data.local.entity.Document
import com.temisnote.databinding.ItemDocumentCardBinding
import java.text.SimpleDateFormat
import java.util.*

class DocumentAdapter(
    private val context: android.content.Context,
    private val onClick: (Document) -> Unit
) : ListAdapter<Document, DocumentAdapter.DocumentViewHolder>(DiffCallback) {
    
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): DocumentViewHolder {
        val binding = ItemDocumentCardBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return DocumentViewHolder(binding)
    }
    
    override fun onBindViewHolder(holder: DocumentViewHolder, position: Int) {
        val doc = getItem(position)
        holder.bind(doc)
        holder.itemView.setOnClickListener { onClick(doc) }
    }
    
    inner class DocumentViewHolder(private val binding: ItemDocumentCardBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(doc: Document) {
            binding.titleText.text = doc.title
            binding.typeText.text = doc.type.name
            binding.dateText.text = SimpleDateFormat("MMM d, yyyy", Locale.getDefault()).format(Date(doc.lastModified))
            binding.favoriteIcon.visibility = if (doc.isFavorite) android.view.View.VISIBLE else android.view.View.GONE
        }
    }
    
    companion object DiffCallback : DiffUtil.ItemCallback<Document>() {
        override fun areItemsTheSame(oldItem: Document, newItem: Document) = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: Document, newItem: Document) = oldItem == newItem
    }
}