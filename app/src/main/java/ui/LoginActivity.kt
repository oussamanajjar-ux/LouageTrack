package com.example.louagetrack.ui

import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.louagetrack.R
import com.google.android.material.button.MaterialButton
import com.google.android.material.checkbox.MaterialCheckBox
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout

class LoginActivity : AppCompatActivity() {

    private lateinit var prefs: SharedPreferences

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        val tilUser = findViewById<TextInputLayout>(R.id.tilUser)
        val etUser = findViewById<TextInputEditText>(R.id.etUser)
        val cbRemember = findViewById<MaterialCheckBox>(R.id.cbRemember)
        val btnLogin = findViewById<MaterialButton>(R.id.btnLogin)

        prefs = getSharedPreferences("LouagePrefs", Context.MODE_PRIVATE)

        // Pre-fill the saved username (Remember Me)
        etUser.setText(prefs.getString("USER", ""))
        cbRemember.isChecked = prefs.getBoolean("REMEMBER", false)

        btnLogin.setOnClickListener {
            val user = etUser.text.toString().trim()

            // Validation
            if (user.isEmpty()) {
                tilUser.error = getString(R.string.login_error_empty)
                return@setOnClickListener
            }
            tilUser.error = null

            // Save or clear preferences
            val editor = prefs.edit()
            if (cbRemember.isChecked) {
                editor.putString("USER", user)
                editor.putBoolean("REMEMBER", true)
            } else {
                editor.clear()
            }
            editor.apply()

            // Navigate to the routes screen with an Intent
            val intent = Intent(this, RoutesActivity::class.java)
            intent.putExtra("USER", user)
            startActivity(intent)
            finish()
        }
    }
}