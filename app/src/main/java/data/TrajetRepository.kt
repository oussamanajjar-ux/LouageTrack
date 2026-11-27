package com.example.louagetrack.data

import android.content.Context
import com.example.louagetrack.model.Trajet
import org.json.JSONObject

object TrajetRepository {

    fun chargerDepuisJSON(context: Context): List<Trajet> {
        val liste = ArrayList<Trajet>()
        val json = context.assets.open("trajets.json").bufferedReader().use { it.readText() }
        val array = JSONObject(json).getJSONArray("trajets")

        for (i in 0 until array.length()) {
            val t = array.getJSONObject(i)

            val horairesArray = t.getJSONArray("horaires")
            val horaires = ArrayList<String>()
            for (j in 0 until horairesArray.length()) {
                horaires.add(horairesArray.getString(j))
            }

            liste.add(
                Trajet(
                    id = t.getInt("id"),
                    depart = t.getString("depart"),
                    destination = t.getString("destination"),
                    type = t.getString("type"),
                    prix = t.getDouble("prix"),
                    duree = t.getString("duree"),
                    station = t.getString("station"),
                    horaires = horaires
                )
            )
        }
        return liste
    }
}