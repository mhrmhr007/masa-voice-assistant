# MASA Voice Assistant

Native Android voice-assistant foundation built with Kotlin and Jetpack Compose.

## Product direction

- Independent project; not coupled to MIDO or other MASA repositories.
- Arabic and English interaction, prioritizing natural Egyptian Arabic.
- Feminine voice as the default speech persona.
- Hybrid AI architecture: local capabilities first, optional cloud providers behind explicit configuration.
- Floating assistant bubble as a later milestone; core settings and diagnostics remain available in-app.
- Device actions are permission-scoped, auditable, and use supported Android APIs.

## Current implementation

- Native Android app scaffold (Kotlin, Compose Material 3).
- Basic chat-style text interface.
- Explicitly allow-listed local intent parser for opening Android Settings and identifying the currently unsupported device-status request.
- Android Settings launch through the platform intent.
- GitHub Actions workflow for Android debug build and unit tests.

## Not implemented yet

Speech recognition, speech synthesis, wake-word detection, floating overlay, AI provider integration, persistent memory, and device diagnostics are future milestones. The current app does not listen in the background or inspect device data.

## Build requirements

- JDK 17
- Android SDK Platform 35 and Build Tools 35.0.0
- Gradle 8.11.1

Build and test:

```bash
gradle :app:assembleDebug
gradle :app:testDebugUnitTest
```

GitHub Actions runs the same verification on pushes and pull requests targeting `main`.

## Security

No root access is required. Do not commit API keys, signing keys, or local configuration. Request Android permissions only when a feature needs them. Do not implement silent destructive actions or bypass Android platform protections.

## License

Proprietary — all rights reserved unless a separate license is added.
