package com.example.practicalproject

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

internal class CategoryAdapter(
    private val categories: List<Category>,
    private val onCategoryClick: (Category) -> Unit,
) : RecyclerView.Adapter<CategoryAdapter.CategoryHolder>() {
    class CategoryHolder(view: View) : RecyclerView.ViewHolder(view) {
        private val poster = view.findViewById<ImageView>(R.id.categoryPoster)
        private val title = view.findViewById<TextView>(R.id.categoryTitle)

        fun bind(category: Category, onClick: (Category) -> Unit) {
            poster.setImageResource(category.poster)
            title.text = category.name
            itemView.contentDescription = category.name
            itemView.setOnClickListener { onClick(category) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CategoryHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_category_card, parent, false)
        return CategoryHolder(view)
    }

    override fun onBindViewHolder(holder: CategoryHolder, position: Int) {
        holder.bind(categories[position], onCategoryClick)
    }

    override fun getItemCount(): Int = categories.size
}
