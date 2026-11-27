package com.example.louagetrack.ui

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.louagetrack.R
import com.example.louagetrack.model.Trajet
import com.example.louagetrack.util.HoraireUtils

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
        val next: TextView = v.findViewById(R.id.tvNext)
        val couleurNormale: Int = next.currentTextColor
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val v = LayoutInflater.from(parent.context).inflate(R.layout.item_trajet, parent, false)
        return VH(v)
    }

    override fun onBindViewHolder(h: VH, position: Int) {
        val t = items[position]
        val ctx = h.itemView.context

        h.icon.text = iconePour(t.type)
        h.route.text = "${t.depart} → ${t.destination}"
        h.type.text = t.type.uppercase()
        h.info.text = "${t.station} · ${t.duree}"
        h.prix.text = String.format("%.1f DT", t.prix)

        // Next departure badge
        val prochain = HoraireUtils.prochainDepart(t.horaires)
        if (prochain == null) {
            h.next.text = ctx.getString(R.string.next_none)
            h.next.setTextColor(h.couleurNormale)
            h.next.alpha = 0.6f
        } else {
            val minutes = HoraireUtils.minutesAvant(prochain)
            h.next.text = "$prochain · ${HoraireUtils.texteDans(ctx, minutes)}"
            h.next.alpha = 1f
            h.next.setTextColor(
                if (minutes <= 15) ContextCompat.getColor(ctx, R.color.lt_urgent)
                else h.couleurNormale
            )
        }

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