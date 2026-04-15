package com.example.panhalavalley.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.panhalavalley.models.User
import com.example.panhalavalley.repository.AdminRepository
import kotlinx.coroutines.launch

class AdminViewModel : ViewModel() {
    private val repository = AdminRepository()

    private val _userCreationStatus = MutableLiveData<com.example.panhalavalley.utils.Result<Unit>?>()
    val userCreationStatus: LiveData<com.example.panhalavalley.utils.Result<Unit>?> = _userCreationStatus

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    /**
     * Registers a new student or faculty member.
     */
    fun registerUser(user: User, password: String) {
        _isLoading.value = true
        viewModelScope.launch {
            val result = repository.createNewUser(user, password)
            _userCreationStatus.postValue(result)
            _isLoading.postValue(false)
        }
    }

    fun resetStatus() {
        _userCreationStatus.value = null
    }
}
