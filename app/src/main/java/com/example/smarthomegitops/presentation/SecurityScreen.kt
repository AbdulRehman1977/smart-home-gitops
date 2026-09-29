package com.example.smarthomegitops.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.material3.Button

@Composable
fun SecurityScreen(
    state: SecurityUiState,
    onForceMerge: (Int) -> Unit,
    onForceReject: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val backgroundColor = when (state) {
        SecurityUiState.Loading -> Color(0xFFF5F5F5)
        SecurityUiState.Normal -> Color(0xFF2E7D32)
        is SecurityUiState.SecurityAlert -> Color(0xFFC62828)
        is SecurityUiState.Error -> Color(0xFF6D4C41)
    }

    val contentColor =
        if (state == SecurityUiState.Loading) Color.Black else Color.White

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(backgroundColor)
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            when (state) {
                SecurityUiState.Loading -> {
                    CircularProgressIndicator()
                    Text(
                        text = "Checking GitHub...",
                        color = contentColor
                    )
                }

                SecurityUiState.Normal -> {
                    Text(
                        text = "NORMAL",
                        color = contentColor,
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "No active attack detected.",
                        color = contentColor
                    )
                }

                is SecurityUiState.SecurityAlert -> {
                    Text(
                        text = "SECURITY ALERT",
                        color = contentColor,
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Confidence: ${state.confidence}%",
                        color = contentColor
                    )
                    Text(
                        text = state.comment,
                        color = contentColor
                    )

                    Button(onClick = { onForceMerge(state.pullRequestNumber) }) {
                        Text("Force Merge")
                    }

                    Button(onClick = { onForceReject(state.pullRequestNumber) }) {
                        Text("Force Reject")
                    }
                }

                is SecurityUiState.Error -> {
                    Text(
                        text = "CONNECTION ERROR",
                        color = contentColor,
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = state.message,
                        color = contentColor
                    )
                }
            }
        }
    }
}

