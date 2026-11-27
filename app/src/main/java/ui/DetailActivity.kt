package com.example.louagetrack.ui

import com.example.louagetrack.data.FavorisDBHelper
import android.content.res.ColorStateList
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.louagetrack.R
import com.example.louagetrack.model.Trajet
import com.google.android.material.button.MaterialButton
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup
import java.util.Calendar

class DetailActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_detail)

        // Retrieve the Trajet sent through the Intent
        val trajet: Trajet? = if (Build.VERSION.SDK_INT >= 33) {
            intent.getSerializableExtra("TRAJET", Trajet::class.java)
        } else {
            @Suppress("DEPRECATION")
            intent.getSerializableExtra("TRAJET") as? Trajet
        }

        if (trajet == null) {
            finish()
            return
        }

        // Header
        findViewById<TextView>(R.id.tvIcon).text = iconePour(trajet.type)
        findViewById<TextView>(R.id.tvRoute).text = "${trajet.depart} → ${trajet.destination}"
        findViewById<TextView>(R.id.tvType).text = trajet.type.uppercase()

        // Info card
        findViewById<TextView>(R.id.tvStation).text = trajet.station
        findViewById<TextView>(R.id.tvDuree).text = trajet.duree
        findViewById<TextView>(R.id.tvPrix).text = String.format("%.1f DT", trajet.prix)

        // Next departure
        val prochain = prochainDepart(trajet.horaires)
        findViewById<TextView>(R.id.tvNext).text =
            prochain ?: getString(R.string.detail_no_more)

        // Schedules as chips, next one highlighted
        val chipGroup = findViewById<ChipGroup>(R.id.chipHoraires)
        trajet.horaires.forEach { h ->
            val chip = Chip(this).apply {
                text = h
                isCheckable = false
                if (h == prochain) {
                    chipBackgroundColor = ColorStateList.valueOf(Color.parseColor("#6750A4"))
                    setTextColor(Color.WHITE)
                }
            }
            chipGroup.addView(chip)
        }

        // Buttons
        // Buttons
        findViewById<MaterialButton>(R.id.btnBack).setOnClickListener { finish() }

        val db = FavorisDBHelper(this)
        val btnFavorite = findViewById<MaterialButton>(R.id.btnFavorite)

        fun majBouton() {
            btnFavorite.setText(
                if (db.estFavori(trajet.id)) R.string.detail_favorite_remove
                else R.string.detail_favorite
            )
        }
        majBouton()

        btnFavorite.setOnClickListener {
            if (db.estFavori(trajet.id)) {
                db.supprimer(trajet.id)
                Toast.makeText(this, R.string.detail_favorite_removed, Toast.LENGTH_SHORT).show()
            } else {
                db.ajouter(trajet.id)
                Toast.makeText(this, R.string.detail_favorite_added, Toast.LENGTH_SHORT).show()
            }
            majBouton()
        }
        }
    }

    // Returns the first schedule after the current time, or null if none is left today
    private fun prochainDepart(horaires: List<String>): String? {
        val now = Calendar.getInstance()
        val minutesNow = now.get(Calendar.HOUR_OF_DAY) * 60 + now.get(Calendar.MINUTE)

        return horaires
            .sortedBy { enMinutes(it) }
            .firstOrNull { enMinutes(it) >= minutesNow }
    }

    // "14:30" -> 870
    private fun enMinutes(heure: String): Int {
        val parts = heure.split(":")
        return parts[0].toInt() * 60 + parts[1].toInt()
    }

    private fun iconePour(type: String) = when (type) {
        "Louage" -> "🚐"
        "Bus" -> "🚌"
        "Train" -> "🚆"
        "Métro" -> "🚇"
        else -> "🚏"
    }
