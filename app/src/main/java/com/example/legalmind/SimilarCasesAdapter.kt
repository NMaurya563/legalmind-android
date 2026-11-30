package com.example.legalmind

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class SimilarCasesAdapter(private var cases: List<SimilarCase>) :
    RecyclerView.Adapter<SimilarCasesAdapter.ViewHolder>() {

    fun updateData(newCases: List<SimilarCase>) {
        cases = newCases
        notifyDataSetChanged()
    }

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvCaseName: TextView = view.findViewById(R.id.tvCaseName)
        val tvCaseType: TextView = view.findViewById(R.id.tvCaseType)
        val tvCourt: TextView = view.findViewById(R.id.tvCourt)
        val tvSimilarity: TextView = view.findViewById(R.id.tvSimilarity)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_similar_case, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val case = cases[position]
        holder.tvCaseName.text = case.case_name
        holder.tvCaseType.text = "Type: ${case.case_type} | Category: ${case.case_category}"
        holder.tvCourt.text = "Court: ${case.court}"
        holder.tvSimilarity.text = "Similarity: ${case.similarity_percent}%"
    }

    override fun getItemCount() = cases.size
}
