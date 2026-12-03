package com.fyp.voiceoffline

import android.os.Bundle

import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels

import androidx.compose.runtime.SideEffect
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

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            VoiceAssistantTheme {

                var showSettings by remember {
                    mutableStateOf(false)
                }

                SideEffect {
                    viewModel.setGoBackHandler {
                        if (showSettings) {
                            showSettings = false
                            "Returned to the main screen."
                        } else {
                            "There is no previous screen to return to."
                        }
                    }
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
    }
}