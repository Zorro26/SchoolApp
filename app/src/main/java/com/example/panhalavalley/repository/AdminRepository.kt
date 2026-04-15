package com.example.panhalavalley.repository

import com.example.panhalavalley.models.AdminStats
import com.example.panhalavalley.models.Fee
import com.example.panhalavalley.models.User
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class AdminRepository {
    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    suspend fun getDashboardStats(): AdminStats {
        return try {
            val users = db.collection("users").get().await()
            val fees = db.collection("fees").get().await()
            
            val totalStudents = users.documents.count { it.getString("role") == "Student" }
            val totalFaculty = users.documents.count { it.getString("role") == "Faculty" }
            
            var collected = 0.0
            var pending = 0.0
            fees.documents.forEach { doc ->
                val fee = doc.toObject(Fee::class.java)
                collected += fee?.paidFees ?: 0.0
                pending += fee?.pendingFees ?: 0.0
            }

            AdminStats(
                totalStudents = totalStudents,
                totalFaculty = totalFaculty,
                totalFeesCollected = collected,
                totalPendingFees = pending,
                attendanceRate = 85.5f // In real app, calculate from attendance collection
            )
        } catch (e: Exception) {
            AdminStats()
        }
    }

    /**
     * Registers a new user. 
     * IMPORTANT: Since Firebase Auth normally signs in the new user immediately, 
     * in a real production app, you would ideally use a Firebase Cloud Function 
     * to create users so the Admin session isn't interrupted.
     * 
     * For this implementation, we assume the Admin is creating the account.
     */
    suspend fun createNewUser(user: User, password: String): com.example.panhalavalley.utils.Result<Unit> {
        return try {
            // 1. Create user in Firebase Auth
            val authResult = auth.createUserWithEmailAndPassword(user.email, password).await()
            val uid = authResult.user?.uid ?: throw Exception("UID generation failed")

            // 2. Save user details to Firestore
            val newUser = user.copy(uid = uid)
            db.collection("users").document(uid).set(newUser).await()
            
            com.example.panhalavalley.utils.Result.success(Unit)
        } catch (e: Exception) {
            com.example.panhalavalley.utils.Result.failure(e)
        }
    }
}
