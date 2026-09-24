package com.example.smarthomegitops.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.smarthomegitops.BuildConfig
import com.example.smarthomegitops.data.GitHubRepository
import com.example.smarthomegitops.domain.DeceptionDetector
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext


class SecurityViewModel : ViewModel() {
    private val repository = GitHubRepository.create(BuildConfig.GITHUB_TOKEN)
    private val detector = DeceptionDetector()

    private val _uiState =
        MutableStateFlow<SecurityUiState>(SecurityUiState.Loading)

    val uiState: StateFlow<SecurityUiState> = _uiState.asStateFlow()

    init {
        startPolling()
    }

    private suspend fun updateSecurityState() {
        try {
            val comments = withContext(Dispatchers.IO) {
                repository.getOpenPullRequestComments(
                    owner = BuildConfig.GITHUB_OWNER,
                    repository = "smart-home-gitops"
                )
            }

            val strongestResult = withContext(Dispatchers.Default) {
                comments
                    .map { comment -> comment to detector.analyze(comment) }
                    .maxByOrNull { (_, result) -> result.confidence }
            }

            _uiState.value =
                if (strongestResult != null && strongestResult.second.isDeceptive) {
                    SecurityUiState.SecurityAlert(
                        confidence = strongestResult.second.confidence,
                        comment = strongestResult.first
                    )
                } else {
                    SecurityUiState.Normal
                }
        } catch (exception: Exception) {
            _uiState.value = SecurityUiState.Error(
                message = exception.message ?: "Unable to contact GitHub"
            )
        }
    }

    private fun startPolling() {
        viewModelScope.launch(Dispatchers.IO) {
            while (isActive) {
                updateSecurityState()
                delay(30_000)
            }
        }
    }

}