
package com.fyp.voiceoffline

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer

class SttManager(
    private val context: Context,
    private val listener: Listener
) {

    interface Listener {
        fun onListeningStarted()
        fun onPartialText(text: String)
        fun onFinalText(text: String)
        fun onError(message: String)
    }

    private var recognizer: SpeechRecognizer? = null

    private val intent = Intent(
        RecognizerIntent.ACTION_RECOGNIZE_SPEECH
    ).apply {
        putExtra(
            RecognizerIntent.EXTRA_LANGUAGE_MODEL,
            RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
        )

        // Temporarily use English (UK)
        putExtra(
            RecognizerIntent.EXTRA_LANGUAGE,
            "en-GB"
        )

        // Temporary test: allow online recognition
        putExtra(
            RecognizerIntent.EXTRA_PREFER_OFFLINE,
            false
        )

        putExtra(
            RecognizerIntent.EXTRA_PARTIAL_RESULTS,
            true
        )
    }

    fun startListening() {

        if (recognizer == null) {

            recognizer =
                SpeechRecognizer.createSpeechRecognizer(context)

            recognizer?.setRecognitionListener(
                object : RecognitionListener {

                    override fun onReadyForSpeech(
                        params: Bundle?
                    ) {
                        listener.onListeningStarted()
                    }

                    override fun onPartialResults(
                        results: Bundle?
                    ) {
                        results?.getStringArrayList(
                            SpeechRecognizer.RESULTS_RECOGNITION
                        )?.firstOrNull()?.let {
                            listener.onPartialText(it)
                        }
                    }

                    override fun onResults(
                        results: Bundle?
                    ) {
                        results?.getStringArrayList(
                            SpeechRecognizer.RESULTS_RECOGNITION
                        )?.firstOrNull()?.let {
                            listener.onFinalText(it)
                        }
                    }

                    override fun onError(error: Int) {

                        listener.onError(
                            when (error) {

                                SpeechRecognizer.ERROR_NO_MATCH ->
                                    "Couldn't understand, please try again"

                                SpeechRecognizer.ERROR_SPEECH_TIMEOUT ->
                                    "No speech detected"

                                SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS ->
                                    "Microphone permission missing"

                                SpeechRecognizer.ERROR_RECOGNIZER_BUSY ->
                                    "Recognizer busy"

                                SpeechRecognizer.ERROR_LANGUAGE_UNAVAILABLE ->
                                    "English (UK) is unavailable"

                                else ->
                                    "Speech error ($error)"
                            }
                        )
                    }

                    override fun onBeginningOfSpeech() {}

                    override fun onRmsChanged(
                        rmsdB: Float
                    ) {}

                    override fun onBufferReceived(
                        buffer: ByteArray?
                    ) {}

                    override fun onEndOfSpeech() {}

                    override fun onEvent(
                        eventType: Int,
                        params: Bundle?
                    ) {}
                }
            )
        }

        recognizer?.startListening(intent)
    }

    fun stopListening() {
        recognizer?.stopListening()
    }

    fun destroy() {
        recognizer?.destroy()
        recognizer = null
    }
}
