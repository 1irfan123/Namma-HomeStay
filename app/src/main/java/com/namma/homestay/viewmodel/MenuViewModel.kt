package com.namma.homestay.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.google.firebase.firestore.ListenerRegistration
import com.namma.homestay.data.Menu
import com.namma.homestay.repository.FirebaseRepository
import com.namma.homestay.utils.AiHelper
import com.namma.homestay.utils.ResultCallback

class MenuViewModel : ViewModel() {
    private val repository = FirebaseRepository()
    private var listener: ListenerRegistration? = null
    private val _menu = MutableLiveData<Menu?>()
    val menu: LiveData<Menu?> = _menu

    fun startListening() {
        listener = repository.listenMenu { _menu.value = it }
    }

    fun generateDescription(breakfast: String, lunch: String, dinner: String, special: String): String {
        return AiHelper.buildMenuDescription(breakfast, lunch, dinner, special)
    }

    fun translate(text: String): String = AiHelper.translateKannadaEnglish(text)

    fun saveMenu(menu: Menu, callback: ResultCallback<Unit>) {
        repository.saveMenu(menu, callback)
    }

    override fun onCleared() {
        listener?.remove()
    }
}
