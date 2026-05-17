package com.namma.homestay.fragments

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.namma.homestay.activities.AddGuideActivity
import com.namma.homestay.adapters.GuideAdapter
import com.namma.homestay.data.LocalGuide
import com.namma.homestay.databinding.FragmentLocalGuideBinding
import com.namma.homestay.viewmodel.GuideViewModel

class LocalGuideFragment : Fragment() {
    private var _binding: FragmentLocalGuideBinding? = null
    private val binding get() = _binding!!
    private lateinit var viewModel: GuideViewModel
    private val adapter = GuideAdapter { showPlaceDetails(it) }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentLocalGuideBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        viewModel = ViewModelProvider(this)[GuideViewModel::class.java]
        binding.guideRecycler.layoutManager = LinearLayoutManager(requireContext())
        binding.guideRecycler.adapter = adapter
        viewModel.startListening()
        viewModel.guides.observe(viewLifecycleOwner) {
            binding.guideCountText.text = "${it.size} places nearby. Swipe up/down to scroll."
            adapter.submitList(it)
        }
        binding.addGuideFab.setOnClickListener {
            startActivity(Intent(requireContext(), AddGuideActivity::class.java))
        }
    }

    private fun showPlaceDetails(place: LocalGuide) {
        AlertDialog.Builder(requireContext())
            .setTitle(place.placeName)
            .setMessage("${place.category}\n${place.distance}\n\n${place.description}")
            .setPositiveButton("OK", null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
