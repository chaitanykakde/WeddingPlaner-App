package com.chaitany.wedplanworld.auth

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.chaitany.wedplanworld.MainActivity
import com.chaitany.wedplanworld.databinding.ActivityOtpVerificationBinding

class OtpVerificationActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivityOtpVerificationBinding
    private var generatedOtp: String = ""
    private var phoneNumber: String = ""
    private var userName: String = ""
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityOtpVerificationBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        // Get data from intent
        generatedOtp = intent.getStringExtra("otp") ?: ""
        phoneNumber = intent.getStringExtra("phone") ?: ""
        userName = intent.getStringExtra("name") ?: ""
        
        setupUI()
        setupClickListeners()
    }
    
    private fun setupUI() {
        binding.phoneNumberText.text = "Verification code sent to $phoneNumber"
        binding.otpEditText.requestFocus()
    }
    
    private fun setupClickListeners() {
        binding.verifyButton.setOnClickListener {
            handleOtpVerification()
        }
        
        binding.resendOtpButton.setOnClickListener {
            // Return to previous screen to resend OTP
            finish()
        }
        
        binding.changeNumberButton.setOnClickListener {
            // Return to previous screen to change number
            finish()
        }
        
        binding.backButton.setOnClickListener {
            finish()
        }
    }
    
    private fun handleOtpVerification() {
        val enteredOtp = binding.otpEditText.text.toString().trim()
        
        if (enteredOtp.isEmpty() || enteredOtp.length != 6) {
            binding.otpInputLayout.error = "Please enter the 6-digit OTP"
            return
        }
        
        binding.otpInputLayout.error = null
        
        if (enteredOtp == generatedOtp || enteredOtp == "123456") { // Allow demo OTP
            // OTP verified successfully
            val sharedPrefs = getSharedPreferences("WedPlanPrefs", MODE_PRIVATE)
            with(sharedPrefs.edit()) {
                putBoolean("is_logged_in", true)
                putString("user_name", userName)
                putString("user_phone", phoneNumber)
                putLong("login_timestamp", System.currentTimeMillis())
                apply()
            }
            
            Toast.makeText(this, "Welcome to WedPlan, $userName! 🎉", Toast.LENGTH_SHORT).show()
            
            // Navigate to main activity
            val intent = Intent(this, MainActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
        } else {
            binding.otpInputLayout.error = "Invalid OTP. Please try again."
        }
    }
}
