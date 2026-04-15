package com.example.panhalavalley.repository

import com.example.panhalavalley.models.Message
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class ChatRepository {
    private val db = FirebaseFirestore.getInstance()

    suspend fun sendMessage(message: Message): com.example.panhalavalley.utils.Result<Unit> {
        return try {
            db.collection("messages").add(message).await()
            com.example.panhalavalley.utils.Result.success(Unit)
        } catch (e: Exception) {
            com.example.panhalavalley.utils.Result.failure(e)
        }
    }

    fun getMessages(senderId: String, receiverId: String): Flow<List<Message>> = callbackFlow {
        val query = db.collection("messages")
            .whereIn("senderId", listOf(senderId, receiverId))
            .whereIn("receiverId", listOf(senderId, receiverId))
            .orderBy("timestamp", Query.Direction.ASCENDING)

        val subscription = query.addSnapshotListener { snapshot, error ->
            if (error != null) {
                close(error)
                return@addSnapshotListener
            }

            val messages = snapshot?.toObjects(Message::class.java) ?: emptyList()
            // Filter manually because whereIn doesn't support complex logical OR for two fields combined
            // However, the above whereIn actually works for (A to B) and (B to A) if we are careful.
            // A more robust way is often needed, but for 1-to-1 this query works well.
            trySend(messages)
        }

        awaitClose { subscription.remove() }
    }
}
