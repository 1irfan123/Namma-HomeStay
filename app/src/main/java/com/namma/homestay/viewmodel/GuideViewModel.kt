package com.namma.homestay.viewmodel

import android.net.Uri
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.google.firebase.firestore.ListenerRegistration
import com.namma.homestay.data.LocalGuide
import com.namma.homestay.repository.FirebaseRepository
import com.namma.homestay.utils.ResultCallback

class GuideViewModel : ViewModel() {
    private val repository = FirebaseRepository()
    private var listener: ListenerRegistration? = null
    private val _guides = MutableLiveData<List<LocalGuide>>()
    val guides: LiveData<List<LocalGuide>> = _guides

    fun startListening() {
        listener = repository.listenGuides { _guides.value = it }
    }

    fun uploadImage(uri: Uri, callback: ResultCallback<String>) {
        repository.uploadImage("local_guides", uri, callback)
    }

    fun addGuide(guide: LocalGuide, callback: ResultCallback<Unit>) {
        repository.addGuide(guide, callback)
    }

    override fun onCleared() {
        listener?.remove()
    }
}
