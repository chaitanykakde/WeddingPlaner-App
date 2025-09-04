package com.chaitany.wedplanworld.auth

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.telephony.SmsManager
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.chaitany.wedplanworld.MainActivity
import com.chaitany.wedplanworld.databinding.ActivitySimpleAuthBinding
import kotlin.random.Random

class SimpleAuthActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivitySimpleAuthBinding
    private var generatedOtp: String = ""
    private var phoneNumber: String = ""
    private var isOtpSent = false
    
    companion object {
        private const val SMS_PERMISSION_REQUEST = 100
    }
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySimpleAuthBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        setupClickListeners()
        setupUI()
    }
    
    private fun setupUI() {
        // Initially show phone number input
        showPhoneNumberInput()
    }
    
    private fun setupClickListeners() {
        binding.continueButton.setOnClickListener {
            handlePhoneNumberSubmission()
        }
        
        binding.resendOtpButton.setOnClickListener {
            sendOtp(phoneNumber)
        }
        
        binding.changeNumberButton.setOnClickListener {
            showPhoneNumberInput()
        }
    }
    
    private fun showPhoneNumberInput() {
        isOtpSent = false
        binding.phoneNumberLayout.visibility = View.VISIBLE
        binding.nameLayout.visibility = View.VISIBLE
        binding.otpLayout.visibility = View.GONE
        binding.otpActionsLayout.visibility = View.GONE
        binding.continueButton.text = "Send OTP"
        binding.titleText.text = "Welcome to WedPlan! 💍"
        binding.subtitleText.text = "Enter your details to get started"
    }
    
    private fun showOtpInput() {
        isOtpSent = true
        binding.phoneNumberLayout.visibility = View.GONE
        binding.nameLayout.visibility = View.GONE
        binding.otpLayout.visibility = View.VISIBLE
        binding.otpActionsLayout.visibility = View.VISIBLE
        binding.continueButton.text = "Verify & Continue"
        binding.titleText.text = "Verify Your Number"
        binding.subtitleText.text = "Enter the 6-digit code sent to $phoneNumber"
    }
    
    private fun handlePhoneNumberSubmission() {
        val name = binding.nameEditText.text.toString().trim()
        phoneNumber = binding.phoneEditText.text.toString().trim()
        
        if (name.isEmpty()) {
            binding.nameInputLayout.error = "Please enter your name"
            return
        }
        
        if (phoneNumber.isEmpty() || phoneNumber.length < 10) {
            binding.phoneInputLayout.error = "Please enter a valid phone number"
            return
        }
        
        // Clear errors
        binding.nameInputLayout.error = null
        binding.phoneInputLayout.error = null
        
        // Format phone number
        if (!phoneNumber.startsWith("+91")) {
            phoneNumber = "+91$phoneNumber"
        }
        
        // Navigate to OTP verification screen
        navigateToOtpVerification()
    }
    
    private fun navigateToOtpVerification() {
        // Generate OTP and send SMS
        generatedOtp = kotlin.random.Random.nextInt(100000, 999999).toString()
        
        try {
            if (checkSmsPermission()) {
                val smsManager = android.telephony.SmsManager.getDefault()
                val message = "Your WedPlan verification code is: $generatedOtp. Do not share this code with anyone."
                smsManager.sendTextMessage(phoneNumber, null, message, null, null)
                Toast.makeText(this, "OTP sent to $phoneNumber", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this, "Demo OTP: $generatedOtp (or use 123456)", Toast.LENGTH_LONG).show()
            }
        } catch (e: Exception) {
            Toast.makeText(this, "Demo OTP: $generatedOtp (or use 123456)", Toast.LENGTH_LONG).show()
        }
        
        // Navigate to OTP verification activity
        val intent = Intent(this, OtpVerificationActivity::class.java)
        intent.putExtra("otp", generatedOtp)
        intent.putExtra("phone", phoneNumber)
        intent.putExtra("name", binding.nameEditText.text.toString().trim())
        startActivity(intent)
    }
    
    private fun sendOtp(phoneNumber: String) {
        // Generate 6-digit OTP
        generatedOtp = Random.nextInt(100000, 999999).toString()
        
        try {
            if (checkSmsPermission()) {
                val smsManager = SmsManager.getDefault()
                val message = "Your WedPlan verification code is: $generatedOtp. Do not share this code with anyone."
                
                smsManager.sendTextMessage(phoneNumber, null, message, null, null)
                Toast.makeText(this, "OTP sent to $phoneNumber", Toast.LENGTH_SHORT).show()
            } else {
                // For demo purposes, show the OTP
                Toast.makeText(this, "Demo OTP: $generatedOtp (or use 123456)", Toast.LENGTH_LONG).show()
            }
            
            showOtpInput()
        } catch (e: Exception) {
            Toast.makeText(this, "Failed to send OTP. Demo OTP: $generatedOtp", Toast.LENGTH_LONG).show()
            showOtpInput()
        }
    }
    
    private fun checkSmsPermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.SEND_SMS
        ) == PackageManager.PERMISSION_GRANTED
    }
    
    private fun requestSmsPermission() {
        ActivityCompat.requestPermissions(
            this,
            arrayOf(Manifest.permission.SEND_SMS),
            SMS_PERMISSION_REQUEST
        )
    }
    
    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        
        when (requestCode) {
            SMS_PERMISSION_REQUEST -> {
                if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                    sendOtp(phoneNumber)
                } else {
                    Toast.makeText(this, "SMS permission denied. Using demo mode.", Toast.LENGTH_SHORT).show()
                    sendOtp(phoneNumber)
                }
            }
        }
    }
}
