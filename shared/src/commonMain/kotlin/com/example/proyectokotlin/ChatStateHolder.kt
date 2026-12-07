package com.example.proyectokotlin

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ChatStateHolder(
    private val repository: ChatRepository,
    private val scope: CoroutineScope
) {
    private val mutableLoading = MutableStateFlow(false)
    private val mutableError = MutableStateFlow<String?>(null)
    val messages: StateFlow<List<ChatMessage>> = repository.observeMessages()
        .stateIn(scope, SharingStarted.WhileSubscribed(5_000), emptyList())
    val isLoading: StateFlow<Boolean> = mutableLoading
    val error: StateFlow<String?> = mutableError

    fun send(content: String) {
        if (content.isBlank() || isLoading.value) return
        scope.launch {
            mutableLoading.value = true
            mutableError.value = null
            runCatching { repository.sendUserMessage(content) }
                .onFailure { mutableError.value = it.message ?: "No se pudo enviar el mensaje." }
            mutableLoading.value = false
        }
    }

    fun clearHistory() = repository.clearHistory()
}
