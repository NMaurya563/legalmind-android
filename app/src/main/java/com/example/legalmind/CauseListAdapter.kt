package com.example.legalmind

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.legalmind.databinding.ItemCauseListBinding

class CauseListAdapter(private val list: List<CaseRecord>) : RecyclerView.Adapter<CauseListAdapter.ViewHolder>() {

    class ViewHolder(val binding: ItemCauseListBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemCauseListBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = list[position]
        holder.binding.tvCaseId.text = "CASE ID: ${item.caseId}"
        holder.binding.tvHearingDate.text = "Hearing Date: ${item.hearingDate}"
    }

    override fun getItemCount() = list.size
}
