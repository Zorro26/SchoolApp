package com.example.panhalavalley.repository

import com.example.panhalavalley.models.Fee
import com.example.panhalavalley.models.User
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class FeeRepository {
    private val db = FirebaseFirestore.getInstance()

    suspend fun getStudentFee(studentId: String): Fee? {
        return try {
            val doc = db.collection("fees").document(studentId).get().await()
            if (doc.exists()) {
                doc.toObject(Fee::class.java)
            } else {
                null
            }
        } catch (e: Exception) {
            null
        }
    }

    suspend fun updateFee(fee: Fee): com.example.panhalavalley.utils.Result<Unit> {
        return try {
            db.collection("fees").document(fee.studentId).set(fee).await()
            com.example.panhalavalley.utils.Result.success(Unit)
        } catch (e: Exception) {
            com.example.panhalavalley.utils.Result.failure(e)
        }
    }

    suspend fun searchStudentByName(name: String): List<User> {
        return try {
            val snapshot = db.collection("users")
                .whereEqualTo("role", "Student")
                .whereGreaterThanOrEqualTo("name", name)
                .whereLessThanOrEqualTo("name", name + "\uf8ff")
                .get()
                .await()
            snapshot.toObjects(User::class.java)
        } catch (e: Exception) {
            emptyList()
        }
    }
}
