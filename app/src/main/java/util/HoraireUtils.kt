package com.example.louagetrack.util

import android.content.Context
import com.example.louagetrack.R
import java.util.Calendar

object HoraireUtils {

    // "14:30" -> 870
    fun enMinutes(heure: String): Int {
        val p = heure.split(":")
        return p[0].toInt() * 60 + p[1].toInt()
    }

    private fun minutesMaintenant(): Int {
        val now = Calendar.getInstance()
        return now.get(Calendar.HOUR_OF_DAY) * 60 + now.get(Calendar.MINUTE)
    }

    // First schedule at or after the current time, or null if none is left today
    fun prochainDepart(horaires: List<String>): String? {
        val maintenant = minutesMaintenant()
        return horaires
            .sortedBy { enMinutes(it) }
            .firstOrNull { enMinutes(it) >= maintenant }
    }

    fun minutesAvant(heure: String): Int = enMinutes(heure) - minutesMaintenant()

    // "Maintenant", "Dans 25 min", "Dans 2h05"
    fun texteDans(context: Context, minutes: Int): String = when {
        minutes <= 0 -> context.getString(R.string.next_now)
        minutes < 60 -> context.getString(R.string.next_in_min, minutes)
        else -> context.getString(R.string.next_in_hours, minutes / 60, minutes % 60)
    }
}