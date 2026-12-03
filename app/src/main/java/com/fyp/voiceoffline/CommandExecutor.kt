package com.fyp.voiceoffline

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.AlarmClock
import android.provider.Settings
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class CommandExecutor(
    private val context: Context
) {

    fun execute(
        action: CommandAction,
        alarmHour: Int? = null,
        alarmMinute: Int? = null
    ): String? {

        return when (action) {
            CommandAction.OPEN_YOUTUBE -> openYouTube()
            CommandAction.OPEN_CALCULATOR -> openCalculator()
            CommandAction.OPEN_SETTINGS -> openSettings()
            CommandAction.OPEN_CHROME -> openChrome()
            CommandAction.OPEN_CAMERA -> openCamera()
            CommandAction.OPEN_GALLERY -> openGallery()
            CommandAction.OPEN_CALENDAR -> openCalendar()

            CommandAction.SET_ALARM -> {
                if (alarmHour != null && alarmMinute != null) {
                    setAlarm(alarmHour, alarmMinute)
                } else {
                    "Please say a time, such as set an alarm for 7 AM."
                }
            }

            CommandAction.GET_TIME -> getCurrentTime()

            // Go Back is handled by MainViewModel and MainActivity.
            CommandAction.GO_BACK -> null

            CommandAction.UNKNOWN -> null
        }
    }

    private fun openYouTube(): String {
        return try {
            val intent = Intent(Intent.ACTION_VIEW).apply {
                data = Uri.parse("https://www.youtube.com")
                setPackage("com.google.android.youtube")
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }

            context.startActivity(intent)
            "Opening YouTube."
        } catch (e: Exception) {
            "YouTube could not be opened. Please check whether it is installed."
        }
    }

    // Calculator code is intentionally unchanged.
    private fun openCalculator(): String {
        return try {
            val intent = Intent(Intent.ACTION_MAIN).apply {
                addCategory(Intent.CATEGORY_APP_CALCULATOR)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }

            context.startActivity(intent)
            "Opening Calculator."
        } catch (e: Exception) {
            "Could not open the Calculator app on this device."
        }
    }

    private fun openSettings(): String {
        return try {
            val intent = Intent(Settings.ACTION_SETTINGS).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }

            context.startActivity(intent)
            "Opening Settings."
        } catch (e: Exception) {
            "Could not open Settings on this device."
        }
    }

    private fun openChrome(): String {
        return try {
            val intent = Intent(
                Intent.ACTION_VIEW,
                Uri.parse("https://www.google.com")
            ).apply {
                setPackage("com.android.chrome")
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }

            context.startActivity(intent)
            "Opening Chrome."
        } catch (e: Exception) {
            "Chrome could not be opened. Please check whether it is installed."
        }
    }

    private fun openCamera(): String {
        return try {
            val intent = Intent(
                "android.media.action.IMAGE_CAPTURE"
            ).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }

            context.startActivity(intent)
            "Opening Camera."
        } catch (e: Exception) {
            "Could not open the Camera app on this device."
        }
    }

    private fun openGallery(): String {
        return try {
            val intent = Intent(Intent.ACTION_GET_CONTENT).apply {
                type = "image/*"
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }

            context.startActivity(
                Intent.createChooser(intent, "Select a photo")
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            )

            "Opening Gallery."
        } catch (e: Exception) {
            "Could not open Gallery on this device."
        }
    }

    private fun openCalendar(): String {
        return try {
            val intent = Intent(Intent.ACTION_MAIN).apply {
                addCategory(Intent.CATEGORY_APP_CALENDAR)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }

            context.startActivity(intent)
            "Opening Calendar."
        } catch (e: Exception) {
            "Could not open the Calendar app on this device."
        }
    }

    private fun setAlarm(hour: Int, minute: Int): String {
        return try {
            val intent = Intent(AlarmClock.ACTION_SET_ALARM).apply {
                putExtra(AlarmClock.EXTRA_HOUR, hour)
                putExtra(AlarmClock.EXTRA_MINUTES, minute)
                putExtra(AlarmClock.EXTRA_MESSAGE, "Voice Assistant Alarm")
                putExtra(AlarmClock.EXTRA_SKIP_UI, false)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }

            context.startActivity(intent)

            val displayTime = SimpleDateFormat(
                "h:mm a",
                Locale.getDefault()
            ).format(
                java.util.Calendar.getInstance().apply {
                    set(java.util.Calendar.HOUR_OF_DAY, hour)
                    set(java.util.Calendar.MINUTE, minute)
                }.time
            )

            "Opening alarm setup for $displayTime."
        } catch (e: Exception) {
            "Could not open the alarm screen on this device."
        }
    }

    private fun getCurrentTime(): String {
        val formatter = SimpleDateFormat(
            "h:mm a",
            Locale.getDefault()
        )

        val currentTime = formatter.format(Date())

        return "The current time is $currentTime."
    }
}