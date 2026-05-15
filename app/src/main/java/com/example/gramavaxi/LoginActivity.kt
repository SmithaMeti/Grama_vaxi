package com.example.gramavaxi

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity

class LoginActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        val etUser = findViewById<EditText>(R.id.etUsername)
        val etPass = findViewById<EditText>(R.id.etPassword)
        val btnLogin = findViewById<Button>(R.id.btnLogin)
        val tvRegister = findViewById<TextView>(R.id.tvRegisterLink)

        val authPref = getSharedPreferences("GramaVaxiAuth", Context.MODE_PRIVATE)
        val sessionPref = getSharedPreferences("GramaVaxiPrefs", Context.MODE_PRIVATE)

        btnLogin.setOnClickListener {
            val user = etUser.text.toString().trim()
            val pass = etPass.text.toString().trim()
            val savedPass = authPref.getString("USER_$user", null)

            if (savedPass != null && savedPass == pass) {
                sessionPref.edit().apply {
                    putBoolean("is_logged_in", true)
                    putString("current_user", user)
                    apply()
                }
                startActivity(Intent(this, MainActivity::class.java))
                finish()
            } else {
                // RECOMMENDED: Add a Toast so users know why login failed
                Toast.makeText(this, "Invalid username or password", Toast.LENGTH_SHORT).show()
            }
        }

        tvRegister.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }
    }
}