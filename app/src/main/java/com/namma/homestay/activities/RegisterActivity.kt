package com.namma.homestay.activities

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import com.namma.homestay.databinding.ActivityRegisterBinding
import com.namma.homestay.viewmodel.AuthViewModel

class RegisterActivity : AppCompatActivity() {
    private lateinit var binding: ActivityRegisterBinding
    private lateinit var viewModel: AuthViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)
        viewModel = ViewModelProvider(this)[AuthViewModel::class.java]
        binding.registerButton.setOnClickListener { register() }
    }

    private fun register() {
        val name = binding.nameInput.text.toString().trim()
        val email = binding.emailInput.text.toString().trim()
        val password = binding.passwordInput.text.toString().trim()
        if (name.isBlank() || email.isBlank() || password.length < 6) {
            toast("Fill all fields. Password must be 6 characters.")
            return
        }
        viewModel.register(name, email, password) { success, _, error ->
            if (success) {
                toast("Account created")
                startActivity(Intent(this, DashboardActivity::class.java))
                finish()
            } else {
                toast(error ?: "Registration failed")
            }
        }
    }

    private fun toast(message: String) = Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
}
