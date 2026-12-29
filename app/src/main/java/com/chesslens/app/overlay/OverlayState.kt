package com.chesslens.app.overlay

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

object OverlayState {
    enum class SessionStatus { IDLE, RUNNING }

    data class UiState(
        val session: SessionStatus = SessionStatus.IDLE,
        val overlayAttached: Boolean = false
    )

    private val _state = MutableStateFlow(UiState())
    val state: StateFlow<UiState> = _state.asStateFlow()

    fun update(block: (UiState) -> UiState) {
        _state.value = block(_state.value)
    }
}
