package com.example.louagetrack.data

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class FavorisDBHelper(context: Context) :
    SQLiteOpenHelper(context, "louage.db", null, 1) {

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE favoris(
                trajet_id INTEGER PRIMARY KEY,
                date_ajout INTEGER NOT NULL
            )
            """
        )
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS favoris")
        onCreate(db)
    }

    fun ajouter(trajetId: Int) {
        val values = ContentValues().apply {
            put("trajet_id", trajetId)
            put("date_ajout", System.currentTimeMillis())
        }
        // REPLACE avoids a crash if the id already exists
        writableDatabase.insertWithOnConflict(
            "favoris", null, values, SQLiteDatabase.CONFLICT_REPLACE
        )
    }

    fun supprimer(trajetId: Int) {
        writableDatabase.delete("favoris", "trajet_id = ?", arrayOf(trajetId.toString()))
    }

    fun estFavori(trajetId: Int): Boolean {
        val c = readableDatabase.rawQuery(
            "SELECT 1 FROM favoris WHERE trajet_id = ?",
            arrayOf(trajetId.toString())
        )
        val existe = c.moveToFirst()
        c.close()
        return existe
    }

    // Most recently added first
    fun getIds(): List<Int> {
        val liste = ArrayList<Int>()
        val c = readableDatabase.rawQuery(
            "SELECT trajet_id FROM favoris ORDER BY date_ajout DESC", null
        )
        while (c.moveToNext()) {
            liste.add(c.getInt(0))
        }
        c.close()
        return liste
    }
}