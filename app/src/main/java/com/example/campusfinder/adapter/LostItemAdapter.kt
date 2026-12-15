package com.example.campusfinder.adapter

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.campusfinder.R
import com.example.campusfinder.model.LostItem

class LostItemAdapter(
    private var items: List<LostItem>,
    private val onItemClick: (LostItem) -> Unit
) : RecyclerView.Adapter<LostItemAdapter.ItemViewHolder>() {

    class ItemViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvBadge: TextView = view.findViewById(R.id.tvBadge)
        val tvStatus: TextView = view.findViewById(R.id.tvStatus)
        val tvTitle: TextView = view.findViewById(R.id.tvTitle)
        val tvLocation: TextView = view.findViewById(R.id.tvLocation)
        val tvTime: TextView = view.findViewById(R.id.tvTime)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ItemViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_lost_found, parent, false)
        return ItemViewHolder(view)
    }

    override fun onBindViewHolder(holder: ItemViewHolder, position: Int) {
        val item = items[position]

        if (item.type == "LOST") {
            holder.tvBadge.text = "寻物启事"
            holder.tvBadge.setBackgroundColor(Color.parseColor("#D32F2F"))
        } else {
            holder.tvBadge.text = "失物招领"
            holder.tvBadge.setBackgroundColor(Color.parseColor("#1976D2"))
        }

        if (item.isResolved) {
            holder.tvStatus.text = "已完结"
            holder.tvStatus.setTextColor(Color.parseColor("#388E3C"))
        } else {
            holder.tvStatus.text = "进行中"
            holder.tvStatus.setTextColor(Color.parseColor("#F57C00"))
        }

        holder.tvTitle.text = "${item.title} [${item.category}]"
        holder.tvLocation.text = "地点：${item.location}"
        holder.tvTime.text = "发布时间：${item.timestamp}"

        holder.itemView.setOnClickListener {
            onItemClick(item)
        }
    }

    override fun getItemCount(): Int = items.size

    fun updateData(newItems: List<LostItem>) {
        items = newItems
        notifyDataSetChanged()
    }
}