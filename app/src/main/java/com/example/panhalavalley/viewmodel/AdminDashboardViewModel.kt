package com.example.panhalavalley.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.panhalavalley.models.AdminStats
import com.example.panhalavalley.repository.AdminRepository
import kotlinx.coroutines.launch

class AdminDashboardViewModel : ViewModel() {
    private val repository = AdminRepository()

    private val _stats = MutableLiveData<AdminStats>()
    val stats: LiveData<AdminStats> = _stats

    fun fetchStats() {
        viewModelScope.launch {
            val dashboardStats = repository.getDashboardStats()
            _stats.postValue(dashboardStats)
        }
    }
}
