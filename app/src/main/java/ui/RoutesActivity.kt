package com.example.louagetrack.ui

import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.example.louagetrack.R

class RoutesActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_routes)

        val user = intent.getStringExtra("USER").orEmpty()
        findViewById<TextView>(R.id.tvWelcome).text = "Bonjour, $user 👋"
    }
}