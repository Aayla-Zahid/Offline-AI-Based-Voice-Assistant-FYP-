package com.fyp.voiceoffline

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import android.os.Handler
import android.os.Looper
import org.json.JSONArray
import org.json.JSONObject
import org.vosk.Model
import org.vosk.Recognizer
import java.io.File

enum class RecognitionMode {
    COMMAND,
    GENERAL
}

class VoskSpeechRecognizer(
    context: Context,
    private val listener: Listener
) {
    interface Listener {
        fun onModelLoaded()
        fun onListeningStarted()
        fun onPartialText(text: String)
        fun onFinalText(text: String)
        fun onError(message: String)
    }

    private val appContext = context.applicationContext
    private val mainHandler = Handler(Looper.getMainLooper())

    @Volatile
    private var model: Model? = null

    @Volatile
    private var isRecording = false

    @Volatile
    private var isLoading = false

    private var audioRecord: AudioRecord? = null
    private var recognitionThread: Thread? = null
    private var recognizer: Recognizer? = null

    private val sampleRate = 16000

    init {
        loadModel()
    }

    private fun loadModel() {
        if (isLoading || model != null) return

        isLoading = true

        Thread {
            try {
                val modelName = "vosk-model-small-en-us-0.15"
                val modelDirectory = File(appContext.filesDir, modelName)
                val readyFile = File(appContext.filesDir, "$modelName.ready")

                if (!readyFile.exists()) {
                    modelDirectory.deleteRecursively()
                    copyAssetFolder(modelName, modelDirectory)
                    readyFile.createNewFile()
                }

                model = Model(modelDirectory.absolutePath)

                mainHandler.post {
                    isLoading = false
                    listener.onModelLoaded()
                }
            } catch (e: Exception) {
                isLoading = false

                mainHandler.post {
                    listener.onError(
                        "Vosk model loading failed: ${e.message}"
                    )
                }
            }
        }.start()
    }

    private fun copyAssetFolder(
        assetPath: String,
        destination: File
    ) {
        val assetManager = appContext.assets
        val files = assetManager.list(assetPath)

        if (files.isNullOrEmpty()) {
            destination.parentFile?.mkdirs()

            assetManager.open(assetPath).use { input ->
                destination.outputStream().use { output ->
                    input.copyTo(output)
                }
            }
        } else {
            destination.mkdirs()

            for (fileName in files) {
                copyAssetFolder(
                    "$assetPath/$fileName",
                    File(destination, fileName)
                )
            }
        }
    }

    private val numberWords = mapOf(
        0 to "zero",
        1 to "one",
        2 to "two",
        3 to "three",
        4 to "four",
        5 to "five",
        6 to "six",
        7 to "seven",
        8 to "eight",
        9 to "nine",
        10 to "ten",
        11 to "eleven",
        12 to "twelve",
        13 to "thirteen",
        14 to "fourteen",
        15 to "fifteen",
        16 to "sixteen",
        17 to "seventeen",
        18 to "eighteen",
        19 to "nineteen",
        20 to "twenty",
        30 to "thirty",
        40 to "forty",
        50 to "fifty"
    )

    private fun createAlarmPhrases(): List<String> {
        val alarmPrefixes = listOf(
            "set alarm for",
            "set an alarm for",
            "create an alarm for"
        )

        val alarmPhrases = mutableListOf<String>()
        val minutePhrases = mutableListOf<String>()

        for (minute in 0..20) {
            minutePhrases.add(numberWords.getValue(minute))
        }

        minutePhrases.add("thirty")
        minutePhrases.add("forty")
        minutePhrases.add("fifty")

        for (minute in 1..9) {
            minutePhrases.add("oh ${numberWords.getValue(minute)}")
        }

        for (hour in 1..12) {
            val hourWord = numberWords.getValue(hour)

            for (minutePhrase in minutePhrases) {
                val timePhrase = "$hourWord $minutePhrase"

                for (prefix in alarmPrefixes) {
                    alarmPhrases.add("$prefix $timePhrase")
                    alarmPhrases.add("$prefix $timePhrase am")
                    alarmPhrases.add("$prefix $timePhrase pm")
                }
            }

            for (prefix in alarmPrefixes) {
                alarmPhrases.add("$prefix $hourWord")
                alarmPhrases.add("$prefix $hourWord am")
                alarmPhrases.add("$prefix $hourWord pm")
            }
        }

        return alarmPhrases
    }

    private fun createCommandGrammar(): String {
        val commands = JSONArray()

        val phrases = mutableSetOf(
            "open youtube",
            "launch youtube",
            "start youtube",

            "open calculator",
            "launch calculator",
            "start calculator",

            "open settings",
            "launch settings",
            "open phone settings",
            "open the settings",

            "open chrome",
            "launch chrome",
            "start chrome",

            "open camera",
            "launch camera",
            "start camera",

            "open gallery",
            "launch gallery",
            "open photos",
            "open my photos",

            "open calendar",
            "launch calendar",
            "open my calendar",

            "go back",
            "navigate back",
            "go to previous screen",

            "what time is it",
            "tell me the time",
            "current time",
            "tell me the current time",

            "set alarm",
            "set an alarm",
            "open alarm",
            "open alarms",

            "set alarm for",
            "set an alarm for",
            "create an alarm for"
        )

        phrases.addAll(createAlarmPhrases())
        phrases.forEach { phrase ->
            commands.put(phrase)
        }

        return commands.toString()
    }

    fun startListening(
        mode: RecognitionMode = RecognitionMode.COMMAND
    ) {
        if (model == null) {
            listener.onError(
                if (isLoading) {
                    "Vosk is still loading. Please wait a moment."
                } else {
                    "Vosk model is not loaded. Restart the app."
                }
            )
            return
        }

        if (isRecording) return

        if (
            appContext.checkSelfPermission(
                Manifest.permission.RECORD_AUDIO
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            listener.onError("Microphone permission is required.")
            return
        }

        val bufferSize = AudioRecord.getMinBufferSize(
            sampleRate,
            AudioFormat.CHANNEL_IN_MONO,
            AudioFormat.ENCODING_PCM_16BIT
        )

        if (bufferSize <= 0) {
            listener.onError("Could not initialize microphone audio.")
            return
        }

        try {
            val record = AudioRecord(
                MediaRecorder.AudioSource.VOICE_RECOGNITION,
                sampleRate,
                AudioFormat.CHANNEL_IN_MONO,
                AudioFormat.ENCODING_PCM_16BIT,
                bufferSize * 2
            )

            if (record.state != AudioRecord.STATE_INITIALIZED) {
                record.release()
                listener.onError("Could not initialize the microphone.")
                return
            }

            val activeModel = model ?: run {
                record.release()
                listener.onError("Vosk model is not available.")
                return
            }

            audioRecord = record

            recognizer = if (mode == RecognitionMode.COMMAND) {
                Recognizer(
                    activeModel,
                    sampleRate.toFloat(),
                    createCommandGrammar()
                )
            } else {
                Recognizer(
                    activeModel,
                    sampleRate.toFloat()
                )
            }

            isRecording = true
            record.startRecording()
            listener.onListeningStarted()

            recognitionThread = Thread {
                recognizeAudio(record, mode)
            }

            recognitionThread?.start()
        } catch (e: Exception) {
            isRecording = false

            audioRecord?.release()
            audioRecord = null

            recognizer?.close()
            recognizer = null

            listener.onError(
                "Could not start speech recognition: ${e.message}"
            )
        }
    }

    private fun recognizeAudio(
        record: AudioRecord,
        mode: RecognitionMode
    ) {
        val buffer = ShortArray(4096)
        val completedSegments = StringBuilder()

        try {
            while (isRecording) {
                val numberOfSamples = record.read(
                    buffer,
                    0,
                    buffer.size
                )

                if (numberOfSamples <= 0) continue

                val activeRecognizer = recognizer ?: break

                val accepted = activeRecognizer.acceptWaveForm(
                    buffer,
                    numberOfSamples
                )

                if (accepted) {
                    val resultJson = activeRecognizer.result
                    val recognizedText = JSONObject(resultJson)
                        .optString("text")
                        .trim()

                    if (recognizedText.isNotEmpty()) {
                        if (mode == RecognitionMode.COMMAND) {
                            mainHandler.post {
                                listener.onFinalText(recognizedText)
                            }

                            break
                        } else {
                            if (completedSegments.isNotEmpty()) {
                                completedSegments.append(" ")
                            }

                            completedSegments.append(recognizedText)

                            val fullText = completedSegments.toString()

                            mainHandler.post {
                                listener.onPartialText(fullText)
                            }
                        }
                    }
                } else {
                    val partialJson = activeRecognizer.partialResult
                    val partialText = JSONObject(partialJson)
                        .optString("partial")
                        .trim()

                    if (partialText.isNotEmpty()) {
                        val displayText = if (
                            mode == RecognitionMode.GENERAL &&
                            completedSegments.isNotEmpty()
                        ) {
                            "${completedSegments} $partialText"
                        } else {
                            partialText
                        }

                        mainHandler.post {
                            listener.onPartialText(displayText)
                        }
                    }
                }
            }

            if (mode == RecognitionMode.GENERAL) {
                val activeRecognizer = recognizer

                if (activeRecognizer != null) {
                    val finalJson = activeRecognizer.finalResult
                    val finalText = JSONObject(finalJson)
                        .optString("text")
                        .trim()

                    if (finalText.isNotEmpty()) {
                        if (completedSegments.isNotEmpty()) {
                            completedSegments.append(" ")
                        }

                        completedSegments.append(finalText)
                    }
                }

                val completeTranscript = completedSegments
                    .toString()
                    .trim()

                if (completeTranscript.isNotEmpty()) {
                    mainHandler.post {
                        listener.onFinalText(completeTranscript)
                    }
                }
            }
        } catch (e: Exception) {
            if (isRecording) {
                mainHandler.post {
                    listener.onError(
                        "Speech recognition failed: ${e.message}"
                    )
                }
            }
        } finally {
            isRecording = false

            try {
                record.stop()
            } catch (_: Exception) {
            }

            record.release()

            if (audioRecord === record) {
                audioRecord = null
            }

            recognizer?.close()
            recognizer = null
        }
    }

    fun stopListening() {
        isRecording = false
    }

    fun close() {
        stopListening()

        recognitionThread?.interrupt()
        recognitionThread = null

        audioRecord?.let { record ->
            try {
                record.stop()
            } catch (_: Exception) {
            }

            record.release()
        }

        audioRecord = null

        recognizer?.close()
        recognizer = null

        model?.close()
        model = null
    }
}