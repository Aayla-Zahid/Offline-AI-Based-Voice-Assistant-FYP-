package com.fyp.voiceoffline.ui

import android.Manifest
import android.content.pm.PackageManager

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Stop

import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope

import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

import androidx.core.content.ContextCompat

import com.fyp.voiceoffline.RecognitionMode
import com.fyp.voiceoffline.ui.theme.LocalVoiceColors

import kotlinx.coroutines.launch

// ---------------------------------------------------------------------
// Quick action data
// ---------------------------------------------------------------------

private data class QuickAction(
    val label: String,
    val hint: String,
    val icon: ImageVector,
    val comingSoon: Boolean = false
)

private val availableActions = listOf(
    QuickAction(
        "YouTube",
        "Say: \"Open YouTube\"",
        Icons.Default.PlayCircle
    ),
    QuickAction(
        "Chrome",
        "Say: \"Open Chrome\"",
        Icons.Default.Language
    ),
    QuickAction(
        "Camera",
        "Say: \"Open camera\"",
        Icons.Default.CameraAlt
    ),
    QuickAction(
        "Gallery",
        "Say: \"Open gallery\"",
        Icons.Default.PhotoLibrary
    ),
    QuickAction(
        "Calendar",
        "Say: \"Open calendar\"",
        Icons.Default.CalendarMonth
    ),
    QuickAction(
        "Settings",
        "Say: \"Open settings\"",
        Icons.Default.Settings
    ),
    QuickAction(
        "Alarm",
        "Say: \"Set an alarm for seven thirty AM\"",
        Icons.Default.Alarm
    ),
    QuickAction(
        "Calculator",
        "Say: \"Open calculator\"",
        Icons.Default.Calculate
    ),
    QuickAction(
        "Time",
        "Say: \"What time is it\"",
        Icons.Default.AccessTime
    )
)

private val upcomingActions = listOf(
    QuickAction(
        "Voice replies",
        "Voice responses (text-to-speech) are planned for a later phase.",
        Icons.Default.RecordVoiceOver,
        comingSoon = true
    ),
    QuickAction(
        "Smart understanding",
        "Natural-language understanding with an on-device model is planned for a later phase.",
        Icons.Default.Psychology,
        comingSoon = true
    ),
    QuickAction(
        "Personalization",
        "Personalization based on your usage is planned for a later phase.",
        Icons.Default.Person,
        comingSoon = true
    )
)

// ---------------------------------------------------------------------
// Main screen
// ---------------------------------------------------------------------

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    viewModel: MainViewModel,
    onOpenSettings: () -> Unit
) {
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        viewModel.onPermissionResult(granted)

        if (granted) {
            viewModel.onMicButtonPressed()
        }
    }

    @Suppress("UNUSED_VARIABLE")
    val permissionText = viewModel.permissionStatusText

    val hasPermission = ContextCompat.checkSelfPermission(
        context,
        Manifest.permission.RECORD_AUDIO
    ) == PackageManager.PERMISSION_GRANTED

    val onMicClick: () -> Unit = {
        if (hasPermission) {
            viewModel.onMicButtonPressed()
        } else {
            launcher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    val showMessage: (String) -> Unit = { message ->
        scope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(message)
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = {
            SnackbarHost(snackbarHostState)
        }
    ) { padding ->

        Box(
            modifier = Modifier
                .padding(padding)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 600.dp)
                    .fillMaxWidth()
                    .padding(
                        horizontal = 20.dp,
                        vertical = 12.dp
                    ),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                AppHeader(
                    onOpenSettings = onOpenSettings
                )

                Spacer(Modifier.height(16.dp))

                StatusRow(
                    isOffline = viewModel.isOfflineModeActive,
                    hasPermission = hasPermission,
                    onPermissionClick = {
                        launcher.launch(
                            Manifest.permission.RECORD_AUDIO
                        )
                    }
                )

                Spacer(Modifier.height(24.dp))

                RecognitionModeSelector(
                    selectedMode = viewModel.recognitionMode,
                    onModeSelected = viewModel::updateRecognitionMode
                )

                Spacer(Modifier.height(24.dp))

                MicSection(
                    isListening = viewModel.isListening,
                    onClick = onMicClick
                )

                Spacer(Modifier.height(24.dp))

                ResultCard(
                    transcription = viewModel.liveTranscription,
                    intent = viewModel.detectedIntent,
                    status = viewModel.actionStatus,
                    error = viewModel.errorMessage
                )

                Spacer(Modifier.height(24.dp))

                SectionTitle("Quick actions")

                Text(
                    "Tap a tile to see what to say.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 14.sp,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(Modifier.height(10.dp))

                ActionGrid(
                    actions = availableActions,
                    onTileClick = showMessage
                )

                Spacer(Modifier.height(20.dp))

                SectionTitle("Coming soon")

                Spacer(Modifier.height(10.dp))

                ActionGrid(
                    actions = upcomingActions,
                    onTileClick = showMessage
                )

                Spacer(Modifier.height(24.dp))

                SectionTitle("Recent commands")

                Spacer(Modifier.height(10.dp))

                RecentCommandsCard(
                    commands = viewModel.recentCommands
                )

                Spacer(Modifier.height(24.dp))

                SectionTitle("Suggestions")

                Spacer(Modifier.height(10.dp))

                SuggestionCard(
                    suggestion = viewModel.suggestion.value
                )

                Spacer(Modifier.height(24.dp))
            }
        }
    }
}

