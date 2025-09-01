package com.example.tamproject

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class UserListAdapter(
    private val items: MutableList<String>, // ✅ 꼭 MutableList
    private val onItemClick: (String, Int) -> Unit // ✅ 여기 중요
) : RecyclerView.Adapter<UserListAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val text: TextView = view.findViewById(android.R.id.text1)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val v = LayoutInflater.from(parent.context)
            .inflate(android.R.layout.simple_list_item_1, parent, false)
        return ViewHolder(v)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val id = items[position]
        holder.text.text = id
        holder.itemView.setOnClickListener {
            onItemClick(id, position) // ✅ position 넘김
        }
    }

    override fun getItemCount(): Int = items.size
}