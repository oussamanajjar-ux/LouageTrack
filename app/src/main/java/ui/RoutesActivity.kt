package com.example.louagetrack.ui

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.louagetrack.R
import com.example.louagetrack.data.TrajetRepository
import com.example.louagetrack.model.Trajet
import com.google.android.material.button.MaterialButton
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup
import com.google.android.material.textfield.TextInputEditText

class RoutesActivity : AppCompatActivity() {

    private lateinit var adapter: TrajetAdapter
    private lateinit var etSearch: TextInputEditText
    private lateinit var tvEmpty: TextView
    private lateinit var tvCount: TextView

    private var tousLesTrajets: List<Trajet> = emptyList()
    private var typeChoisi: String? = null   // null = all types

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_routes)
        fun onResume() {
            super.onResume()
            // Recompute the "Dans X min" badges when coming back to this screen
            appliquerFiltres()
        }
        etSearch = findViewById(R.id.etSearch)
        tvEmpty = findViewById(R.id.tvEmpty)
        tvCount = findViewById(R.id.tvCount)
        val tvWelcome = findViewById<TextView>(R.id.tvWelcome)
        val btnLogout = findViewById<MaterialButton>(R.id.btnLogout)
        val btnFavorites = findViewById<MaterialButton>(R.id.btnFavorites)
        val rv = findViewById<RecyclerView>(R.id.rvTrajets)
        val chipGroup = findViewById<ChipGroup>(R.id.chipGroup)

        // Welcome message (username received through the Intent)
        val user = intent.getStringExtra("USER").orEmpty()
        tvWelcome.text = if (user.isBlank()) "Bienvenue 👋" else "Bonjour, $user 👋"

        // Load routes from JSON
        tousLesTrajets = TrajetRepository.chargerDepuisJSON(this)

        // RecyclerView: tapping a card opens the detail screen
        adapter = TrajetAdapter(tousLesTrajets) { trajet ->
            val intent = Intent(this, DetailActivity::class.java)
            intent.putExtra("TRAJET", trajet)
            startActivity(intent)
        }
        rv.layoutManager = LinearLayoutManager(this)
        rv.adapter = adapter

        // Chips generated from the JSON types
        val types = tousLesTrajets.map { it.type }.distinct()
        val chipTous = creerChip(getString(R.string.filter_all), true)
        chipGroup.addView(chipTous)
        types.forEach { chipGroup.addView(creerChip(it, false)) }

        chipGroup.setOnCheckedStateChangeListener { group, checkedIds ->
            if (checkedIds.isNotEmpty()) {
                val chip = group.findViewById<Chip>(checkedIds[0])
                typeChoisi = if (chip.id == chipTous.id) null else chip.text.toString()
                appliquerFiltres()
            }
        }

        // Live search
        etSearch.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) = appliquerFiltres()
            override fun beforeTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
            override fun onTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}

        })

        // Favorites screen
        btnFavorites.setOnClickListener {
            startActivity(Intent(this, FavorisActivity::class.java))
        }

        // Logout (the username stays saved if Remember Me is active)
        btnLogout.setOnClickListener {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }

        appliquerFiltres()
    }

    private fun creerChip(texte: String, coche: Boolean): Chip {
        return Chip(this).apply {
            text = texte
            id = View.generateViewId()
            isCheckable = true
            isChecked = coche
        }
    }

    private fun appliquerFiltres() {
        val q = etSearch.text.toString().trim().lowercase()
        val resultats = tousLesTrajets.filter {
            (typeChoisi == null || it.type == typeChoisi) &&
                    (it.depart.lowercase().contains(q) || it.destination.lowercase().contains(q))
        }
        adapter.update(resultats)
        tvCount.text = getString(R.string.routes_count, resultats.size)
        tvEmpty.visibility = if (resultats.isEmpty()) View.VISIBLE else View.GONE
    }
}