// ---------------------------------------------------------------------
// Recognition mode selector
// ---------------------------------------------------------------------

@Composable
private fun RecognitionModeSelector(
    selectedMode: RecognitionMode,
    onModeSelected: (RecognitionMode) -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = "Recognition mode",
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onBackground
        )

        Spacer(Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            RecognitionMode.values().forEach { mode ->
                val isSelected = selectedMode == mode

                val label = if (mode == RecognitionMode.COMMAND) {
                    "Command Mode"
                } else {
                    "General Speech"
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .background(
                            if (isSelected) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.surface
                            }
                        )
                        .clickable(
                            role = Role.Button,
                            onClick = {
                                onModeSelected(mode)
                            }
                        )
                        .padding(
                            horizontal = 12.dp,
                            vertical = 14.dp
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = label,
                        color = if (isSelected) {
                            MaterialTheme.colorScheme.onPrimary
                        } else {
                            MaterialTheme.colorScheme.onSurface
                        },
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        Spacer(Modifier.height(6.dp))

        Text(
            text = if (selectedMode == RecognitionMode.COMMAND) {
                "Recognizes supported commands and can perform actions."
            } else {
                "Transcribes ordinary speech without executing commands."
            },
            fontSize = 13.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

// ---------------------------------------------------------------------
// Header and status
// ---------------------------------------------------------------------

@Composable
private fun AppHeader(
    onOpenSettings: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primary),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.Default.Mic,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(26.dp)
            )
        }

        Spacer(Modifier.padding(start = 12.dp))

        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(
                "VoiceDroid",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )

            Text(
                "Offline voice control",
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        IconButton(
            onClick = onOpenSettings,
            modifier = Modifier.size(48.dp)
        ) {
            Icon(
                Icons.Default.Settings,
                contentDescription = "Settings",
                tint = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.size(28.dp)
            )
        }
    }
}

@Composable
private fun StatusRow(
    isOffline: Boolean,
    hasPermission: Boolean,
    onPermissionClick: () -> Unit
) {
    val extra = LocalVoiceColors.current
    val error = MaterialTheme.colorScheme.error

    Row(
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        StatusPill(
            text = if (isOffline) {
                "Offline Mode"
            } else {
                "Online (unexpected)"
            },
            color = if (isOffline) extra.success else error,
            icon = null,
            onClick = null
        )

        StatusPill(
            text = if (hasPermission) {
                "Microphone ready"
            } else {
                "Allow microphone"
            },
            color = if (hasPermission) extra.success else error,
            icon = if (hasPermission) null else Icons.Default.Lock,
            onClick = if (hasPermission) null else onPermissionClick
        )
    }
}

@Composable
private fun StatusPill(
    text: String,
    color: Color,
    icon: ImageVector?,
    onClick: (() -> Unit)?
) {
    val base = Modifier
        .heightIn(min = 40.dp)
        .clip(RoundedCornerShape(50))
        .background(color.copy(alpha = 0.14f))

    val withClick = if (onClick != null) {
        base.clickable(
            role = Role.Button,
            onClick = onClick
        )
    } else {
        base
    }

    Row(
        modifier = withClick.padding(
            horizontal = 14.dp,
            vertical = 8.dp
        ),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (icon != null) {
            Icon(
                icon,
                contentDescription = null,
                tint = color,
                modifier = Modifier.size(16.dp)
            )
        } else {
            Box(
                Modifier
                    .size(8.dp)
                    .background(color, CircleShape)
            )
        }

        Spacer(Modifier.padding(start = 8.dp))

        Text(
            text,
            color = color,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

// ---------------------------------------------------------------------
// Microphone
// ---------------------------------------------------------------------

@Composable
private fun MicSection(
    isListening: Boolean,
    onClick: () -> Unit
) {
    val bg = if (isListening) {
        MaterialTheme.colorScheme.error
    } else {
        MaterialTheme.colorScheme.primary
    }

    Box(
        modifier = Modifier.size(190.dp),
        contentAlignment = Alignment.Center
    ) {
        if (isListening) {
            ListeningPulse(color = bg)
        }

        Box(
            modifier = Modifier
                .size(132.dp)
                .clip(CircleShape)
                .background(bg)
                .clickable(
                    role = Role.Button,
                    onClickLabel = if (isListening) {
                        "Stop listening"
                    } else {
                        "Start listening"
                    },
                    onClick = onClick
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (isListening) {
                    Icons.Default.Stop
                } else {
                    Icons.Default.Mic
                },
                contentDescription = if (isListening) {
                    "Stop listening"
                } else {
                    "Start listening"
                },
                tint = Color.White,
                modifier = Modifier.size(60.dp)
            )
        }
    }

    Text(
        text = if (isListening) {
            "Listening… tap to stop"
        } else {
            "Tap to speak"
        },
        fontSize = 18.sp,
        fontWeight = FontWeight.Medium,
        color = MaterialTheme.colorScheme.onBackground
    )
}

@Composable
private fun ListeningPulse(color: Color) {
    val transition = rememberInfiniteTransition(label = "pulse")

    val scale by transition.animateFloat(
        initialValue = 1f,
        targetValue = 1.4f,
        animationSpec = infiniteRepeatable(
            tween(
                1100,
                easing = FastOutSlowInEasing
            ),
            RepeatMode.Restart
        ),
        label = "scale"
    )

    val alpha by transition.animateFloat(
        initialValue = 0.35f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            tween(1100, easing = FastOutSlowInEasing),
            RepeatMode.Restart
        ),
        label = "alpha"
    )

    Box(
        modifier = Modifier
            .size(132.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
                this.alpha = alpha
            }
            .background(color, CircleShape)
    )
}

// ---------------------------------------------------------------------
// Result card
// ---------------------------------------------------------------------

@Composable
private fun ResultCard(
    transcription: String,
    intent: String?,
    status: String?,
    error: String?
) {
    val extra = LocalVoiceColors.current
    val colors = MaterialTheme.colorScheme

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = colors.surface
        )
    ) {
        Column(Modifier.padding(18.dp)) {
            FieldLabel("I heard")

            Spacer(Modifier.height(4.dp))

            if (transcription.isBlank()) {
                Text(
                    "Your speech will appear here.",
                    fontSize = 18.sp,
                    color = colors.onSurfaceVariant
                )
            } else {
                Text(
                    transcription,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Medium,
                    color = colors.onSurface
                )
            }

            Spacer(Modifier.height(14.dp))

            HorizontalDivider(color = colors.surfaceVariant)

            Spacer(Modifier.height(14.dp))

            FieldLabel("Detected command")

            Spacer(Modifier.height(6.dp))

            val label = intentLabel(intent)

            if (label == null) {
                Text(
                    "—",
                    fontSize = 16.sp,
                    color = colors.onSurfaceVariant
                )
            } else {
                val chipColor = if (intent == "UNKNOWN") {
                    colors.error
                } else {
                    colors.primary
                }

                Text(
                    label,
                    color = chipColor,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(chipColor.copy(alpha = 0.14f))
                        .padding(
                            horizontal = 14.dp,
                            vertical = 6.dp
                        )
                )
            }

            Spacer(Modifier.height(14.dp))

            HorizontalDivider(color = colors.surfaceVariant)

            Spacer(Modifier.height(14.dp))

            FieldLabel("Status")

            Spacer(Modifier.height(6.dp))

            val isError = error != null || intent == "UNKNOWN"

            val message = error
                ?: status
                ?: "Ready. Tap the microphone and speak."

            val statusColor = when {
                isError -> colors.error
                intent != null -> extra.success
                else -> colors.onSurfaceVariant
            }

            val statusIcon = when {
                isError -> Icons.Default.Error
                intent != null -> Icons.Default.CheckCircle
                else -> Icons.Default.Info
            }

            Row(verticalAlignment = Alignment.Top) {
                Icon(
                    statusIcon,
                    contentDescription = null,
                    tint = statusColor,
                    modifier = Modifier.size(22.dp)
                )

                Spacer(Modifier.padding(start = 8.dp))

                Text(
                    message,
                    fontSize = 16.sp,
                    color = if (statusColor == colors.onSurfaceVariant) {
                        colors.onSurface
                    } else {
                        statusColor
                    }
                )
            }
        }
    }
}

@Composable
private fun FieldLabel(text: String) {
    Text(
        text.uppercase(),
        fontSize = 12.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = 0.8.sp,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
}

private fun intentLabel(intent: String?): String? = when (intent) {
    null -> null
    "OPEN_YOUTUBE" -> "Open YouTube"
    "OPEN_CALCULATOR" -> "Open Calculator"
    "OPEN_SETTINGS" -> "Open Settings"
    "OPEN_CHROME" -> "Open Chrome"
    "OPEN_CAMERA" -> "Open Camera"
    "OPEN_GALLERY" -> "Open Gallery"
    "OPEN_CALENDAR" -> "Open Calendar"
    "SET_ALARM" -> "Set Alarm"
    "GO_BACK" -> "Go Back"
    "GET_TIME" -> "Get Time"
    "UNKNOWN" -> "Not recognized"
    else -> intent
        .replace('_', ' ')
        .lowercase()
        .replaceFirstChar { it.uppercase() }
}

// ---------------------------------------------------------------------
// Quick action grid
// ---------------------------------------------------------------------

@Composable
private fun ActionGrid(
    actions: List<QuickAction>,
    onTileClick: (String) -> Unit
) {
    val columns = 3

    Column(
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        actions.chunked(columns).forEach { rowItems ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                rowItems.forEach { action ->
                    ActionTile(
                        action = action,
                        onClick = {
                            onTileClick(action.hint)
                        },
                        modifier = Modifier.weight(1f)
                    )
                }

                repeat(columns - rowItems.size) {
                    Spacer(Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun ActionTile(
    action: QuickAction,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val extra = LocalVoiceColors.current

    val iconColor = if (action.comingSoon) {
        colors.onSurfaceVariant
    } else {
        colors.primary
    }

    Column(
        modifier = modifier
            .heightIn(min = 104.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(colors.surface)
            .clickable(
                role = Role.Button,
                onClick = onClick
            )
            .padding(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            action.icon,
            contentDescription = null,
            tint = iconColor,
            modifier = Modifier.size(32.dp)
        )

        Spacer(Modifier.height(8.dp))

        Text(
            action.label,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            textAlign = TextAlign.Center,
            color = if (action.comingSoon) {
                colors.onSurfaceVariant
            } else {
                colors.onSurface
            }
        )

        if (action.comingSoon) {
            Spacer(Modifier.height(6.dp))

            Text(
                "Coming soon",
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = extra.warning,
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(extra.warning.copy(alpha = 0.16f))
                    .padding(
                        horizontal = 8.dp,
                        vertical = 2.dp
                    )
            )
        }
    }
}

// ---------------------------------------------------------------------
// Recent commands and suggestions
// ---------------------------------------------------------------------

@Composable
private fun SectionTitle(text: String) {
    Text(
        text,
        fontSize = 18.sp,
        fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.onBackground,
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
private fun RecentCommandsCard(commands: List<String>) {
    val colors = MaterialTheme.colorScheme

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = colors.surface
        )
    ) {
        if (commands.isEmpty()) {
            Text(
                "Nothing yet. Tap the microphone and try \"open camera\".",
                color = colors.onSurfaceVariant,
                fontSize = 15.sp,
                modifier = Modifier.padding(18.dp)
            )
        } else {
            Column(Modifier.padding(vertical = 6.dp)) {
                commands.forEachIndexed { index, cmd ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .padding(
                                horizontal = 18.dp,
                                vertical = 8.dp
                            ),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.History,
                            contentDescription = null,
                            tint = colors.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )

                        Spacer(Modifier.padding(start = 12.dp))

                        Text(
                            cmd,
                            fontSize = 16.sp,
                            color = colors.onSurface
                        )
                    }

                    if (index < commands.lastIndex) {
                        HorizontalDivider(
                            color = colors.surfaceVariant,
                            modifier = Modifier.padding(
                                horizontal = 18.dp
                            )
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SuggestionCard(suggestion: String?) {
    val colors = MaterialTheme.colorScheme
    val extra = LocalVoiceColors.current

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = colors.surface
        )
    ) {
        Row(
            modifier = Modifier.padding(18.dp),
            verticalAlignment = Alignment.Top
        ) {
            Icon(
                Icons.Default.Lightbulb,
                contentDescription = null,
                tint = extra.warning,
                modifier = Modifier.size(24.dp)
            )

            Spacer(Modifier.padding(start = 12.dp))

            Column {
                Text(
                    suggestion
                        ?: "Personalized suggestions based on your usage will appear here.",
                    fontSize = 15.sp,
                    color = colors.onSurface
                )

                if (suggestion == null) {
                    Spacer(Modifier.height(8.dp))

                    Text(
                        "Coming in a later phase",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = extra.warning,
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(extra.warning.copy(alpha = 0.16f))
                            .padding(
                                horizontal = 10.dp,
                                vertical = 3.dp
                            )
                    )
                }
            }
        }
    }
}