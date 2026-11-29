package com.fyp.voiceoffline

import android.content.Context
import android.os.Handler
import android.os.Looper
import org.vosk.Model
import java.io.File
import java.io.IOException

class VoskSpeechRecognizer(context: Context) {

    private val appContext = context.applicationContext

    private var model: Model? = null

    private val mainHandler = Handler(Looper.getMainLooper())

    fun loadModel(onResult: (Boolean, String) -> Unit) {

        Thread {

            try {
                // Step 1: Get the model directory
                val modelName = "vosk-model-small-en-us-0.15"

                val modelDirectory = File(
                    appContext.filesDir,
                    modelName
                )

                val readyFile = File(
                    appContext.filesDir,
                    "$modelName.ready"
                )

                // Step 2: Copy the model from assets
                // into internal storage if needed
                if (!readyFile.exists()) {

                    modelDirectory.deleteRecursively()

                    copyAssetFolder(
                        modelName,
                        modelDirectory
                    )

                    readyFile.createNewFile()
                }

                // Step 3: Load the model
                model = Model(modelDirectory.absolutePath)

                // Step 4: Report success
                mainHandler.post {
                    onResult(
                        true,
                        "Vosk model loaded successfully!"
                    )
                }

            } catch (e: Exception) {

                mainHandler.post {
                    onResult(
                        false,
                        "Model loading failed: ${e.message}"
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

    fun close() {
        model?.close()
        model = null
    }
}

