package com.fyp.voiceoffline.ui

import android.Manifest
import android.app.Application
import android.content.pm.PackageManager
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.content.ContextCompat
import androidx.lifecycle.AndroidViewModel
import com.fyp.voiceoffline.CommandAction
import com.fyp.voiceoffline.CommandExecutor
import com.fyp.voiceoffline.CommandProcessor
import com.fyp.voiceoffline.RecognitionMode
import com.fyp.voiceoffline.VoskSpeechRecognizer
import com.fyp.voiceoffline.tts.TtsManager

class MainViewModel(app: Application) :
    AndroidViewModel(app),
    VoskSpeechRecognizer.Listener {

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

    var recognitionMode by mutableStateOf(RecognitionMode.COMMAND)
        private set

    val recentCommands = mutableStateListOf<String>()

    val suggestion = mutableStateOf<String?>(null)

    private val commandProcessor = CommandProcessor()
    private val commandExecutor = CommandExecutor(app)

    private var goBackHandler: (() -> String)? = null

    private val stt = VoskSpeechRecognizer(
        app,
        this
    )
    private val voiceReplies = TtsManager(
        app
    )

    fun setGoBackHandler(handler: () -> String) {
        goBackHandler = handler
    }

    // Renamed to avoid clashing with the automatic setter for recognitionMode.
    fun updateRecognitionMode(mode: RecognitionMode) {
        if (recognitionMode == mode) return

        if (isListening) {
            stt.stopListening()
            isListening = false
        }

        recognitionMode = mode
        liveTranscription = ""
        detectedIntent = null
        errorMessage = null

        actionStatus = if (mode == RecognitionMode.COMMAND) {
            "Command Mode selected. Speak a supported command."
        } else {
            "General Speech Mode selected. Speak naturally; no action will be executed."
        }
    }

    fun onMicButtonPressed() {
        if (isListening) {
            stt.stopListening()
            isListening = false
        } else {
            errorMessage = null
            liveTranscription = ""
            detectedIntent = null
            actionStatus = null

            val permissionGranted = ContextCompat.checkSelfPermission(
                getApplication(),
                Manifest.permission.RECORD_AUDIO
            ) == PackageManager.PERMISSION_GRANTED

            if (!permissionGranted) {
                errorMessage = "Microphone permission is required."
                return
            }

            stt.startListening(recognitionMode)
        }
    }

    fun onPermissionResult(granted: Boolean) {
        permissionStatusText = if (granted) {
            "Microphone permission: granted"
        } else {
            "Microphone permission: denied"
        }

        if (!granted) {
            errorMessage = "Microphone permission is required."
        }
    }

    override fun onModelLoaded() {
        isOfflineModeActive = true
        actionStatus = "Offline speech recognition is ready."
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

        if (recognitionMode == RecognitionMode.GENERAL) {
            detectedIntent = null
            actionStatus = "Transcription complete. No action was executed."
            return
        }

        val result = commandProcessor.processCommand(text)
        detectedIntent = result.action.name

        val executionResponse =
            if (result.action == CommandAction.GO_BACK) {
                goBackHandler?.invoke()
                    ?: "Go Back is not available right now."
            } else {
                commandExecutor.execute(
                    action = result.action,
                    alarmHour = result.alarmHour,
                    alarmMinute = result.alarmMinute
                )
            }

        actionStatus = executionResponse ?: result.response
        voiceReplies.speak(actionStatus ?: "")
        recordCompletedCommand(text)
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
        stt.close()
        voiceReplies.shutdown()
    }
}