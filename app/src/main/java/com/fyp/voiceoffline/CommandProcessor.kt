package com.fyp.voiceoffline

enum class CommandAction {
    OPEN_YOUTUBE,
    OPEN_CALCULATOR,
    OPEN_SETTINGS,
    OPEN_CHROME,
    OPEN_CAMERA,
    OPEN_GALLERY,
    OPEN_CALENDAR,
    SET_ALARM,
    GO_BACK,
    GET_TIME,
    UNKNOWN
}

data class CommandResult(
    val action: CommandAction,
    val response: String,
    val alarmHour: Int? = null,
    val alarmMinute: Int? = null
)

class CommandProcessor {

    fun processCommand(recognizedText: String): CommandResult {
        val command = recognizedText
            .lowercase()
            .trim()
            .replace(Regex("[^a-z0-9: ]"), "")
            .replace(Regex("\\s+"), " ")

        val alarmCommand = Regex(
            """(?:set|create) (?:an )?alarm(?: for)? (.+)"""
        ).matchEntire(command)

        if (alarmCommand != null) {
            val timeText = alarmCommand.groupValues[1].trim()
            val parsedTime = parseAlarmTime(timeText)

            if (parsedTime != null) {
                return CommandResult(
                    action = CommandAction.SET_ALARM,
                    response = "Setting an alarm.",
                    alarmHour = parsedTime.first,
                    alarmMinute = parsedTime.second
                )
            }

            return CommandResult(
                action = CommandAction.UNKNOWN,
                response = "Please say a valid alarm time, such as seven thirty AM."
            )
        }

        return when (command) {
            "open youtube", "launch youtube", "start youtube" ->
                CommandResult(CommandAction.OPEN_YOUTUBE, "Opening YouTube.")

            "open calculator", "launch calculator", "start calculator" ->
                CommandResult(CommandAction.OPEN_CALCULATOR, "Opening Calculator.")

            "open settings", "launch settings", "open phone settings", "open the settings" ->
                CommandResult(CommandAction.OPEN_SETTINGS, "Opening Settings.")

            "open chrome", "launch chrome", "start chrome" ->
                CommandResult(CommandAction.OPEN_CHROME, "Opening Chrome.")

            "open camera", "launch camera", "start camera" ->
                CommandResult(CommandAction.OPEN_CAMERA, "Opening Camera.")

            "open gallery", "launch gallery", "open photos", "open my photos" ->
                CommandResult(CommandAction.OPEN_GALLERY, "Opening Gallery.")

            "open calendar", "launch calendar", "open my calendar" ->
                CommandResult(CommandAction.OPEN_CALENDAR, "Opening Calendar.")

            "set alarm", "set an alarm", "open alarm", "open alarms" ->
                CommandResult(
                    CommandAction.SET_ALARM,
                    "Please say a time, such as set an alarm for seven AM."
                )

            "go back", "navigate back", "go to previous screen" ->
                CommandResult(CommandAction.GO_BACK, "Going back.")

            "what time is it", "tell me the time", "current time",
            "tell me the current time" ->
                CommandResult(CommandAction.GET_TIME, "The current time is...")

            else ->
                CommandResult(
                    CommandAction.UNKNOWN,
                    "Sorry, I didn't understand that command."
                )
        }
    }

    private fun parseAlarmTime(text: String): Pair<Int, Int>? {
        val timePattern = Regex(
            """^(.+?)(?:\s*(am|pm))?$"""
        )
        val match = timePattern.matchEntire(text) ?: return null

        val timePart = match.groupValues[1].trim()
        val period = match.groupValues[2]

        val digitTime = Regex("""^(\d{1,2})(?::(\d{2})| (\d{2}))?$""")
            .matchEntire(timePart)

        val hour: Int
        val minute: Int

        if (digitTime != null) {
            hour = digitTime.groupValues[1].toIntOrNull() ?: return null
            minute = (digitTime.groupValues[2]
                .ifEmpty { digitTime.groupValues[3] }
                .ifEmpty { "0" }).toIntOrNull() ?: return null
        } else {
            val words = timePart.split(" ").filter { it.isNotBlank() }
            if (words.isEmpty()) return null

            val parsed = parseSpokenTime(words) ?: return null
            hour = parsed.first
            minute = parsed.second
        }

        if (hour !in 1..12 || minute !in 0..59) return null

        val hour24 = when {
            period == "am" && hour == 12 -> 0
            period == "pm" && hour != 12 -> hour + 12
            else -> hour
        }

        return Pair(hour24, minute)
    }

    private fun parseSpokenTime(words: List<String>): Pair<Int, Int>? {
        val numberWords = mapOf(
            "zero" to 0, "oh" to 0,
            "one" to 1, "two" to 2, "three" to 3,
            "four" to 4, "five" to 5, "six" to 6,
            "seven" to 7, "eight" to 8, "nine" to 9,
            "ten" to 10, "eleven" to 11, "twelve" to 12,
            "thirteen" to 13, "fourteen" to 14,
            "fifteen" to 15, "sixteen" to 16,
            "seventeen" to 17, "eighteen" to 18,
            "nineteen" to 19, "twenty" to 20,
            "thirty" to 30, "forty" to 40,
            "fifty" to 50
        )

        if (words.size == 1) {
            val number = numberWords[words[0]] ?: return null
            return Pair(number, 0)
        }

        if (words.size == 2) {
            val first = numberWords[words[0]] ?: return null
            val second = numberWords[words[1]] ?: return null

            // Examples: "seven thirty" = 7:30, "seven fifteen" = 7:15.
            if (first in 1..12 && second in 0..59) {
                return Pair(first, second)
            }
        }

        if (words.size == 3 && words[1] == "oh") {
            val hour = numberWords[words[0]] ?: return null
            val minute = numberWords[words[2]] ?: return null
            if (hour in 1..12 && minute in 0..9) {
                return Pair(hour, minute)
            }
        }

        return null
    }
}