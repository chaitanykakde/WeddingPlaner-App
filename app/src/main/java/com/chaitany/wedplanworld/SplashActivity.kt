package com.chaitany.wedplanworld

import android.animation.AnimatorSet
import android.animation.ObjectAnimator
import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.view.animation.AccelerateDecelerateInterpolator
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityOptionsCompat
import androidx.core.util.Pair
import com.chaitany.wedplanworld.databinding.ActivitySplashBinding
import com.chaitany.wedplanworld.auth.SimpleAuthActivity

class SplashActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivitySplashBinding
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySplashBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        // Check if user is already logged in
        checkUserSession()
    }
    
    private fun checkUserSession() {
        val sharedPrefs = getSharedPreferences("WedPlanPrefs", MODE_PRIVATE)
        val isLoggedIn = sharedPrefs.getBoolean("is_logged_in", false)
        
        if (isLoggedIn) {
            // User is already logged in, go directly to MainActivity
            Handler(Looper.getMainLooper()).postDelayed({
                navigateToMain()
            }, 1500)
        } else {
            // User not logged in, show animation and go to auth
            startLogoAnimation()
        }
    }
    
    private fun startLogoAnimation() {
        // Initial state - logo is invisible and scaled down
        binding.logoImageView.alpha = 0f
        binding.logoImageView.scaleX = 0.5f
        binding.logoImageView.scaleY = 0.5f
        binding.appNameTextView.alpha = 0f
        
        // Create fade in and scale up animation for logo
        val logoFadeIn = ObjectAnimator.ofFloat(binding.logoImageView, "alpha", 0f, 1f)
        val logoScaleX = ObjectAnimator.ofFloat(binding.logoImageView, "scaleX", 0.5f, 1f)
        val logoScaleY = ObjectAnimator.ofFloat(binding.logoImageView, "scaleY", 0.5f, 1f)
        
        // Create fade in animation for app name
        val appNameFadeIn = ObjectAnimator.ofFloat(binding.appNameTextView, "alpha", 0f, 1f)
        
        // Combine animations
        val logoAnimatorSet = AnimatorSet()
        logoAnimatorSet.playTogether(logoFadeIn, logoScaleX, logoScaleY)
        logoAnimatorSet.duration = 1000
        logoAnimatorSet.interpolator = AccelerateDecelerateInterpolator()
        
        appNameFadeIn.duration = 800
        appNameFadeIn.startDelay = 500
        appNameFadeIn.interpolator = AccelerateDecelerateInterpolator()
        
        // Start animations
        logoAnimatorSet.start()
        appNameFadeIn.start()
        
        // Navigate to AuthActivity after 2 seconds with shared element transition
        Handler(Looper.getMainLooper()).postDelayed({
            navigateToAuth()
        }, 2000)
    }
    
    private fun navigateToAuth() {
        val intent = Intent(this, SimpleAuthActivity::class.java)
        startActivity(intent)
        finish()
    }
    
    private fun navigateToMain() {
        val intent = Intent(this, MainActivity::class.java)
        startActivity(intent)
        finish()
    }
}
