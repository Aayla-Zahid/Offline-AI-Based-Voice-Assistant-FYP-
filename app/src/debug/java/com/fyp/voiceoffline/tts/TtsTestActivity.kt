package com.fyp.voiceoffline.tts

import android.app.Activity
import android.graphics.Typeface
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

/**
 * DEBUG-ONLY screen for testing TtsManager on its own.
 * It does not use the microphone, Vosk, the Command Engine or the main UI.
 */
class TtsTestActivity : Activity(), TtsListener {

    private lateinit var tts: TtsManager
    private lateinit var statusText: TextView
    private lateinit var speakingText: TextView
    private lateinit var voicesText: TextView
    private lateinit var input: EditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        buildScreen()

        tts = TtsManager(this)
        tts.listener = this
        tts.initialize()
    }

    override fun onDestroy() {
        tts.listener = null
        tts.shutdown()
        super.onDestroy()
    }

    // ---- TtsListener (always called on the main thread) ----

    override fun onStatusChanged(status: TtsStatus, message: String) {
        statusText.text = "Status: $status\n$message"
        if (status == TtsStatus.READY) showVoices()
    }

    override fun onSpeakingStarted() {
        speakingText.text = "Speaking: YES"
    }

    override fun onSpeakingFinished() {
        speakingText.text = "Speaking: no"
    }

    // ---- Screen ----

    private fun showVoices() {
        val names = tts.offlineVoiceNames()
        voicesText.text = if (names.isEmpty()) {
            "No offline voices found."
        } else {
            "Offline voices (${names.size}):\n" + names.joinToString("\n")
        }
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()

    private fun addButton(parent: LinearLayout, label: String, onClick: () -> Unit) {
        val button = Button(this)
        button.text = label
        button.setAllCaps(false)
        button.setOnClickListener { onClick() }
        parent.addView(button)
    }

    private fun buildScreen() {
        val root = LinearLayout(this)
        root.orientation = LinearLayout.VERTICAL
        root.setPadding(dp(16), dp(24), dp(16), dp(24))

        val title = TextView(this)
        title.text = "TTS test screen (debug only)"
        title.textSize = 20f
        title.setTypeface(null, Typeface.BOLD)
        root.addView(title)

        statusText = TextView(this)
        statusText.text = "Status: starting..."
        statusText.textSize = 15f
        statusText.setPadding(0, dp(12), 0, 0)
        root.addView(statusText)

        speakingText = TextView(this)
        speakingText.text = "Speaking: no"
        speakingText.textSize = 15f
        speakingText.setPadding(0, dp(8), 0, dp(8))
        root.addView(speakingText)

        input = EditText(this)
        input.setText("Opening YouTube")
        input.hint = "Type something to say"
        root.addView(input)

        addButton(root, "Speak") { tts.speak(input.text.toString()) }
        addButton(root, "Stop") { tts.stop() }
        addButton(root, "Say: Opening YouTube") { tts.speak("Opening YouTube") }
        addButton(root, "Say: Opening Settings") { tts.speak("Opening Settings") }
        addButton(root, "Say: The time is 10:30 AM") { tts.speak("The time is 10:30 AM") }
        addButton(root, "Say a long sentence (then press Stop)") {
            tts.speak(
                "This is a longer test sentence. It keeps going for a while, " +
                        "so you have time to press the stop button in the middle of it."
            )
        }
        addButton(root, "Speak twice quickly (2nd replaces 1st)") {
            tts.speak("This first sentence should be cut off.")
            tts.speak("The second sentence replaces the first one.")
        }
        addButton(root, "Refresh offline voice list") { showVoices() }

        voicesText = TextView(this)
        voicesText.textSize = 13f
        voicesText.setPadding(0, dp(12), 0, 0)
        root.addView(voicesText)

        val scroll = ScrollView(this)
        scroll.addView(root)
        setContentView(scroll)
    }
}