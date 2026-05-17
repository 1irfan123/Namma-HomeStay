package com.namma.homestay.fragments

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.bumptech.glide.Glide
import com.github.dhaval2404.imagepicker.ImagePicker
import com.namma.homestay.R
import com.namma.homestay.data.HomeStayProfile
import com.namma.homestay.databinding.FragmentProfileBinding
import com.namma.homestay.utils.LocalImageStore
import com.namma.homestay.viewmodel.ProfileViewModel

class ProfileFragment : Fragment() {
    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!
    private lateinit var viewModel: ProfileViewModel
    private var selectedType = ""
    private var roomUrl = ""
    private var bathroomUrl = ""
    private var farmUrl = ""

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        viewModel = ViewModelProvider(this)[ProfileViewModel::class.java]
        viewModel.startListening()
        observeProfile()

        binding.pickRoomButton.setOnClickListener { pickImage("rooms") }
        binding.pickBathroomButton.setOnClickListener { pickImage("bathrooms") }
        binding.pickFarmButton.setOnClickListener { pickImage("farms") }
        binding.saveProfileButton.setOnClickListener { saveProfile() }
    }

    private fun observeProfile() {
        viewModel.profile.observe(viewLifecycleOwner) { profile ->
            profile ?: return@observe
            roomUrl = profile.roomPhotoUrl
            bathroomUrl = profile.bathroomPhotoUrl
            farmUrl = profile.farmPhotoUrl
            binding.nameInput.setText(profile.name)
            binding.locationInput.setText(profile.location)
            binding.rateInput.setText(if (profile.dailyRate == 0.0) "" else profile.dailyRate.toString())
            binding.facilitiesInput.setText(profile.facilities)
            binding.cleanRoomsCheck.isChecked = profile.cleanRooms
            binding.hygienicFoodCheck.isChecked = profile.hygienicFood
            binding.safeWaterCheck.isChecked = profile.safeDrinkingWater
            binding.parkingCheck.isChecked = profile.parkingAvailable
            binding.familyCheck.isChecked = profile.familyFriendly
            loadImage(roomUrl, binding.roomImage)
            loadImage(bathroomUrl, binding.bathroomImage)
            loadImage(farmUrl, binding.farmImage)
        }
    }

    private fun pickImage(type: String) {
        selectedType = type
        ImagePicker.with(this)
            .crop()
            .compress(1024)
            .maxResultSize(1080, 1080)
            .start()
    }

    @Deprecated("ImagePicker uses the legacy callback for broad Android Studio compatibility")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (resultCode == Activity.RESULT_OK) {
            val uri = data?.data ?: return
            uploadSelectedImage(uri)
        }
    }

    private fun uploadSelectedImage(uri: Uri) {
        val localUrl = LocalImageStore.saveImage(requireContext(), uri, selectedType)
        when (selectedType) {
            "rooms" -> {
                roomUrl = localUrl
                loadImage(localUrl, binding.roomImage)
            }
            "bathrooms" -> {
                bathroomUrl = localUrl
                loadImage(localUrl, binding.bathroomImage)
            }
            "farms" -> {
                farmUrl = localUrl
                loadImage(localUrl, binding.farmImage)
            }
        }
        toast("Image saved on this phone")
    }

    private fun saveProfile() {
        val name = binding.nameInput.text.toString().trim()
        val location = binding.locationInput.text.toString().trim()
        val rate = binding.rateInput.text.toString().toDoubleOrNull() ?: 0.0
        if (name.isBlank() || location.isBlank() || rate <= 0.0) {
            toast("Enter name, location and room rate")
            return
        }

        val profile = HomeStayProfile(
            name = name,
            location = location,
            dailyRate = rate,
            facilities = binding.facilitiesInput.text.toString().trim(),
            roomPhotoUrl = roomUrl,
            bathroomPhotoUrl = bathroomUrl,
            farmPhotoUrl = farmUrl,
            cleanRooms = binding.cleanRoomsCheck.isChecked,
            hygienicFood = binding.hygienicFoodCheck.isChecked,
            safeDrinkingWater = binding.safeWaterCheck.isChecked,
            parkingAvailable = binding.parkingCheck.isChecked,
            familyFriendly = binding.familyCheck.isChecked
        )
        viewModel.saveProfile(profile) { success, _, error ->
            toast(if (success) "Profile saved" else error ?: "Save failed")
        }
    }

    private fun loadImage(url: String, imageView: android.widget.ImageView) {
        if (url.isNotBlank()) Glide.with(this).load(url).placeholder(R.drawable.ic_profile).into(imageView)
    }

    private fun toast(message: String) = Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
