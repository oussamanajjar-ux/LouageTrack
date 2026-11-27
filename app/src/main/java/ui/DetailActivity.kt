package com.example.louagetrack.ui

import android.content.res.ColorStateList
import android.os.Build
import android.os.Bundle
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.example.louagetrack.R
import com.example.louagetrack.data.FavorisDBHelper
import com.example.louagetrack.model.Trajet
import com.example.louagetrack.util.HoraireUtils
import com.google.android.material.button.MaterialButton
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup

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

        // Next departure with countdown
        val prochain = HoraireUtils.prochainDepart(trajet.horaires)
        findViewById<TextView>(R.id.tvNext).text =
            if (prochain == null) {
                getString(R.string.detail_no_more)
            } else {
                val minutes = HoraireUtils.minutesAvant(prochain)
                "$prochain · ${HoraireUtils.texteDans(this, minutes)}"
            }

        // Schedules as chips, next one highlighted with the theme colors
        val chipGroup = findViewById<ChipGroup>(R.id.chipHoraires)
        trajet.horaires.forEach { h ->
            val chip = Chip(this).apply {
                text = h
                isCheckable = false
                if (h == prochain) {
                    chipBackgroundColor = ColorStateList.valueOf(
                        ContextCompat.getColor(context, R.color.lt_primary)
                    )
                    setTextColor(ContextCompat.getColor(context, R.color.lt_on_primary))
                }
            }
            chipGroup.addView(chip)
        }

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

    private fun iconePour(type: String) = when (type) {
        "Louage" -> "🚐"
        "Bus" -> "🚌"
        "Train" -> "🚆"
        "Métro" -> "🚇"
        else -> "🚏"
    }
}