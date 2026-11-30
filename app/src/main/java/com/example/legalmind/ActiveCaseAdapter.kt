package com.example.legalmind

import android.view.*
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class ActiveCaseAdapter(private val list: List<ActiveCase>) :
    RecyclerView.Adapter<ActiveCaseAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val title = view.findViewById<TextView>(R.id.tvCaseTitle)
        val client = view.findViewById<TextView>(R.id.tvClientName)
        val type = view.findViewById<TextView>(R.id.tvCaseType)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_active_case, parent, false)
        return ViewHolder(view)
    }

    override fun getItemCount() = list.size

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val case = list[position]
        holder.title.text = case.caseTitle
        holder.client.text = "Client: ${case.clientName}"
        holder.type.text = "Type: ${case.caseType}"
    }
}