package com.jgd.carapp.ui.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.jgd.carapp.data.VehicleSignalRepository

class DashboardViewModelFactory(
    private val repository: VehicleSignalRepository
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T =
        DashboardViewModel(repository) as T
}
