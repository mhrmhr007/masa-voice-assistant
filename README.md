# MASA Voice Assistant

Native Android assistant built with Kotlin and Jetpack Compose.

## Product direction

- Independent project; not coupled to MIDO or other MASA repositories.
- Arabic and English interaction, prioritizing natural Egyptian Arabic.
- Feminine voice is the preferred product direction; the current implementation uses the Android system voice available for the selected language.
- Local-first commands with optional, user-configured cloud AI.
- Device actions are permission-scoped, auditable, and use supported Android APIs.

## Current implementation

- Native Android app scaffold (Kotlin, Compose Material 3).
- Arabic/English chat-style text interface and language selection for speech.
- Allow-listed local intent parser for opening Android Settings and identifying an unsupported device-status request.
- User-initiated speech recognition after an explicit Android microphone permission request.
- Android TextToSpeech output for recognized voice interactions when the selected language is supported.
- Lifecycle cancellation: active listening and speech output stop when the app leaves the foreground.
- Unit tests for intent parsing, command routing, and voice-session state transitions.
- GitHub Actions verification workflow that runs unit tests without packaging an APK.

## Not implemented yet

Wake-word detection, background listening, AI provider integration, persistent memory, reminders, floating overlay, and device diagnostics remain planned work. The app does not perform hidden or continuous microphone capture.

## Engineering specification

See [docs/ENGINEERING_SPEC.md](docs/ENGINEERING_SPEC.md) for architecture, MVP scope, privacy/security requirements, testing strategy, acceptance criteria, and roadmap.

## Development verification

Requirements: JDK 17, Android SDK Platform 35, Build Tools 35.0.0, and Gradle 8.11.1.

Run the non-packaging unit-test verification:

```bash
gradle :app:testDebugUnitTest
```

The repository CI is verification-only. It does not assemble, sign, upload, or distribute APK/AAB files. Package production is blocked until explicit permission from the project owner.

## Security and privacy

The microphone is accessed only after the user presses the voice button and grants Android's runtime permission. Active voice sessions are cancelled when the app leaves the foreground. No raw audio is persisted by the application. Do not commit API keys, signing keys, or local configuration. No root access or permission bypass is required.

## License

Proprietary — all rights reserved unless a separate license is added.
