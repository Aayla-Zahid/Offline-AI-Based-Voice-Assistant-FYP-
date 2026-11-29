package com.fyp.voiceoffline.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.fyp.voiceoffline.ui.theme.TextMuted

/**
 * Placeholder for now. Real controls (disable personalization, clear
 * local history, choose STT/SLM model) are added once those systems
 * exist, in Phases 7–10.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(onBack: () -> Unit) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Settings") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(Modifier.padding(padding).padding(20.dp)) {
            Text(
                "Personalization, privacy, and model settings will appear here " +
                    "once those systems are built (Phases 7, 9 and 10).",
                color = TextMuted
            )
        }
    }
}
