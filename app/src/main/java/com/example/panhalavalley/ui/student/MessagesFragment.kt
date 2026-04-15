package com.example.panhalavalley.ui.student

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.panhalavalley.adapters.MessageAdapter
import com.example.panhalavalley.databinding.FragmentStudentMessagesBinding
import com.example.panhalavalley.models.Message
import com.example.panhalavalley.models.User
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query

class MessagesFragment : Fragment() {

    private var _binding: FragmentStudentMessagesBinding? = null
    private val binding get() = _binding!!
    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()
    private val messageList = mutableListOf<Message>()
    private lateinit var adapter: MessageAdapter
    private var facultyId: String? = null // In a real app, you'd select which faculty to chat with

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentStudentMessagesBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        adapter = MessageAdapter(auth.currentUser?.uid ?: "")
        binding.rvMessages.layoutManager = LinearLayoutManager(requireContext())
        binding.rvMessages.adapter = adapter

        // For demonstration, let's find the first faculty member to chat with
        fetchFacultyAndMessages()

        binding.btnSend.setOnClickListener {
            sendMessage()
        }
    }

    private fun fetchFacultyAndMessages() {
        db.collection("users")
            .whereEqualTo("role", "Faculty")
            .limit(1)
            .get()
            .addOnSuccessListener { documents ->
                if (!documents.isEmpty) {
                    facultyId = documents.documents[0].id
                    listenForMessages()
                } else {
                    Toast.makeText(requireContext(), "No faculty found to chat with", Toast.LENGTH_SHORT).show()
                }
            }
    }

    private fun listenForMessages() {
        val currentUserId = auth.currentUser?.uid ?: return
        val targetId = facultyId ?: return

        // Simple chat logic: messages where sender is me and receiver is faculty OR vice versa
        // Note: Real apps usually use a 'chatRoomId' or composite key to query efficiently
        db.collection("messages")
            .orderBy("timestamp", Query.Direction.ASCENDING)
            .addSnapshotListener { snapshots, e ->
                if (e != null) return@addSnapshotListener

                messageList.clear()
                snapshots?.forEach { doc ->
                    val msg = doc.toObject(Message::class.java)
                    if ((msg.senderId == currentUserId && msg.receiverId == targetId) ||
                        (msg.senderId == targetId && msg.receiverId == currentUserId)) {
                        messageList.add(msg)
                    }
                }
                adapter.setMessages(messageList)
                if (messageList.isNotEmpty()) {
                    binding.rvMessages.scrollToPosition(messageList.size - 1)
                }
            }
    }

    private fun sendMessage() {
        val text = binding.etMessage.text.toString().trim()
        val currentUserId = auth.currentUser?.uid
        val targetId = facultyId

        if (text.isNotEmpty() && currentUserId != null && targetId != null) {
            val message = Message(
                senderId = currentUserId,
                receiverId = targetId,
                message = text,
                timestamp = System.currentTimeMillis()
            )

            db.collection("messages").add(message)
                .addOnSuccessListener {
                    binding.etMessage.text.clear()
                }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
