package com.example.ui.screens.support

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

data class ChatMessage(
    val id: String = "",
    val text: String = "",
    val senderId: String = "",
    val senderName: String = "",
    val timestamp: Long = 0L
)

data class ChatSupportUiState(
    val messages: List<ChatMessage> = emptyList(),
    val isLoading: Boolean = true,
    val error: String? = null
)

class ChatSupportViewModel(
    private val orderId: String,
    private val userId: String = "customer_123", // Mock user ID for customer
    private val userName: String = "Customer"
) : ViewModel() {

    private val firestore = FirebaseFirestore.getInstance()
    private val _uiState = MutableStateFlow(ChatSupportUiState())
    val uiState: StateFlow<ChatSupportUiState> = _uiState
    
    private var listenerRegistration: com.google.firebase.firestore.ListenerRegistration? = null

    init {
        listenForMessages()
    }

    private fun listenForMessages() {
        _uiState.update { it.copy(isLoading = true) }
        val chatRef = firestore.collection("orders").document(orderId).collection("chat")
            .orderBy("timestamp", Query.Direction.ASCENDING)
            
        listenerRegistration = chatRef.addSnapshotListener { snapshot, e ->
            if (e != null) {
                _uiState.update { it.copy(error = e.message, isLoading = false) }
                return@addSnapshotListener
            }
            
            val msgs = snapshot?.documents?.mapNotNull { doc ->
                val text = doc.getString("text") ?: return@mapNotNull null
                val senderId = doc.getString("senderId") ?: ""
                val senderName = doc.getString("senderName") ?: ""
                val timestamp = doc.getLong("timestamp") ?: 0L
                ChatMessage(doc.id, text, senderId, senderName, timestamp)
            } ?: emptyList()
            
            _uiState.update { it.copy(messages = msgs, isLoading = false, error = null) }
        }
    }

    fun sendMessage(text: String) {
        if (text.isBlank()) return
        
        viewModelScope.launch {
            try {
                val chatRef = firestore.collection("orders").document(orderId).collection("chat")
                val msg = hashMapOf(
                    "text" to text,
                    "senderId" to userId,
                    "senderName" to userName,
                    "timestamp" to System.currentTimeMillis()
                )
                chatRef.add(msg).await()
            } catch (e: Exception) {
                _uiState.update { it.copy(error = "Failed to send message") }
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        listenerRegistration?.remove()
    }

    companion object {
        fun provideFactory(orderId: String): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return ChatSupportViewModel(orderId) as T
            }
        }
    }
}
