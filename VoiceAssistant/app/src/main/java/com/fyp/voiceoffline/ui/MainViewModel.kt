
package com.fyp.voiceoffline.ui

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import com.fyp.voiceoffline.SttManager

class MainViewModel(app: Application) :
    AndroidViewModel(app), SttManager.Listener {

    var isListening by mutableStateOf(false)
        private set

    var isOfflineModeActive by mutableStateOf(true)
        private set

    var liveTranscription by mutableStateOf("")
        private set

    var detectedIntent by mutableStateOf<String?>(null)
        private set

    var actionStatus by mutableStateOf<String?>(null)
        private set

    var permissionStatusText by mutableStateOf(
        "Microphone permission: not requested yet"
    )
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    val recentCommands = mutableStateListOf<String>()

    val suggestion by mutableStateOf<String?>(null)

    private val stt = SttManager(app, this)

    fun onMicButtonPressed() {
        if (isListening) {
            stt.stopListening()
            isListening = false
        } else {
            errorMessage = null
            liveTranscription = ""
            stt.startListening()
        }
    }

    fun onPermissionResult(granted: Boolean) {
        permissionStatusText =
            if (granted) {
                "Microphone permission: granted"
            } else {
                "Microphone permission: denied"
            }

        if (!granted) {
            errorMessage = "Microphone permission is required."
        }
    }

    override fun onListeningStarted() {
        isListening = true
        errorMessage = null
    }

    override fun onPartialText(text: String) {
        liveTranscription = text
    }

    override fun onFinalText(text: String) {
        liveTranscription = text
        isListening = false
    }

    override fun onError(message: String) {
        errorMessage = message
        isListening = false
    }

    fun recordCompletedCommand(commandText: String) {
        recentCommands.add(0, commandText)

        if (recentCommands.size > 10) {
            recentCommands.removeAt(recentCommands.lastIndex)
        }
    }

    override fun onCleared() {
        super.onCleared()
        stt.destroy()
    }
}
