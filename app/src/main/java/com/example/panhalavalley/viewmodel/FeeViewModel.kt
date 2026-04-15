package com.example.panhalavalley.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.panhalavalley.models.Fee
import com.example.panhalavalley.models.User
import com.example.panhalavalley.repository.FeeRepository
import kotlinx.coroutines.launch

class FeeViewModel : ViewModel() {
    private val repository = FeeRepository()

    private val _studentFee = MutableLiveData<Fee?>()
    val studentFee: LiveData<Fee?> = _studentFee

    private val _searchResults = MutableLiveData<List<User>>()
    val searchResults: LiveData<List<User>> = _searchResults

    private val _updateStatus = MutableLiveData<com.example.panhalavalley.utils.Result<Unit>?>()
    val updateStatus: LiveData<com.example.panhalavalley.utils.Result<Unit>?> = _updateStatus

    fun fetchStudentFee(studentId: String) {
        viewModelScope.launch {
            val fee = repository.getStudentFee(studentId)
            _studentFee.postValue(fee)
        }
    }

    fun searchStudents(query: String) {
        viewModelScope.launch {
            val results = repository.searchStudentByName(query)
            _searchResults.postValue(results)
        }
    }

    fun updateFee(student: User, total: Double, paid: Double) {
        val pending = total - paid
        val fee = Fee(
            studentId = student.uid,
            studentName = student.name,
            totalFees = total,
            paidFees = paid,
            pendingFees = if (pending > 0) pending else 0.0,
            lastUpdated = System.currentTimeMillis()
        )

        viewModelScope.launch {
            val result = repository.updateFee(fee)
            _updateStatus.postValue(result)
            _studentFee.postValue(fee)
        }
    }

    fun resetStatus() {
        _updateStatus.value = null
    }
}
