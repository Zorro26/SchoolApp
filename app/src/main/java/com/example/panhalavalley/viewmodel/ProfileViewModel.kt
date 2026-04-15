package com.example.panhalavalley.viewmodel

import android.net.Uri
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.panhalavalley.repository.ProfileRepository
import kotlinx.coroutines.launch

class ProfileViewModel : ViewModel() {
    private val repository = ProfileRepository()

    private val _uploadStatus = MutableLiveData<com.example.panhalavalley.utils.Result<String>?>()
    val uploadStatus: LiveData<com.example.panhalavalley.utils.Result<String>?> = _uploadStatus

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    fun uploadProfileImage(uid: String, imageUri: Uri) {
        _isLoading.value = true
        viewModelScope.launch {
            val result = repository.uploadProfileImage(uid, imageUri)
            _uploadStatus.postValue(result)
            _isLoading.postValue(false)
        }
    }

    fun resetStatus() {
        _uploadStatus.value = null
    }
}
