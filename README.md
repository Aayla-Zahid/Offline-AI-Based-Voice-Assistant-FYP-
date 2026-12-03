# VoiceDroid — Offline Voice-Controlled Android Assistant

**A Fully Offline Voice-Controlled Automation Layer for Android with Adaptive Personalization**

## 1. Project Overview

VoiceDroid is an Android-based voice assistant designed to allow users to interact with their smartphones using voice commands instead of relying entirely on touch-based navigation.

The application aims to provide a privacy-focused and accessible experience by processing voice input locally on the device without depending on an internet connection.

Users can speak commands such as:

- "Open YouTube"
- "Open Settings"
- "Open Camera"
- "Set an alarm for 7 AM"
- "What time is it?"

VoiceDroid uses offline speech recognition to convert spoken input into text, a rule-based command engine to identify the intended action, and Android functionality to execute supported commands.

The long-term goal is to extend the assistant with offline text-to-speech, a local language model, and adaptive personalization.

## 2. Project Objectives

- Develop an offline voice-controlled Android application.
- Implement speech recognition using a locally stored model.
- Convert recognized speech into meaningful commands.
- Execute supported smartphone operations through Android APIs and intents.
- Provide a simple and accessible graphical interface.
- Integrate offline text-to-speech for spoken responses.
- Explore local language models for more flexible command understanding.
- Develop adaptive personalization based on local usage patterns.

## 3. Technologies Used

| Technology | Purpose |
|---|---|
| Kotlin | Primary development language |
| Android Studio | Android development environment |
| Jetpack Compose | User interface |
| Vosk | Offline Speech-to-Text |
| Android SDK | Android application integration |
| Android Intents | Executing supported Android actions |
| Git & GitHub | Version control and collaboration |

## 4. System Architecture

VoiceDroid follows a modular architecture consisting of the following components:

1. **Graphical User Interface (GUI):** Allows users to interact with the assistant and view recognized speech, commands, and execution results.
2. **Speech-to-Text (STT):** Converts spoken input into text using the offline Vosk engine.
3. **Voice Command Engine:** Processes recognized text and identifies the corresponding predefined action using rule-based matching.
4. **Command Execution Layer:** Uses Android intents and supported APIs to perform the requested operations.
5. **Text-to-Speech (TTS):** Planned component for providing spoken responses.
6. **Local Language Model (SLM/NLU):** Planned component for understanding different natural-language expressions.
7. **Adaptive Personalization:** Planned component for learning from local usage patterns and providing relevant suggestions.

## 5. Current Implementation Progress

Development is being carried out in phases.

### Phase 1 — Android Project Setup and GUI Foundation

**Status: Implemented**

- Android project setup using Kotlin.
- Jetpack Compose integration.
- Initial application architecture.
- GUI development and navigation.
- GitHub version control setup.

### Phase 2 — Offline Speech-to-Text (STT)

**Status: Implemented and tested**

- Integrated Vosk for offline speech recognition.
- Added the locally stored speech recognition model.
- Implemented microphone interaction.
- Converted spoken input into text.
- Displayed recognized speech in the application.
- Tested speech recognition on a real Android device.
- Verified offline operation, including testing in airplane mode.

### Phase 3 — Voice Command Engine

**Status: Implemented and tested**

- Developed a rule-based command processing component.
- Matched recognized speech against predefined commands.
- Mapped recognized phrases to corresponding actions.
- Implemented command parameter extraction for supported operations, including alarm times.
- Integrated Android intents for supported application and system operations.
- Displayed detected commands and execution results.

The current command engine supports predefined voice commands. More flexible natural-language understanding will be introduced in a later phase.

### Phase 4 — Offline Text-to-Speech (TTS)

**Status: Planned**

- Integrate an on-device TTS engine.
- Convert assistant responses into spoken audio.
- Provide spoken command confirmations.
- Test speech output without internet connectivity.

### Phase 5 — Local Language Model / NLU

**Status: Planned**

- Explore suitable lightweight language models.
- Integrate local inference.
- Improve understanding of different command expressions.
- Identify user intentions from natural-language input.
- Connect interpreted commands to the execution layer.

### Phase 6 — GUI Development and Refinement

**Status: In progress**

- Continue improving the redesigned graphical interface.
- Refine application navigation.
- Connect interface components with implemented functionality.
- Improve accessibility and visual consistency.
- Integrate future components into the interface.

### Phase 7 — Adaptive Personalization

**Status: Planned**

- Record supported command usage locally.
- Identify frequently used applications and commands.
- Analyze usage patterns.
- Provide personalized suggestions.
- Store relevant usage information locally.

### Phase 8 — Integration and Testing

**Status: Upcoming**

- Integrate all application components.
- Test complete voice interaction workflows.
- Verify offline functionality.
- Test compatibility and reliability.
- Evaluate usability and performance.

## 6. Currently Supported Voice Commands

| Voice Command | Intended Function |
|---|---|
| Open YouTube | Launch YouTube |
| Open Calculator | Launch calculator (currently requires further improvement) |
| Open Settings | Open Android Settings |
| Open Chrome | Launch Chrome |
| Open Camera | Open Camera |
| Open Gallery | Display photo selection interface |
| Open Calendar | Launch Calendar |
| Set an alarm for 7 AM | Request alarm creation |
| What time is it? | Retrieve and display current time |
| Go back | Navigate back within supported application navigation |

**Note:** Command availability and execution may depend on installed applications, Android versions, and device-specific restrictions.

## 7. Offline Functionality and Privacy

Offline operation is a central objective of VoiceDroid.

The current speech recognition component uses a locally stored Vosk model, allowing users to perform speech recognition without an internet connection.

The command engine processes recognized text locally and uses Android-supported functionality to execute commands.

Future language understanding and speech response components are also intended to operate locally.

The project aims to minimize dependence on cloud-based processing and provide a privacy-focused voice interaction experience.

## 8. Future Development

Future development will focus on:

- Offline text-to-speech integration.
- Local SLM/NLU integration.
- More flexible natural-language command understanding.
- Adaptive personalization.
- Expanded voice command support.
- Improved GUI and accessibility.
- Complete system integration and testing.

## 9. Project Limitations

- Some commands depend on applications installed on the device.
- Android system operations may require specific permissions.
- Device manufacturers and Android versions may affect command compatibility.
- The current command engine primarily supports predefined phrases.
- Calculator launching requires further improvement.
- General navigation outside the application is not guaranteed.

## 10. Conclusion

VoiceDroid aims to demonstrate how offline speech recognition, voice command processing, and Android system integration can be combined to create a practical voice-controlled smartphone assistant.

The current implementation establishes the foundation through working offline speech recognition and a rule-based command engine.

Future development will introduce spoken responses, local natural-language understanding, and adaptive personalization to make VoiceDroid a more intelligent and accessible offline assistant.

---

**Project:** VoiceDroid  
**Platform:** Android  
**Language:** Kotlin  
**UI Framework:** Jetpack Compose  
**Development Environment:** Android Studio
