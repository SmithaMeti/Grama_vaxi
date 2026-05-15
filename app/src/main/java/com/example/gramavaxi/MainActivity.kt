package com.example.gramavaxi

import android.Manifest
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.fragment.app.Fragment
import com.google.android.material.bottomnavigation.BottomNavigationView

class MainActivity : AppCompatActivity() {

    private var currentUsername: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Session and User Validation
        val sessionPref = getSharedPreferences("GramaVaxiPrefs", Context.MODE_PRIVATE)
        val isLoggedIn = sessionPref.getBoolean("is_logged_in", false)
        currentUsername = sessionPref.getString("current_user", null)

        if (!isLoggedIn || currentUsername == null) {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
            return
        }

        setContentView(R.layout.activity_main)

        // Setup Toolbar for Logout Menu
        val toolbar = findViewById<Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)

        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
            requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 101)
        }

        val bottomNav = findViewById<BottomNavigationView>(R.id.bottom_navigation)
        loadFragment(DashboardFragment())

        bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_dashboard -> { loadFragment(DashboardFragment()); true }
                R.id.nav_disease -> { loadFragment(DiseaseFragment()); true }
                R.id.nav_add -> { loadFragment(AddAnimalFragment()); true }
                else -> false
            }
        }
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.top_menu, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == R.id.action_logout) {
            logoutUser()
            return true
        }
        return super.onOptionsItemSelected(item)
    }

    fun getCurrentUser(): String? = currentUsername

    private fun loadFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, fragment)
            .commit()
    }

    fun logoutUser() {
        getSharedPreferences("GramaVaxiPrefs", Context.MODE_PRIVATE).edit().apply {
            putBoolean("is_logged_in", false)
            remove("current_user")
            apply()
        }
        val intent = Intent(this, LogoutActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }
}