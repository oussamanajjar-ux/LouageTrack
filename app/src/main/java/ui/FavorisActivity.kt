package com.example.louagetrack.ui

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.louagetrack.R
import com.example.louagetrack.data.FavorisDBHelper
import com.example.louagetrack.data.TrajetRepository
import com.example.louagetrack.model.Trajet
import com.google.android.material.button.MaterialButton
import com.google.android.material.snackbar.Snackbar

class FavorisActivity : AppCompatActivity() {

    private lateinit var db: FavorisDBHelper
    private lateinit var adapter: TrajetAdapter
    private lateinit var rv: RecyclerView
    private lateinit var tvEmpty: TextView
    private lateinit var tvCount: TextView

    private var tousLesTrajets: List<Trajet> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_favoris)

        db = FavorisDBHelper(this)
        tousLesTrajets = TrajetRepository.chargerDepuisJSON(this)

        rv = findViewById(R.id.rvFavoris)
        tvEmpty = findViewById(R.id.tvEmpty)
        tvCount = findViewById(R.id.tvCount)

        findViewById<MaterialButton>(R.id.btnBack).setOnClickListener { finish() }

        // Tap a favorite: open its detail screen
        adapter = TrajetAdapter(emptyList()) { trajet ->
            val intent = Intent(this, DetailActivity::class.java)
            intent.putExtra("TRAJET", trajet)
            startActivity(intent)
        }
        rv.layoutManager = LinearLayoutManager(this)
        rv.adapter = adapter

        // Swipe left or right: remove, with an Undo
        val swipe = object : ItemTouchHelper.SimpleCallback(
            0, ItemTouchHelper.LEFT or ItemTouchHelper.RIGHT
        ) {
            override fun onMove(
                recyclerView: RecyclerView,
                viewHolder: RecyclerView.ViewHolder,
                target: RecyclerView.ViewHolder
            ) = false

            override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {
                val pos = viewHolder.bindingAdapterPosition
                if (pos == RecyclerView.NO_POSITION) return

                val trajet = adapter.getItem(pos)
                db.supprimer(trajet.id)
                charger()

                Snackbar.make(rv, R.string.detail_favorite_removed, Snackbar.LENGTH_LONG)
                    .setAction(R.string.favoris_undo) {
                        db.ajouter(trajet.id)
                        charger()
                    }
                    .show()
            }
        }
        ItemTouchHelper(swipe).attachToRecyclerView(rv)
    }

    // Reload when coming back from the detail screen (the favorite may have been removed there)
    override fun onResume() {
        super.onResume()
        charger()
    }

    private fun charger() {
        val ids = db.getIds()
        val favoris = ids.mapNotNull { id -> tousLesTrajets.find { it.id == id } }
        adapter.update(favoris)
        tvCount.text = getString(R.string.favoris_count, favoris.size)
        tvEmpty.visibility = if (favoris.isEmpty()) View.VISIBLE else View.GONE
    }
}