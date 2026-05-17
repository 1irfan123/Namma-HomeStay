package com.namma.homestay.fragments

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.speech.RecognizerIntent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.namma.homestay.data.Menu
import com.namma.homestay.databinding.FragmentDailyMenuBinding
import com.namma.homestay.viewmodel.MenuViewModel
import java.util.Locale

class DailyMenuFragment : Fragment() {
    private var _binding: FragmentDailyMenuBinding? = null
    private val binding get() = _binding!!
    private lateinit var viewModel: MenuViewModel

    private val speechLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val spoken = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull().orEmpty()
            binding.specialInput.setText(spoken)
        }
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentDailyMenuBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        viewModel = ViewModelProvider(this)[MenuViewModel::class.java]
        viewModel.startListening()
        observeMenu()
        setupDishChips()

        binding.voiceButton.setOnClickListener { startVoiceInput() }
        binding.aiButton.setOnClickListener { generateDescription() }
        binding.translateButton.setOnClickListener {
            binding.descriptionText.text = viewModel.translate(binding.descriptionText.text.toString())
        }
        binding.saveMenuButton.setOnClickListener { saveMenu() }
    }

    private fun observeMenu() {
        viewModel.menu.observe(viewLifecycleOwner) { menu ->
            menu ?: return@observe
            binding.breakfastInput.setText(menu.breakfast)
            binding.lunchInput.setText(menu.lunch)
            binding.dinnerInput.setText(menu.dinner)
            binding.specialInput.setText(menu.specialDish)
            binding.priceInput.setText(if (menu.price == 0.0) "" else menu.price.toString())
            binding.descriptionText.text = menu.aiDescription
        }
    }

    private fun setupDishChips() {
        binding.chipAkki.setOnClickListener { binding.breakfastInput.setText("Akki Rotti") }
        binding.chipBamboo.setOnClickListener { binding.lunchInput.setText("Bamboo Shoot Curry") }
        binding.chipNeer.setOnClickListener { binding.breakfastInput.setText("Neer Dosa") }
        binding.chipFish.setOnClickListener { binding.dinnerInput.setText("Fish Curry") }
    }

    private fun startVoiceInput() {
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault())
            putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak today's special dish")
        }
        speechLauncher.launch(intent)
    }

    private fun generateDescription() {
        binding.descriptionText.text = viewModel.generateDescription(
            binding.breakfastInput.text.toString(),
            binding.lunchInput.text.toString(),
            binding.dinnerInput.text.toString(),
            binding.specialInput.text.toString()
        )
    }

    private fun saveMenu() {
        val price = binding.priceInput.text.toString().toDoubleOrNull() ?: 0.0
        if (price <= 0.0) {
            toast("Enter menu price")
            return
        }
        val menu = Menu(
            breakfast = binding.breakfastInput.text.toString().trim(),
            lunch = binding.lunchInput.text.toString().trim(),
            dinner = binding.dinnerInput.text.toString().trim(),
            specialDish = binding.specialInput.text.toString().trim(),
            price = price,
            aiDescription = binding.descriptionText.text.toString()
        )
        viewModel.saveMenu(menu) { success, _, error ->
            toast(if (success) "Menu saved" else error ?: "Save failed")
        }
    }

    private fun toast(message: String) = Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
