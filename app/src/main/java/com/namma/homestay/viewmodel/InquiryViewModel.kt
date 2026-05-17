package com.namma.homestay.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.google.firebase.firestore.ListenerRegistration
import com.namma.homestay.data.Inquiry
import com.namma.homestay.repository.FirebaseRepository
import com.namma.homestay.utils.ResultCallback

class InquiryViewModel : ViewModel() {
    private val repository = FirebaseRepository()
    private var listener: ListenerRegistration? = null
    private val _inquiries = MutableLiveData<List<Inquiry>>()
    val inquiries: LiveData<List<Inquiry>> = _inquiries

    fun startListening() {
        listener = repository.listenInquiries { _inquiries.value = it }
    }

    fun addInquiry(inquiry: Inquiry, callback: ResultCallback<Unit>) {
        repository.addInquiry(inquiry, callback)
    }

    override fun onCleared() {
        listener?.remove()
    }
}
