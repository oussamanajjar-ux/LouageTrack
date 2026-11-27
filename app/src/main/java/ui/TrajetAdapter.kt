package com.example.louagetrack.ui

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.louagetrack.R
import com.example.louagetrack.model.Trajet

class TrajetAdapter(
    private var items: List<Trajet>,
    private val onClick: (Trajet) -> Unit
) : RecyclerView.Adapter<TrajetAdapter.VH>() {

    class VH(v: View) : RecyclerView.ViewHolder(v) {
        val icon: TextView = v.findViewById(R.id.tvIcon)
        val route: TextView = v.findViewById(R.id.tvRoute)
        val type: TextView = v.findViewById(R.id.tvType)
        val info: TextView = v.findViewById(R.id.tvInfo)
        val prix: TextView = v.findViewById(R.id.tvPrix)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val v = LayoutInflater.from(parent.context).inflate(R.layout.item_trajet, parent, false)
        return VH(v)
    }

    override fun onBindViewHolder(h: VH, position: Int) {
        val t = items[position]
        h.icon.text = iconePour(t.type)
        h.route.text = "${t.depart} → ${t.destination}"
        h.type.text = t.type.uppercase()
        h.info.text = "${t.station} · ${t.duree}"
        h.prix.text = String.format("%.1f DT", t.prix)
        h.itemView.setOnClickListener { onClick(t) }
    }

    override fun getItemCount() = items.size
    fun getItem(position: Int): Trajet = items[position]

    fun update(newItems: List<Trajet>) {
        items = newItems
        notifyDataSetChanged()
    }

    private fun iconePour(type: String) = when (type) {
        "Louage" -> "🚐"
        "Bus" -> "🚌"
        "Train" -> "🚆"
        "Métro" -> "🚇"
        else -> "🚏"
    }
}