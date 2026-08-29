package com.example.ui.axen

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.ChatMessage
import com.example.data.model.ChatRoom
import com.example.data.repository.ChatRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class ChatViewModel(
    private val repository: ChatRepository = ChatRepository(),
    private val storageRepository: com.example.data.repository.StorageRepository = com.example.data.repository.StorageRepository()
) : ViewModel() {

    private val _rooms = MutableStateFlow<List<ChatRoom>>(emptyList())
    val rooms: StateFlow<List<ChatRoom>> = _rooms.asStateFlow()

    private val _messages = MutableStateFlow<List<ChatMessage>>(emptyList())
    val messages: StateFlow<List<ChatMessage>> = _messages.asStateFlow()

    private var activeRoomId: String? = null
    private var roomsJob: kotlinx.coroutines.Job? = null
    private var messagesJob: kotlinx.coroutines.Job? = null

    fun loadRooms(userId: String) {
        roomsJob?.cancel()
        roomsJob = viewModelScope.launch {
            repository.getChatRooms(userId).collectLatest {
                _rooms.value = it
            }
        }
    }

    fun selectRoom(roomId: String) {
        activeRoomId = roomId
        messagesJob?.cancel()
        messagesJob = viewModelScope.launch {
            repository.getMessages(roomId).collectLatest {
                _messages.value = it
            }
        }
    }

    fun startNewChat(participantIds: List<String>, participantNames: List<String>, onCreated: (String) -> Unit) {
        viewModelScope.launch {
            val roomId = repository.createChatRoom(participantIds, participantNames)
            onCreated(roomId)
        }
    }

    fun sendMessage(roomId: String, senderId: String, senderName: String, text: String, imageUrl: String? = null) {
        if (text.isBlank() && imageUrl == null) return
        viewModelScope.launch {
            val message = ChatMessage(
                senderId = senderId,
                senderName = senderName,
                text = text,
                imageUrl = imageUrl
            )
            repository.sendMessage(roomId, message)
        }
    }

    fun uploadAndSendImage(roomId: String, senderId: String, senderName: String, uri: android.net.Uri) {
        viewModelScope.launch {
            try {
                val url = storageRepository.uploadImage(uri)
                sendMessage(roomId, senderId, senderName, "", url)
            } catch (e: Exception) {
                // Log error
            }
        }
    }
}
