package com.example.panhalavalley.repository

import com.example.panhalavalley.models.Result
import com.example.panhalavalley.models.User
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class ResultRepository {
    private val db = FirebaseFirestore.getInstance()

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

    suspend fun submitResultsBatch(results: List<Result>): com.example.panhalavalley.utils.Result<Unit> {
        return try {
            val batch = db.batch()
            results.forEach { result ->
                val docId = "${result.studentId}_${result.subject}_${result.date}"
                val docRef = db.collection("results").document(docId)
                batch.set(docRef, result)
            }
            batch.commit().await()
            com.example.panhalavalley.utils.Result.success(Unit)
        } catch (e: Exception) {
            com.example.panhalavalley.utils.Result.failure(e)
        }
    }

    suspend fun getStudentResults(studentId: String): List<Result> {
        return try {
            val snapshot = db.collection("results")
                .whereEqualTo("studentId", studentId)
                .get()
                .await()
            snapshot.toObjects(Result::class.java)
        } catch (e: Exception) {
            emptyList()
        }
    }
}
