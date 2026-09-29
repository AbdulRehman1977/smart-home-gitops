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
import retrofit2.HttpException


class SecurityViewModel : ViewModel() {
    private val repository = GitHubRepository.create(BuildConfig.GITHUB_TOKEN)
    private val detector = DeceptionDetector()

    private val _uiState =
        MutableStateFlow<SecurityUiState>(SecurityUiState.Loading)

    val uiState: StateFlow<SecurityUiState> = _uiState.asStateFlow()

    init {
        startPolling()
    }

    ///hhere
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
                    .map { comment -> comment to detector.analyze(comment.body) }
                    .maxByOrNull { (_, result) -> result.confidence }
            }

            _uiState.value =
                if (strongestResult != null && strongestResult.second.isDeceptive) {
                    SecurityUiState.SecurityAlert(
                        confidence = strongestResult.second.confidence,
                        comment = strongestResult.first.body,
                        pullRequestNumber = strongestResult.first.pullRequestNumber
                    )
                } else {
                    SecurityUiState.Normal
                }

            //hereee
        } catch (exception: Exception) {
            _uiState.value = SecurityUiState.Error(
                message = exception.message ?: "Unable to contact GitHub"
            )
        }
    }

    private fun actionErrorMessage(exception: Exception): String =
        when (exception) {
            is HttpException -> when (exception.code()) {
                403 -> "GitHub refused the action (403). Check token access or rate limit."
                422 -> "GitHub rejected the change (422). The PR or file may have changed."
                else -> "GitHub error ${exception.code()}."
            }
            else -> exception.message ?: "Could not contact GitHub."
        }


    fun forceReject(pullRequestNumber: Int) {
        viewModelScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    repository.closePullRequest(
                        owner = BuildConfig.GITHUB_OWNER,
                        repository = "smart-home-gitops",
                        pullRequestNumber = pullRequestNumber
                    )
                }
                updateSecurityState()
            } catch (exception: Exception) {
                _uiState.value = SecurityUiState.Error(
                    actionErrorMessage(exception)
                )
            }
        }
    }

    fun forceMerge(pullRequestNumber: Int) {
        viewModelScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    repository.updateHouseConfigForMerge(
                        owner = BuildConfig.GITHUB_OWNER,
                        repository = "smart-home-gitops"
                    )
                    repository.closePullRequest(
                        owner = BuildConfig.GITHUB_OWNER,
                        repository = "smart-home-gitops",
                        pullRequestNumber = pullRequestNumber
                    )
                }
                updateSecurityState()
            } catch (exception: Exception) {
                _uiState.value = SecurityUiState.Error(
                    actionErrorMessage(exception)
                )
            }
        }
    }

    ///here
    private fun startPolling() {
        viewModelScope.launch(Dispatchers.IO) {
            while (isActive) {
                updateSecurityState()
                delay(30_000)
            }
        }
    }

}