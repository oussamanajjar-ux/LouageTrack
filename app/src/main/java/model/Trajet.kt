package com.example.louagetrack.model

import java.io.Serializable

data class Trajet(
    val id: Int,
    val depart: String,
    val destination: String,
    val type: String,
    val prix: Double,
    val duree: String,
    val station: String,
    val horaires: List<String>
) : Serializable