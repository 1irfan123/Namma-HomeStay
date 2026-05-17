package com.namma.homestay.viewmodel

import androidx.lifecycle.ViewModel
import com.namma.homestay.repository.FirebaseRepository
import com.namma.homestay.utils.ResultCallback

class DashboardViewModel : ViewModel() {
    private val repository = FirebaseRepository()

    fun addDemoData(callback: ResultCallback<Unit>) {
        repository.addDemoData(callback)
    }
}
