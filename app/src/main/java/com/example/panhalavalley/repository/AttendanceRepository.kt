package com.example.panhalavalley.repository

import com.example.panhalavalley.models.Attendance
import com.example.panhalavalley.models.User
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class AttendanceRepository {
    private val db = FirebaseFirestore.getInstance()

    // --- Faculty Methods ---

    /**
     * Fetch all students belonging to a specific class.
     */
    suspend fun getStudentsByClass(classId: String): List<User> {
        return try {
            val snapshot = db.collection("users")
                .whereEqualTo("role", "Student")
                .whereEqualTo("classId", classId)
                .get()
                .await()
            snapshot.toObjects(User::class.java)
        } catch (e: Exception) {
            emptyList()
        }
    }

    /**
     * Submit attendance for a whole class using a Batch write for efficiency.
     */
    suspend fun submitAttendanceBatch(records: List<Attendance>): com.example.panhalavalley.utils.Result<Unit> {
        return try {
            val batch = db.batch()
            records.forEach { record ->
                // Unique document ID: classId_date_studentId
                val docId = "${record.classId}_${record.date}_${record.studentId}"
                val docRef = db.collection("attendance").document(docId)
                batch.set(docRef, record)
            }
            batch.commit().await()
            com.example.panhalavalley.utils.Result.success(Unit)
        } catch (e: Exception) {
            com.example.panhalavalley.utils.Result.failure(e)
        }
    }

    // --- Student Methods ---

    /**
     * Fetch all attendance records for a specific student to calculate stats.
     */
    suspend fun getStudentAttendance(studentId: String): List<Attendance> {
        return try {
            val snapshot = db.collection("attendance")
                .whereEqualTo("studentId", studentId)
                .get()
                .await()
            snapshot.toObjects(Attendance::class.java)
        } catch (e: Exception) {
            emptyList()
        }
    }
}
