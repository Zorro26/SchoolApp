package com.example.panhalavalley.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.panhalavalley.models.Attendance
import com.example.panhalavalley.models.User
import com.example.panhalavalley.repository.AttendanceRepository
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class AttendanceViewModel : ViewModel() {
    private val repository = AttendanceRepository()

    // --- Faculty Observables ---
    private val _students = MutableLiveData<List<User>>()
    val students: LiveData<List<User>> = _students

    private val _submitStatus = MutableLiveData<com.example.panhalavalley.utils.Result<Unit>>()
    val submitStatus: LiveData<com.example.panhalavalley.utils.Result<Unit>> = _submitStatus

    // --- Student Observables ---
    private val _attendanceRecords = MutableLiveData<List<Attendance>>()
    val attendanceRecords: LiveData<List<Attendance>> = _attendanceRecords

    private val _attendanceStats = MutableLiveData<Map<String, Int>>()
    val attendanceStats: LiveData<Map<String, Int>> = _attendanceStats

    /**
     * Fetch students for a specific class to mark attendance.
     */
    fun fetchStudents(classId: String) {
        viewModelScope.launch {
            val list = repository.getStudentsByClass(classId)
            _students.postValue(list)
        }
    }

    /**
     * Submit attendance for the selected students.
     * All students are passed, but only those in 'absentIds' are marked "Absent".
     */
    fun submitAttendance(allStudents: List<User>, absentIds: Set<String>, classId: String) {
        val date = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        val records = allStudents.map { student ->
            Attendance(
                studentId = student.uid,
                studentName = student.name,
                classId = classId,
                date = date,
                status = if (absentIds.contains(student.uid)) "Absent" else "Present"
            )
        }

        viewModelScope.launch {
            val result = repository.submitAttendanceBatch(records)
            _submitStatus.postValue(result)
        }
    }

    /**
     * Fetch attendance for a specific student and calculate stats.
     */
    fun fetchStudentAttendance(studentId: String) {
        viewModelScope.launch {
            val records = repository.getStudentAttendance(studentId)
            _attendanceRecords.postValue(records)

            val total = records.size
            val absent = records.count { it.status == "Absent" }
            val present = records.count { it.status == "Present" }
            
            _attendanceStats.postValue(mapOf(
                "total" to total,
                "absent" to absent,
                "present" to present
            ))
        }
    }
}
