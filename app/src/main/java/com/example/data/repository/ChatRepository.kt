package com.example.data.repository

import android.util.Log
import com.example.data.model.ChatMessage
import com.example.data.model.ChatRoom
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.util.UUID

class ChatRepository {
    private val firestore: FirebaseFirestore? = try {
        FirebaseFirestore.getInstance()
    } catch (e: Throwable) {
        Log.w("ChatRepository", "Firestore not available: ${e.message}")
        null
    }

    private val localRooms = MutableStateFlow(
        listOf(
            ChatRoom(
                id = "room_architect",
                participantIds = listOf("current_user", "architect_bot"),
                participantNames = listOf("Vinay Reddy", "The Architect (AI)"),
                lastMessage = "Live Google Search grounding active. Ready to evaluate startup traction.",
                lastTimestamp = Timestamp.now()
            ),
            ChatRoom(
                id = "room_sarah",
                participantIds = listOf("current_user", "user_sarah"),
                participantNames = listOf("Vinay Reddy", "Sarah Chen (Angel Investor)"),
                lastMessage = "Let's review the Ideate Q3 cap table and pitch deck.",
                lastTimestamp = Timestamp(Timestamp.now().seconds - 600, 0)
            ),
            ChatRoom(
                id = "room_ravi",
                participantIds = listOf("current_user", "user_ravi"),
                participantNames = listOf("Vinay Reddy", "Ravi Kumar (CleanTech Founder)"),
                lastMessage = "Great progress on the campus energy grid integration!",
                lastTimestamp = Timestamp(Timestamp.now().seconds - 3600, 0)
            )
        )
    )

    private val localMessages = MutableStateFlow<Map<String, List<ChatMessage>>>(
        mapOf(
            "room_architect" to listOf(
                ChatMessage(
                    id = "m1",
                    senderId = "architect_bot",
                    senderName = "The Architect (AI)",
                    text = "Welcome Vinay. I am your analytical co-founder grounded with real-time industry intelligence. What venture are we evolving today?",
                    timestamp = Timestamp(Timestamp.now().seconds - 1200, 0)
                )
            ),
            "room_sarah" to listOf(
                ChatMessage(
                    id = "m2",
                    senderId = "user_sarah",
                    senderName = "Sarah Chen",
                    text = "Hey Vinay, I saw the latest Ideate traction numbers. Would love to sync on your seed round!",
                    timestamp = Timestamp(Timestamp.now().seconds - 1800, 0)
                ),
                ChatMessage(
                    id = "m3",
                    senderId = "current_user",
                    senderName = "Vinay Reddy",
                    text = "Sounds great Sarah! We are unifying founder social networking with student academic productivity.",
                    timestamp = Timestamp(Timestamp.now().seconds - 900, 0)
                ),
                ChatMessage(
                    id = "m4",
                    senderId = "user_sarah",
                    senderName = "Sarah Chen",
                    text = "Let's review the Ideate Q3 cap table and pitch deck.",
                    timestamp = Timestamp(Timestamp.now().seconds - 600, 0)
                )
            ),
            "room_ravi" to listOf(
                ChatMessage(
                    id = "m5",
                    senderId = "user_ravi",
                    senderName = "Ravi Kumar",
                    text = "Great progress on the campus energy grid integration!",
                    timestamp = Timestamp(Timestamp.now().seconds - 3600, 0)
                )
            )
        )
    )

    fun getChatRooms(userId: String): Flow<List<ChatRoom>> = callbackFlow {
        val fs = firestore
        if (fs == null) {
            trySend(localRooms.value)
            val job = launch {
                localRooms.collect { rooms ->
                    trySend(rooms)
                }
            }
            awaitClose { job.cancel() }
            return@callbackFlow
        }

        var listener: ListenerRegistration? = null
        try {
            listener = fs.collection("chat_rooms")
                .whereArrayContains("participantIds", userId)
                .orderBy("lastTimestamp", Query.Direction.DESCENDING)
                .addSnapshotListener { snapshot, error ->
                    if (error != null) {
                        trySend(localRooms.value)
                        return@addSnapshotListener
                    }
                    val rooms = snapshot?.toObjects(ChatRoom::class.java)
                    if (rooms != null && rooms.isNotEmpty()) {
                        trySend(rooms)
                    } else {
                        trySend(localRooms.value)
                    }
                }
        } catch (e: Throwable) {
            Log.w("ChatRepository", "Listener registration failed: ${e.message}")
            trySend(localRooms.value)
        }

        awaitClose {
            listener?.remove()
        }
    }

