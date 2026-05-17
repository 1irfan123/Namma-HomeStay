package com.namma.homestay.viewmodel

import androidx.lifecycle.ViewModel
import com.google.firebase.auth.PhoneAuthCredential
import com.namma.homestay.repository.FirebaseRepository
import com.namma.homestay.utils.ResultCallback

class AuthViewModel : ViewModel() {
    private val repository = FirebaseRepository()

    fun isLoggedIn() = repository.isLoggedIn()

    fun login(email: String, password: String, callback: ResultCallback<Unit>) {
        repository.loginWithEmail(email, password, callback)
    }

    fun register(name: String, email: String, password: String, callback: ResultCallback<Unit>) {
        repository.registerWithEmail(name, email, password, callback)
    }

    fun loginWithPhoneCredential(credential: PhoneAuthCredential, callback: ResultCallback<Unit>) {
        repository.loginWithPhoneCredential(credential, callback)
    }
}
