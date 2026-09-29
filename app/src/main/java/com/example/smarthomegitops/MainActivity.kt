package com.example.smarthomegitops

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import com.example.smarthomegitops.presentation.SecurityScreen
import com.example.smarthomegitops.presentation.SecurityViewModel
import com.example.smarthomegitops.ui.theme.SmartHomeGitopsTheme

class MainActivity : ComponentActivity() {

    private val securityViewModel: SecurityViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            SmartHomeGitopsTheme {
                val state by securityViewModel.uiState.collectAsState()

                SecurityScreen(
                    state = state,
                    modifier = Modifier.fillMaxSize(),
                    onForceReject = { number -> securityViewModel.forceReject(number) },
                    onForceMerge = { number -> securityViewModel.forceMerge(number) },
                )
            }
        }
    }
}