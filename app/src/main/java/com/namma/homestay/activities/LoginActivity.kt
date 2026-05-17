package com.namma.homestay.activities

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import com.google.firebase.FirebaseException
import com.google.firebase.auth.PhoneAuthCredential
import com.google.firebase.auth.PhoneAuthOptions
import com.google.firebase.auth.PhoneAuthProvider
import com.namma.homestay.databinding.ActivityLoginBinding
import com.namma.homestay.viewmodel.AuthViewModel
import java.util.concurrent.TimeUnit

class LoginActivity : AppCompatActivity() {
    private lateinit var binding: ActivityLoginBinding
    private lateinit var viewModel: AuthViewModel
    private var verificationId: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)
        viewModel = ViewModelProvider(this)[AuthViewModel::class.java]

        binding.loginButton.setOnClickListener { loginWithEmail() }
        binding.sendOtpButton.setOnClickListener { sendOtp() }
        binding.verifyOtpButton.setOnClickListener { verifyOtp() }
        binding.registerLink.setOnClickListener { startActivity(Intent(this, RegisterActivity::class.java)) }
    }

    private fun loginWithEmail() {
        val email = binding.emailInput.text.toString().trim()
        val password = binding.passwordInput.text.toString().trim()
        if (email.isBlank() || password.length < 6) {
            toast("Enter email and 6 character password")
            return
        }
        viewModel.login(email, password) { success, _, error ->
            if (success) openDashboard() else toast(error ?: "Login failed")
        }
    }

    private fun sendOtp() {
        val phone = binding.phoneInput.text.toString().trim()
        if (phone.length < 10) {
            toast("Enter phone number with country code")
            return
        }
        val callbacks = object : PhoneAuthProvider.OnVerificationStateChangedCallbacks() {
            override fun onVerificationCompleted(credential: PhoneAuthCredential) {
                signInWithPhoneCredential(credential)
            }

            override fun onVerificationFailed(e: FirebaseException) {
                toast(e.message ?: "OTP failed")
            }

            override fun onCodeSent(id: String, token: PhoneAuthProvider.ForceResendingToken) {
                verificationId = id
                toast("OTP sent")
            }
        }
        val options = PhoneAuthOptions.newBuilder()
            .setPhoneNumber(phone)
            .setTimeout(60L, TimeUnit.SECONDS)
            .setActivity(this)
            .setCallbacks(callbacks)
            .build()
        PhoneAuthProvider.verifyPhoneNumber(options)
    }

    private fun verifyOtp() {
        val otp = binding.otpInput.text.toString().trim()
        val id = verificationId
        if (id == null || otp.length < 6) {
            toast("Enter valid OTP")
            return
        }
        signInWithPhoneCredential(PhoneAuthProvider.getCredential(id, otp))
    }

    private fun signInWithPhoneCredential(credential: PhoneAuthCredential) {
        viewModel.loginWithPhoneCredential(credential) { success, _, error ->
            if (success) openDashboard() else toast(error ?: "Phone login failed")
        }
    }

    private fun openDashboard() {
        startActivity(Intent(this, DashboardActivity::class.java))
        finish()
    }

    private fun toast(message: String) = Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
}
