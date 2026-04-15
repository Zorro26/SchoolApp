package com.example.panhalavalley.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.panhalavalley.models.User
import com.example.panhalavalley.repository.AuthRepository
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.launch

class AuthViewModel : ViewModel() {
    private val repository = AuthRepository()

    private val _loginStatus = MutableLiveData<com.example.panhalavalley.utils.Result<User?>>()
    val loginStatus: LiveData<com.example.panhalavalley.utils.Result<User?>> = _loginStatus

    private val _currentUser = MutableLiveData<User?>()
    val currentUser: LiveData<User?> = _currentUser

    fun login(email: String, password: String) {
        viewModelScope.launch {
            val result = repository.login(email, password)
            _loginStatus.value = result
        }
    }

    fun checkUserSession() {
        val firebaseUser = FirebaseAuth.getInstance().currentUser
        if (firebaseUser != null) {
            viewModelScope.launch {
                val user = repository.getUserDetails(firebaseUser.uid)
                _currentUser.value = user
            }
        } else {
            _currentUser.value = null
        }
    }

    fun logout() {
        repository.logout()
        _currentUser.value = null
    }
}
