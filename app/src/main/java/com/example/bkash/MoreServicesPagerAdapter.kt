package com.example.bkash

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.GridLayout
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

// Data class for service item
data class MoreServiceItem(val iconRes: Int, val title: String)

class MoreServicesPagerAdapter(
    private val context: Context,
    private val pages: List<List<MoreServiceItem?>>
) : RecyclerView.Adapter<MoreServicesPagerAdapter.PageViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PageViewHolder {
        val view = LayoutInflater.from(context).inflate(R.layout.item_more_services_page, parent, false)
        return PageViewHolder(view)
    }

    override fun getItemCount(): Int = pages.size

    override fun onBindViewHolder(holder: PageViewHolder, position: Int) {
        holder.bind(pages[position])
    }

    inner class PageViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val gridLayout: GridLayout = itemView as GridLayout

        fun bind(items: List<MoreServiceItem?>) {
            gridLayout.removeAllViews()
            for ((i, item) in items.withIndex()) {
                val cell = LayoutInflater.from(context).inflate(R.layout.item_more_services_cell, gridLayout, false)
                val icon = cell.findViewById<ImageView>(R.id.service_icon)
                val title = cell.findViewById<TextView>(R.id.service_title)
                if (item != null) {
                    icon.setImageResource(item.iconRes)
                    title.text = item.title
                    icon.visibility = View.VISIBLE
                    title.visibility = View.VISIBLE
                } else {
                    icon.visibility = View.INVISIBLE
                    title.visibility = View.INVISIBLE
                }
                gridLayout.addView(cell)
            }
        }
    }
}
