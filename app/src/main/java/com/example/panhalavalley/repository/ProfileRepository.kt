package com.example.panhalavalley.repository

import android.net.Uri
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage
import kotlinx.coroutines.tasks.await

class ProfileRepository {
    private val db = FirebaseFirestore.getInstance()
    private val storage = FirebaseStorage.getInstance()

    suspend fun uploadProfileImage(uid: String, imageUri: Uri): com.example.panhalavalley.utils.Result<String> {
        return try {
            val storageRef = storage.reference.child("profile_images/$uid.jpg")
            storageRef.putFile(imageUri).await()
            val downloadUrl = storageRef.downloadUrl.await().toString()
            
            // Update Firestore
            db.collection("users").document(uid)
                .update("profileImageUrl", downloadUrl)
                .await()
            
            com.example.panhalavalley.utils.Result.success(downloadUrl)
        } catch (e: Exception) {
            com.example.panhalavalley.utils.Result.failure(e)
        }
    }
}
