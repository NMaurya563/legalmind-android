package com.example.legalmind

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide

class LawyerAdapter(private val list: List<Lawyer>) :
    RecyclerView.Adapter<LawyerAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val name: TextView = view.findViewById(R.id.tvName)
        val spec: TextView = view.findViewById(R.id.tvSpec)
        val exp: TextView = view.findViewById(R.id.tvExp)
        val image: ImageView = view.findViewById(R.id.ivLawyer)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_lawyer, parent, false)
        return ViewHolder(view)
    }

    override fun getItemCount() = list.size

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val lawyer = list[position]
        holder.name.text = lawyer.name
        holder.spec.text = lawyer.specialization
        holder.exp.text = holder.itemView.context.getString(R.string.years_experience, lawyer.experience)

        if (lawyer.imageUrl.isNotEmpty()) {
            Glide.with(holder.itemView.context)
                .load(lawyer.imageUrl)
                .placeholder(R.drawable.k)
                .error(R.drawable.k)
                .into(holder.image)
        } else {
            holder.image.setImageResource(R.drawable.k)
        }
    }
}