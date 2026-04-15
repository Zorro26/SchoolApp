package com.example.panhalavalley.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.panhalavalley.models.Result
import com.example.panhalavalley.models.User
import com.example.panhalavalley.repository.ResultRepository
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class ResultViewModel : ViewModel() {
    private val repository = ResultRepository()

    private val _students = MutableLiveData<List<User>>()
    val students: LiveData<List<User>> = _students

    private val _results = MutableLiveData<List<Result>>()
    val results: LiveData<List<Result>> = _results

    private val _submitStatus = MutableLiveData<com.example.panhalavalley.utils.Result<Unit>?>()
    val submitStatus: LiveData<com.example.panhalavalley.utils.Result<Unit>?> = _submitStatus

    fun fetchStudents(classId: String) {
        viewModelScope.launch {
            val list = repository.getStudentsByClass(classId)
            _students.postValue(list)
        }
    }

    fun submitResults(
        subject: String,
        totalMarks: Int,
        marksMap: Map<String, Int>,
        students: List<User>
    ) {
        val currentDate = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        val resultList = students.map { student ->
            Result(
                studentId = student.uid,
                studentName = student.name,
                subject = subject,
                marksObtained = marksMap[student.uid] ?: 0,
                totalMarks = totalMarks,
                date = currentDate
            )
        }

        viewModelScope.launch {
            val status = repository.submitResultsBatch(resultList)
            _submitStatus.postValue(status)
        }
    }

    fun fetchStudentResults(studentId: String) {
        viewModelScope.launch {
            val list = repository.getStudentResults(studentId)
            _results.postValue(list)
        }
    }

    fun resetStatus() {
        _submitStatus.value = null
    }
}
