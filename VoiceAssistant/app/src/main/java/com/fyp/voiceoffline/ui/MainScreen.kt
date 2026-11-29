
package com.fyp.voiceoffline.ui

import android.Manifest
import android.content.pm.PackageManager

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*

import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

import androidx.core.content.ContextCompat

import com.fyp.voiceoffline.ui.theme.ErrorRed
import com.fyp.voiceoffline.ui.theme.OfflineGreen
import com.fyp.voiceoffline.ui.theme.TextMuted


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    viewModel: MainViewModel,
    onOpenSettings: () -> Unit
) {

    // Get the current Android context
    val context = LocalContext.current

    // Create microphone permission launcher
    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->

        viewModel.onPermissionResult(granted)

        if (granted) {
            viewModel.onMicButtonPressed()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Offline Voice Assistant",
                        fontWeight = FontWeight.SemiBold
                    )
                },
                actions = {
                    IconButton(onClick = onOpenSettings) {
                        Icon(
                            Icons.Default.Settings,
                            contentDescription = "Settings"
                        )
                    }
                }
            )
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .padding(20.dp),

            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            OfflineStatusBadge(
                isOffline = viewModel.isOfflineModeActive
            )

            Spacer(Modifier.height(24.dp))

            // Microphone button with permission checking
            MicButton(
                isListening = viewModel.isListening,

                onClick = {

                    val hasPermission =
                        ContextCompat.checkSelfPermission(
                            context,
                            Manifest.permission.RECORD_AUDIO
                        ) == PackageManager.PERMISSION_GRANTED

                    if (hasPermission) {

                        viewModel.onMicButtonPressed()

                    } else {

                        launcher.launch(
                            Manifest.permission.RECORD_AUDIO
                        )
                    }
                }
            )

            Spacer(Modifier.height(8.dp))

            Text(
                if (viewModel.isListening)
                    "Listening..."
                else
                    "Tap to speak",

                color = TextMuted,
                fontSize = 14.sp
            )

            Spacer(Modifier.height(20.dp))

            TranscriptionCard(
                text = viewModel.liveTranscription
            )

            Spacer(Modifier.height(12.dp))

            DetectedIntentRow(
                intent = viewModel.detectedIntent
            )

            Spacer(Modifier.height(8.dp))

            ActionStatusRow(
                status = viewModel.actionStatus
            )

            viewModel.errorMessage?.let {

                Spacer(Modifier.height(8.dp))

                ErrorBanner(it)
            }

            Spacer(Modifier.height(20.dp))

            SectionLabel("Recent commands")

            RecentCommandsList(
                commands = viewModel.recentCommands
            )

            Spacer(Modifier.height(20.dp))

            SectionLabel("Suggestion")

            Text(
                viewModel.suggestion
                    ?: "No suggestions yet — personalization arrives in a later phase.",

                color = TextMuted,
                fontSize = 13.sp,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(20.dp))

            SectionLabel("Permission status")

            Text(
                viewModel.permissionStatusText,
                color = TextMuted,
                fontSize = 13.sp
            )
        }
    }
}


@Composable
private fun OfflineStatusBadge(isOffline: Boolean) {

    val color = if (isOffline) OfflineGreen else ErrorRed

    val label = if (isOffline)
        "Offline Mode"
    else
        "Online (unexpected)"

    Row(
        modifier = Modifier
            .background(
                color.copy(alpha = 0.12f),
                RoundedCornerShape(50)
            )
            .padding(horizontal = 14.dp, vertical = 6.dp),

        verticalAlignment = Alignment.CenterVertically
    ) {

        Box(
            Modifier
                .size(8.dp)
                .background(color, CircleShape)
        )

        Spacer(Modifier.width(8.dp))

        Text(
            label,
            color = color,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium
        )
    }
}


@Composable
private fun MicButton(
    isListening: Boolean,
    onClick: () -> Unit
) {

    val bg = if (isListening)
        MaterialTheme.colorScheme.error
    else
        MaterialTheme.colorScheme.primary

    Box(
        modifier = Modifier
            .size(96.dp)
            .clip(CircleShape)
            .background(bg)
    ) {

        IconButton(
            onClick = onClick,
            modifier = Modifier.fillMaxSize()
        ) {

            Icon(
                Icons.Default.Mic,
                contentDescription = "Microphone",
                tint = Color.White,
                modifier = Modifier.size(40.dp)
            )
        }
    }
}


@Composable
private fun TranscriptionCard(text: String) {

    Card(
        modifier = Modifier.fillMaxWidth()
    ) {

        Text(
            text.ifBlank {
                "Your speech will appear here."
            },

            modifier = Modifier.padding(16.dp),
            fontSize = 16.sp
        )
    }
}


@Composable
private fun DetectedIntentRow(intent: String?) {

    Row(
        Modifier.fillMaxWidth()
    ) {

        Text(
            "Detected command: ",
            fontWeight = FontWeight.Medium
        )

        Text(
            intent ?: "—",
            color = TextMuted
        )
    }
}


@Composable
private fun ActionStatusRow(status: String?) {

    Row(
        Modifier.fillMaxWidth()
    ) {

        Text(
            "Status: ",
            fontWeight = FontWeight.Medium
        )

        Text(
            status ?: "—",
            color = TextMuted
        )
    }
}


@Composable
private fun ErrorBanner(message: String) {

    Card(
        modifier = Modifier.fillMaxWidth(),

        colors = CardDefaults.cardColors(
            containerColor = ErrorRed.copy(alpha = 0.1f)
        )
    ) {

        Text(
            message,
            modifier = Modifier.padding(12.dp),
            color = ErrorRed,
            fontSize = 13.sp
        )
    }
}


@Composable
private fun SectionLabel(text: String) {

    Text(
        text,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        modifier = Modifier.fillMaxWidth()
    )

    Spacer(Modifier.height(6.dp))
}


@Composable
private fun RecentCommandsList(commands: List<String>) {

    if (commands.isEmpty()) {

        Text(
            "No commands yet.",
            color = TextMuted,
            fontSize = 13.sp
        )

        return
    }

    Column(
        Modifier.fillMaxWidth()
    ) {

        commands.forEach { cmd ->

            Text(
                "• $cmd",
                fontSize = 14.sp,
                modifier = Modifier.padding(vertical = 2.dp)
            )
        }
    }
}
