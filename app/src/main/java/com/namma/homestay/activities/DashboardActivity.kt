package com.namma.homestay.activities

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.namma.homestay.R
import com.namma.homestay.databinding.ActivityDashboardBinding
import com.namma.homestay.fragments.DailyMenuFragment
import com.namma.homestay.fragments.InquiryFragment
import com.namma.homestay.fragments.LocalGuideFragment
import com.namma.homestay.fragments.ProfileFragment
import com.namma.homestay.viewmodel.DashboardViewModel

class DashboardActivity : AppCompatActivity() {
    private lateinit var binding: ActivityDashboardBinding
    private lateinit var viewModel: DashboardViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDashboardBinding.inflate(layoutInflater)
        setContentView(binding.root)
        viewModel = ViewModelProvider(this)[DashboardViewModel::class.java]
        showFragment(ProfileFragment(), "My Home Profile")
        setupDashboardCards()
        setupDemoDataButton()

        binding.bottomNavigation.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_profile -> showFragment(ProfileFragment(), "My Home Profile")
                R.id.nav_menu -> showFragment(DailyMenuFragment(), "Daily Menu")
                R.id.nav_inquiry -> showFragment(InquiryFragment(), "Inquiry Box")
                R.id.nav_guide -> showFragment(LocalGuideFragment(), "Local Guide")
            }
            true
        }
    }

    private fun setupDashboardCards() {
        binding.profileCard.setOnClickListener { binding.bottomNavigation.selectedItemId = R.id.nav_profile }
        binding.menuCard.setOnClickListener { binding.bottomNavigation.selectedItemId = R.id.nav_menu }
        binding.inquiryCard.setOnClickListener { binding.bottomNavigation.selectedItemId = R.id.nav_inquiry }
        binding.guideCard.setOnClickListener { binding.bottomNavigation.selectedItemId = R.id.nav_guide }
    }

    private fun setupDemoDataButton() {
        binding.demoDataButton.setOnClickListener {
            binding.demoDataButton.isEnabled = false
            viewModel.addDemoData { success, _, error ->
                binding.demoDataButton.isEnabled = true
                Toast.makeText(
                    this,
                    if (success) "Demo data added" else error ?: "Could not add demo data",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    private fun showFragment(fragment: Fragment, title: String) {
        binding.toolbar.title = title
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragmentContainer, fragment)
            .commit()
    }
}
