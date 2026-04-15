package com.example.panhalavalley.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.asLiveData
import androidx.lifecycle.switchMap
import androidx.lifecycle.viewModelScope
import com.example.panhalavalley.models.Message
import com.example.panhalavalley.repository.ChatRepository
import kotlinx.coroutines.launch

class ChatViewModel : ViewModel() {
    private val repository = ChatRepository()

    private val _currentUserId = MutableLiveData<String>()
    private val _receiverId = MutableLiveData<String>()

    val messages: LiveData<List<Message>> = _currentUserId.switchMap { sender ->
        _receiverId.switchMap { receiver ->
            repository.getMessages(sender, receiver).asLiveData()
        }
    }

    fun initChat(senderId: String, receiverId: String) {
        _currentUserId.value = senderId
        _receiverId.value = receiverId
    }

    fun sendMessage(messageText: String) {
        val sender = _currentUserId.value ?: return
        val receiver = _receiverId.value ?: return
        
        if (messageText.isBlank()) return

        val message = Message(
            senderId = sender,
            receiverId = receiver,
            message = messageText,
            timestamp = System.currentTimeMillis()
        )

        viewModelScope.launch {
            repository.sendMessage(message)
        }
    }
}
