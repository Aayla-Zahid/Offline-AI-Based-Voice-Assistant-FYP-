package com.fyp.voiceoffline.tts

import android.content.Context
import android.media.AudioAttributes
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.speech.tts.Voice
import android.util.Log
import java.util.Locale
import java.util.UUID

/** The state the TTS module is in. */
enum class TtsStatus {
    NOT_STARTED,
    INITIALIZING,
    READY,
    NO_OFFLINE_VOICE,   // engine works, but no offline voice for our language is installed
    ENGINE_ERROR,       // no TTS engine, or it failed to start
    SHUT_DOWN
}

/** The only thing other modules (like the Command Engine) need to know about. */
interface Speaker {
    fun speak(text: String)
    fun stop()
    fun shutdown()
}

/**
 * Optional listener so other modules can react, for example pausing speech
 * recognition while the assistant is talking. All calls arrive on the main thread.
 */
interface TtsListener {
    fun onStatusChanged(status: TtsStatus, message: String)
    fun onSpeakingStarted()
    fun onSpeakingFinished()
}

/**
 * Offline text-to-speech built on Android's TextToSpeech.
 * It only uses voices that do NOT need the internet.
 *
 * Usage:
 *   val tts = TtsManager(context)
 *   tts.initialize()
 *   tts.speak("Opening YouTube")
 *   ...
 *   tts.shutdown()   // when finished (for example in onDestroy)
 */
