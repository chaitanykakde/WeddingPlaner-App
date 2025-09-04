package com.chaitany.wedplanworld

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.chaitany.wedplanworld.databinding.ActivityMainBinding
import com.chaitany.wedplanworld.features.budget.BudgetFragment
import com.chaitany.wedplanworld.features.checklist.ChecklistFragment
import com.chaitany.wedplanworld.features.guests.GuestsFragment
import com.chaitany.wedplanworld.features.venues.VenuesFragment

class MainActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivityMainBinding
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        setupCustomToolbar()
        setupBottomNavigation()
        
        // Load default fragment
        if (savedInstanceState == null) {
            loadFragment(com.chaitany.wedplanworld.features.home.HomeFragment())
        }
    }
    
    private fun setupCustomToolbar() {
        // Set user greeting and name
        setupUserGreeting()
        
        binding.logoutButton.setOnClickListener {
            showLogoutDialog()
        }
    }
    
    private fun setupUserGreeting() {
        val sharedPrefs = getSharedPreferences("WedPlanPrefs", MODE_PRIVATE)
        val userName = sharedPrefs.getString("user_name", "User") ?: "User"
        
        // Set greeting based on time of day
        val hour = java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY)
        val greeting = when (hour) {
            in 5..11 -> "Good Morning! ☀️"
            in 12..16 -> "Good Afternoon! 🌤️"
            in 17..20 -> "Good Evening! 🌅"
            else -> "Good Night! 🌙"
        }
        
        binding.greetingText.text = greeting
        binding.userNameText.text = "Hello, $userName"
    }
    
    private fun showLogoutDialog() {
        androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle("Logout")
            .setMessage("Are you sure you want to logout?")
            .setPositiveButton("Yes") { _, _ ->
                logout()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
    
    private fun setupBottomNavigation() {
        binding.bottomNavigation.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_checklist -> {
                    loadFragment(com.chaitany.wedplanworld.features.home.HomeFragment())
                    true
                }
                R.id.nav_venues -> {
                    loadFragment(VenuesFragment())
                    true
                }
                R.id.nav_guests -> {
                    loadFragment(GuestsFragment())
                    true
                }
                R.id.nav_countdown -> {
                    loadFragment(com.chaitany.wedplanworld.features.countdown.CountdownFragment())
                    true
                }
                R.id.nav_analytics -> {
                    loadFragment(com.chaitany.wedplanworld.features.analytics.AnalyticsFragment())
                    true
                }
                else -> false
            }
        }
    }
    
    private fun loadFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .setCustomAnimations(
                R.anim.fade_in,
                R.anim.fade_out,
                R.anim.fade_in,
                R.anim.fade_out
            )
            .replace(R.id.fragmentContainer, fragment)
            .commit()
    }
    
    private fun logout() {
        // Clear local session
        val sharedPrefs = getSharedPreferences("WedPlanPrefs", MODE_PRIVATE)
        with(sharedPrefs.edit()) {
            clear()
            apply()
        }
        
        // Navigate back to simple auth
        val intent = Intent(this, com.chaitany.wedplanworld.auth.SimpleAuthActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }
}