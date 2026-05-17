package com.namma.homestay.viewmodel

import android.net.Uri
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.google.firebase.firestore.ListenerRegistration
import com.namma.homestay.data.HomeStayProfile
import com.namma.homestay.repository.FirebaseRepository
import com.namma.homestay.utils.ResultCallback

class ProfileViewModel : ViewModel() {
    private val repository = FirebaseRepository()
    private var listener: ListenerRegistration? = null
    private val _profile = MutableLiveData<HomeStayProfile?>()
    val profile: LiveData<HomeStayProfile?> = _profile

    fun startListening() {
        listener = repository.listenHomeStayProfile { _profile.value = it }
    }

    fun uploadImage(folder: String, uri: Uri, callback: ResultCallback<String>) {
        repository.uploadImage(folder, uri, callback)
    }

    fun saveProfile(profile: HomeStayProfile, callback: ResultCallback<Unit>) {
        repository.saveHomeStayProfile(profile, callback)
    }

    override fun onCleared() {
        listener?.remove()
    }
}