class TtsManager(
    context: Context,
    private val locale: Locale = Locale.US
) : Speaker {

    companion object {
        private const val TAG = "TtsManager"
        private const val MAX_PENDING = 5
    }

    private val appContext = context.applicationContext
    private val mainHandler = Handler(Looper.getMainLooper())

    private var engine: TextToSpeech? = null
    private val pendingTexts = ArrayDeque<String>()

    private val lock = Any()
    private var currentUtteranceId: String? = null

    var listener: TtsListener? = null

    @Volatile
    var status: TtsStatus = TtsStatus.NOT_STARTED
        private set

    val isReady: Boolean
        get() = status == TtsStatus.READY

    // ---------------------------------------------------------------- start up

    /** Starts the engine. Safe to call more than once. */
    fun initialize() {
        if (engine != null) return
        setStatus(TtsStatus.INITIALIZING, "Starting text-to-speech engine...")
        engine = TextToSpeech(appContext) { initCode -> onEngineInit(initCode) }
    }

    private fun onEngineInit(initCode: Int) {
        val tts = engine
        if (initCode != TextToSpeech.SUCCESS || tts == null) {
            setStatus(
                TtsStatus.ENGINE_ERROR,
                "The text-to-speech engine failed to start (code $initCode). " +
                        "Is a TTS engine installed on this phone?"
            )
            return
        }

        val voice = findBestOfflineVoice(tts)
        if (voice == null) {
            setStatus(
                TtsStatus.NO_OFFLINE_VOICE,
                "No offline voice for $locale is installed. On the phone open " +
                        "Settings > Text-to-speech output > Google engine settings > Install voice data."
            )
            return
        }

        val voiceResult = tts.setVoice(voice)
        if (voiceResult == TextToSpeech.ERROR) {
            setStatus(TtsStatus.ENGINE_ERROR, "Could not select the voice ${voice.name}.")
            return
        }

        tts.setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_ASSISTANT)
                .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                .build()
        )
        tts.setOnUtteranceProgressListener(progressListener)

        setStatus(
            TtsStatus.READY,
            "Offline voice ready: ${voice.name} (engine: ${tts.defaultEngine})"
        )
        flushPending()
    }

    // ------------------------------------------------------------ offline voices

    /** All voices that are installed and do not need the internet. */
    private fun installedOfflineVoices(tts: TextToSpeech): List<Voice> {
        val allVoices: Set<Voice> = try {
            tts.voices ?: emptySet()
        } catch (e: Exception) {
            Log.e(TAG, "Could not read the voice list", e)
            emptySet()
        }
        return allVoices.filter { voice ->
            !voice.isNetworkConnectionRequired &&
                    voice.features?.contains(TextToSpeech.Engine.KEY_FEATURE_NOT_INSTALLED) != true
        }
    }

    private fun findBestOfflineVoice(tts: TextToSpeech): Voice? {
        return installedOfflineVoices(tts)
            .filter { voice ->
                voice.locale.language == locale.language &&
                        (locale.country.isEmpty() || voice.locale.country == locale.country)
            }
            .maxByOrNull { it.quality }
    }

    /** Names of the offline voices found (handy for the test screen). */
    fun offlineVoiceNames(): List<String> {
        val tts = engine ?: return emptyList()
        return installedOfflineVoices(tts).map { "${it.name} (${it.locale})" }
    }

    // ----------------------------------------------------------------- speaking

    override fun speak(text: String) {
        val cleaned = text.trim()
        if (cleaned.isEmpty()) return
        val safeText = cleaned.take(TextToSpeech.getMaxSpeechInputLength())

        when (status) {
            TtsStatus.READY -> speakNow(safeText)
            TtsStatus.NOT_STARTED -> {
                addPending(safeText)
                initialize()
            }
            TtsStatus.INITIALIZING -> addPending(safeText)
            TtsStatus.NO_OFFLINE_VOICE,
            TtsStatus.ENGINE_ERROR,
            TtsStatus.SHUT_DOWN ->
                Log.w(TAG, "speak() ignored because status is $status")
        }
    }

    private fun addPending(text: String) {
        if (pendingTexts.size >= MAX_PENDING) pendingTexts.removeFirst()
        pendingTexts.addLast(text)
    }

    private fun flushPending() {
        // Only the newest waiting sentence is spoken (QUEUE_FLUSH would cut the others off anyway).
        val last = pendingTexts.lastOrNull()
        pendingTexts.clear()
        if (last != null) speakNow(last)
    }

    private fun speakNow(text: String) {
        val tts = engine ?: return
        val id = UUID.randomUUID().toString()
        synchronized(lock) { currentUtteranceId = id }

        val result = tts.speak(text, TextToSpeech.QUEUE_FLUSH, Bundle(), id)
        if (result == TextToSpeech.ERROR) {
            Log.e(TAG, "speak() failed")
            synchronized(lock) { currentUtteranceId = null }
        }
    }

    /** Stops speaking immediately and forgets any waiting sentences. */
    override fun stop() {
        pendingTexts.clear()
        val wasSpeaking = synchronized(lock) {
            val speaking = currentUtteranceId != null
            currentUtteranceId = null
            speaking
        }
        engine?.stop()
        if (wasSpeaking) postFinished()
    }

    /** Releases the engine. Call this when you are completely done (for example onDestroy). */
    override fun shutdown() {
        stop()
        engine?.shutdown()
        engine = null
        setStatus(TtsStatus.SHUT_DOWN, "Text-to-speech shut down.")
    }

    // ----------------------------------------------------------- voice settings

    /** 1.0 is normal speed. Call after the status is READY. */
    fun setSpeechRate(rate: Float) {
        engine?.setSpeechRate(rate.coerceIn(0.5f, 2.0f))
    }

    /** 1.0 is normal pitch. Call after the status is READY. */
    fun setPitch(pitch: Float) {
        engine?.setPitch(pitch.coerceIn(0.5f, 2.0f))
    }

    // ------------------------------------------------------ progress callbacks

    private val progressListener = object : UtteranceProgressListener() {
        override fun onStart(utteranceId: String?) {
            val isCurrent = synchronized(lock) { utteranceId != null && utteranceId == currentUtteranceId }
            if (isCurrent) postStarted()
        }

        override fun onDone(utteranceId: String?) {
            finishIfCurrent(utteranceId)
        }

        override fun onStop(utteranceId: String?, interrupted: Boolean) {
            finishIfCurrent(utteranceId)
        }

        @Deprecated("Deprecated in Java")
        override fun onError(utteranceId: String?) {
            Log.e(TAG, "Speech error for $utteranceId")
            finishIfCurrent(utteranceId)
        }

        override fun onError(utteranceId: String?, errorCode: Int) {
            Log.e(TAG, "Speech error $errorCode for $utteranceId")
            finishIfCurrent(utteranceId)
        }
    }

    /** Only the sentence we are currently waiting for may end the "speaking" state. */
    private fun finishIfCurrent(utteranceId: String?) {
        val shouldNotify = synchronized(lock) {
            if (utteranceId != null && utteranceId == currentUtteranceId) {
                currentUtteranceId = null
                true
            } else {
                false
            }
        }
        if (shouldNotify) postFinished()
    }

    // --------------------------------------------------- tell the listener

    private fun setStatus(newStatus: TtsStatus, message: String) {
        status = newStatus
        Log.i(TAG, "$newStatus: $message")
        mainHandler.post { listener?.onStatusChanged(newStatus, message) }
    }

    private fun postStarted() {
        mainHandler.post { listener?.onSpeakingStarted() }
    }

    private fun postFinished() {
        mainHandler.post { listener?.onSpeakingFinished() }
    }
}