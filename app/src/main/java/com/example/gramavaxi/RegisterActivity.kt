package com.example.gramavaxi

import android.content.Context
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity

class RegisterActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register)

        val etUser = findViewById<EditText>(R.id.etRegUsername)
        val etPass = findViewById<EditText>(R.id.etRegPassword)
        val btnRegister = findViewById<Button>(R.id.btnRegister)

        btnRegister.setOnClickListener {
            val user = etUser.text.toString().trim()
            val pass = etPass.text.toString().trim()

            if (user.isNotEmpty() && pass.isNotEmpty()) {
                val sharedPref = getSharedPreferences("GramaVaxiAuth", Context.MODE_PRIVATE)

                // Store the password using the username as the key
                sharedPref.edit().putString("USER_$user", pass).apply()

                Toast.makeText(this, "Registration Successful!", Toast.LENGTH_SHORT).show()
                finish() // Go back to Login screen
            } else {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show()
            }
        }
    }
}