    fun getMessages(roomId: String): Flow<List<ChatMessage>> = callbackFlow {
        val fs = firestore
        if (fs == null) {
            trySend(localMessages.value[roomId] ?: emptyList())
            val job = launch {
                localMessages.collect { map ->
                    trySend(map[roomId] ?: emptyList())
                }
            }
            awaitClose { job.cancel() }
            return@callbackFlow
        }

        var listener: ListenerRegistration? = null
        try {
            listener = fs.collection("chat_rooms")
                .document(roomId)
                .collection("messages")
                .orderBy("timestamp", Query.Direction.ASCENDING)
                .addSnapshotListener { snapshot, error ->
                    if (error != null) {
                        trySend(localMessages.value[roomId] ?: emptyList())
                        return@addSnapshotListener
                    }
                    val msgs = snapshot?.toObjects(ChatMessage::class.java)
                    if (msgs != null && msgs.isNotEmpty()) {
                        trySend(msgs)
                    } else {
                        trySend(localMessages.value[roomId] ?: emptyList())
                    }
                }
        } catch (e: Throwable) {
            Log.w("ChatRepository", "Message listener error: ${e.message}")
            trySend(localMessages.value[roomId] ?: emptyList())
        }

        awaitClose {
            listener?.remove()
        }
    }

    suspend fun sendMessage(roomId: String, message: ChatMessage) {
        // Update local state immediately
        val currentMsgs = localMessages.value[roomId] ?: emptyList()
        localMessages.value = localMessages.value + (roomId to (currentMsgs + message))
        
        // Update room last message
        localRooms.value = localRooms.value.map { r ->
            if (r.id == roomId) {
                r.copy(lastMessage = message.text.ifBlank { "[Image Attachment]" }, lastTimestamp = Timestamp.now())
            } else r
        }

        // Auto-reply simulation for bots
        if (roomId == "room_architect") {
            kotlinx.coroutines.delay(1000)
            val reply = ChatMessage(
                id = UUID.randomUUID().toString(),
                senderId = "architect_bot",
                senderName = "The Architect (AI)",
                text = "Architect Analysis: Evaluated '${message.text}'. Recommendation: Align milestones with engineering sprints and validate early retention cohorts.",
                timestamp = Timestamp.now()
            )
            val updated = localMessages.value[roomId] ?: emptyList()
            localMessages.value = localMessages.value + (roomId to (updated + reply))
            localRooms.value = localRooms.value.map { r ->
                if (r.id == roomId) r.copy(lastMessage = reply.text, lastTimestamp = Timestamp.now()) else r
            }
        }

        val fs = firestore ?: return
        try {
            val roomRef = fs.collection("chat_rooms").document(roomId)
            val messageRef = roomRef.collection("messages").document()
            fs.runBatch { batch ->
                batch.set(messageRef, message)
                batch.update(roomRef, mapOf(
                    "lastMessage" to message.text,
                    "lastTimestamp" to message.timestamp
                ))
            }.await()
        } catch (e: Throwable) {
            Log.w("ChatRepository", "Firestore send handled locally: ${e.message}")
        }
    }

    suspend fun createChatRoom(participantIds: List<String>, participantNames: List<String>): String {
        val newId = "room_${UUID.randomUUID().toString().take(8)}"
        val room = ChatRoom(
            id = newId,
            participantIds = participantIds,
            participantNames = participantNames,
            lastMessage = "Started a new Evolution",
            lastTimestamp = Timestamp.now()
        )
        localRooms.value = listOf(room) + localRooms.value

        val fs = firestore ?: return newId
        try {
            val roomRef = fs.collection("chat_rooms").document(newId)
            roomRef.set(room).await()
        } catch (e: Throwable) {
            Log.w("ChatRepository", "Firestore createChatRoom handled locally: ${e.message}")
        }
        return newId
    }
}
