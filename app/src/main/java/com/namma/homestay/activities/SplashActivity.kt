package com.namma.homestay.activities

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import com.namma.homestay.databinding.ActivitySplashBinding
import com.namma.homestay.viewmodel.AuthViewModel

class SplashActivity : AppCompatActivity() {
    private lateinit var binding: ActivitySplashBinding
    private lateinit var viewModel: AuthViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySplashBinding.inflate(layoutInflater)
        setContentView(binding.root)
        viewModel = ViewModelProvider(this)[AuthViewModel::class.java]

        Handler(Looper.getMainLooper()).postDelayed({
            val next = if (viewModel.isLoggedIn()) DashboardActivity::class.java else LoginActivity::class.java
            startActivity(Intent(this, next))
            finish()
        }, 1200)
    }
}
