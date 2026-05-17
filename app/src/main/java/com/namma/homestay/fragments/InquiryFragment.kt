package com.namma.homestay.fragments

import android.app.AlertDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.namma.homestay.adapters.InquiryAdapter
import com.namma.homestay.data.Inquiry
import com.namma.homestay.databinding.FragmentInquiryBinding
import com.namma.homestay.viewmodel.InquiryViewModel

class InquiryFragment : Fragment() {
    private var _binding: FragmentInquiryBinding? = null
    private val binding get() = _binding!!
    private lateinit var viewModel: InquiryViewModel
    private val adapter = InquiryAdapter()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentInquiryBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        viewModel = ViewModelProvider(this)[InquiryViewModel::class.java]
        binding.inquiryRecycler.layoutManager = LinearLayoutManager(requireContext())
        binding.inquiryRecycler.adapter = adapter
        viewModel.startListening()
        viewModel.inquiries.observe(viewLifecycleOwner) { adapter.submitList(it) }
        binding.addInquiryFab.setOnClickListener { showAddInquiryDialog() }
    }

    private fun showAddInquiryDialog() {
        val box = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(40, 10, 40, 0)
        }
        val nameInput = EditText(requireContext()).apply { hint = "Traveler name" }
        val phoneInput = EditText(requireContext()).apply { hint = "Phone number" }
        val messageInput = EditText(requireContext()).apply { hint = "Message" }
        box.addView(nameInput)
        box.addView(phoneInput)
        box.addView(messageInput)

        AlertDialog.Builder(requireContext())
            .setTitle("Add Inquiry")
            .setView(box)
            .setPositiveButton("Save") { _, _ ->
                val inquiry = Inquiry(
                    travelerName = nameInput.text.toString().trim(),
                    phone = phoneInput.text.toString().trim(),
                    message = messageInput.text.toString().trim()
                )
                if (inquiry.travelerName.isBlank() || inquiry.phone.isBlank()) {
                    toast("Name and phone are required")
                } else {
                    viewModel.addInquiry(inquiry) { success, _, error ->
                        toast(if (success) "Inquiry added" else error ?: "Could not add inquiry")
                    }
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun toast(message: String) = Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
