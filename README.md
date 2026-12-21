# MASA Voice Assistant

Native Android assistant foundation built with Kotlin and Jetpack Compose.

## Product direction

- Independent project; not coupled to MIDO or other MASA repositories.
- Arabic and English interaction, prioritizing natural Egyptian Arabic.
- Feminine voice as the preferred speech persona when available.
- Local-first commands with optional, user-configured cloud AI.
- Device actions are permission-scoped, auditable, and use supported Android APIs.

## Current implementation

- Native Android app scaffold (Kotlin, Compose Material 3).
- Basic chat-style text interface.
- Allow-listed local intent parser for opening Android Settings and identifying an unsupported device-status request.
- Unit tests for supported parser behavior.
- GitHub Actions verification workflow that runs unit tests without packaging an APK.

## Not implemented yet

Speech recognition, speech synthesis, wake-word detection, floating overlay, AI provider integration, persistent memory, reminders, and device diagnostics remain planned work. The current app does not listen in the background or inspect device data.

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

No root access is required. Do not commit API keys, signing keys, or local configuration. Request Android permissions only when an implemented feature needs them. Microphone capture must be user-initiated and visible; hidden listening and permission bypasses are prohibited.

## License

Proprietary — all rights reserved unless a separate license is added.
