package com.example.panhalavalley.repository

import com.example.panhalavalley.models.User
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class AuthRepository {
    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    suspend fun login(email: String, password: String): com.example.panhalavalley.utils.Result<User?> {
        return try {
            val result = auth.signInWithEmailAndPassword(email, password).await()
            val uid = result.user?.uid
            if (uid != null) {
                val userDoc = db.collection("users").document(uid).get().await()
                val user = userDoc.toObject(User::class.java)
                com.example.panhalavalley.utils.Result.success(user)
            } else {
                com.example.panhalavalley.utils.Result.failure(Exception("Login failed: User UID is null"))
            }
        } catch (e: Exception) {
            com.example.panhalavalley.utils.Result.failure(e)
        }
    }

    suspend fun register(user: User, password: String): com.example.panhalavalley.utils.Result<Boolean> {
        return try {
            val result = auth.createUserWithEmailAndPassword(user.email, password).await()
            val uid = result.user?.uid
            if (uid != null) {
                val updatedUser = user.copy(uid = uid)
                db.collection("users").document(uid).set(updatedUser).await()
                com.example.panhalavalley.utils.Result.success(true)
            } else {
                com.example.panhalavalley.utils.Result.failure(Exception("Registration failed: User UID is null"))
            }
        } catch (e: Exception) {
            com.example.panhalavalley.utils.Result.failure(e)
        }
    }

    fun getCurrentUser(): User? {
        // This is a simplified version; in a real app, you might want to fetch from Firestore again
        // or use a local cache/session manager.
        return null 
    }
    
    suspend fun getUserDetails(uid: String): User? {
        return try {
            val userDoc = db.collection("users").document(uid).get().await()
            userDoc.toObject(User::class.java)
        } catch (e: Exception) {
            null
        }
    }

    fun logout() {
        auth.signOut()
    }
}
