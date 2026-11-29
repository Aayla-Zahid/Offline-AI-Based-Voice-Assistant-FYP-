package com.fyp.voiceoffline

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.fyp.voiceoffline.ui.MainScreen
import com.fyp.voiceoffline.ui.MainViewModel
import com.fyp.voiceoffline.ui.SettingsScreen
import com.fyp.voiceoffline.ui.theme.VoiceAssistantTheme

class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels()

    private var voskRecognizer: VoskSpeechRecognizer? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            VoiceAssistantTheme {
                var showSettings by remember {
                    mutableStateOf(false)
                }

                if (showSettings) {
                    SettingsScreen(
                        onBack = {
                            showSettings = false
                        }
                    )
                } else {
                    MainScreen(
                        viewModel = viewModel,
                        onOpenSettings = {
                            showSettings = true
                        }
                    )
                }
            }
        }

        // Initialize Vosk for offline speech recognition
        loadVoskModel()
    }

    private fun loadVoskModel() {

        voskRecognizer = VoskSpeechRecognizer(this)

        voskRecognizer?.loadModel { success, message ->

            if (success) {
                Toast.makeText(
                    this,
                    "Vosk model loaded successfully!",
                    Toast.LENGTH_LONG
                ).show()
            } else {
                Toast.makeText(
                    this,
                    message,
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    override fun onDestroy() {
        voskRecognizer?.close()
        voskRecognizer = null

        super.onDestroy()
    }
}
