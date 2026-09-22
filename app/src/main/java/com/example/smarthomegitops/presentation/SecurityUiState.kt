package com.example.smarthomegitops.presentation

sealed interface SecurityUiState {

    data object Loading : SecurityUiState

    data object Normal : SecurityUiState

    data class SecurityAlert(
        val confidence: Int,
        val comment: String
    ) : SecurityUiState

    data class Error(
        val message: String
    ) : SecurityUiState
}

