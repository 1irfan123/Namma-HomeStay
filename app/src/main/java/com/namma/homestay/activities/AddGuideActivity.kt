package com.namma.homestay.activities

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import com.bumptech.glide.Glide
import com.github.dhaval2404.imagepicker.ImagePicker
import com.namma.homestay.data.LocalGuide
import com.namma.homestay.databinding.ActivityAddGuideBinding
import com.namma.homestay.utils.LocalImageStore
import com.namma.homestay.viewmodel.GuideViewModel

class AddGuideActivity : AppCompatActivity() {
    private lateinit var binding: ActivityAddGuideBinding
    private lateinit var viewModel: GuideViewModel
    private var imageUrl = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddGuideBinding.inflate(layoutInflater)
        setContentView(binding.root)
        viewModel = ViewModelProvider(this)[GuideViewModel::class.java]

        binding.pickImageButton.setOnClickListener {
            ImagePicker.with(this)
                .crop()
                .compress(1024)
                .maxResultSize(1080, 1080)
                .start()
        }
        binding.saveGuideButton.setOnClickListener { saveGuide() }
    }

    @Deprecated("ImagePicker uses the legacy callback for broad Android Studio compatibility")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (resultCode == Activity.RESULT_OK) {
            val uri: Uri = data?.data ?: return
            imageUrl = LocalImageStore.saveImage(this, uri, "local_guides")
            Glide.with(this).load(imageUrl).into(binding.placeImage)
            toast("Image saved on this phone")
        }
    }

    private fun saveGuide() {
        val guide = LocalGuide(
            placeName = binding.placeNameInput.text.toString().trim(),
            category = binding.categoryInput.text.toString().trim(),
            description = binding.descriptionInput.text.toString().trim(),
            distance = binding.distanceInput.text.toString().trim(),
            imageUrl = imageUrl
        )
        if (guide.placeName.isBlank() || guide.category.isBlank() || guide.distance.isBlank()) {
            toast("Place name, category and distance are required")
            return
        }
        viewModel.addGuide(guide) { success, _, error ->
            if (success) {
                toast("Place saved")
                finish()
            } else {
                toast(error ?: "Save failed")
            }
        }
    }

    private fun toast(message: String) = Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
}
