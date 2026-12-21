# MASA Voice Assistant — Engineering Specification

**Status:** Living engineering specification  
**Repository:** `mhrmhr007/masa-voice-assistant`  
**Platform:** Native Android (Kotlin, Jetpack Compose)  
**Current baseline:** Android scaffold 0.1.0  
**Release policy:** No APK may be built, packaged, signed, uploaded, or distributed until the project owner gives explicit permission.

## 1. Product scope

MASA is an independent Android personal assistant. It must support Arabic and English, prioritizing natural Egyptian Arabic, with a feminine speech persona as the preferred default when a suitable voice is installed. The product is local-first: deterministic device commands should work without a cloud model; optional cloud reasoning must be explicit, replaceable, and disabled until configured by the user.

The assistant must be transparent about what it can and cannot do. It must not claim that it performed an action unless Android confirms the action was launched or completed.

### 1.1 Delivery stages

| Stage | Scope | Exit condition |
|---|---|---|
| Foundation | App structure, UI state, command routing, error handling, CI test lane, privacy baseline | Stable architecture and passing automated tests |
| MVP | Arabic/English text interaction, allow-listed local commands, speech recognition and TTS, permission/lifecycle handling, offline fallback | MVP acceptance criteria in section 11 pass |
| Post-MVP | Provider integrations, persistent memory, reminders/tasks, floating bubble, richer diagnostics | Separate design, threat review, tests, and explicit release approval |
| Release | Versioning, signing, distribution, release evidence | Owner approval and release checklist |

**Important:** CI is currently a verification-only lane. It must not invoke `assembleDebug`, `assembleRelease`, bundle tasks, signing tasks, or upload APK/AAB artifacts unless the owner explicitly authorizes artifact production. A successful test workflow is not a release.

## 2. Architecture

Use clear boundaries and keep Android framework code out of the domain layer.

- **Presentation:** Compose screens, view models/state holders, UI events and accessible Arabic/English labels.
- **Domain:** command models, intent classification contracts, use cases, policy decisions, and the deterministic local response engine. Pure Kotlin wherever possible.
- **Data:** repositories, preferences, and (later) Room-backed memory. No direct database access from composables.
- **Platform:** Android intents, SpeechRecognizer, TextToSpeech, permissions, lifecycle, notifications and optional overlay APIs.
- **AI integration:** provider interfaces and adapters isolated from UI and domain logic.

Suggested package direction:

```text
com.masido.masaassistant/
  app/                 # Application wiring
  presentation/        # Compose screens and state
  domain/              # Models, use cases, policies
  data/                # Repositories and local persistence
  platform/            # Android speech, intents, permissions
  ai/                  # Local/cloud provider abstractions
  core/                # Shared primitives only
```

Do not perform long-running work in an Activity or composable. Use lifecycle-aware state collection and structured coroutine scopes. Keep interfaces small and dependencies flowing inward toward domain contracts.

## 3. Conversation and command routing

The command pipeline must be deterministic and auditable:

1. Normalize input without destroying Arabic characters.
2. Identify language and supported intent where practical.
3. Parse into a typed intent; do not execute actions in the parser.
4. Apply an allow-list and safety/confirmation policy.
5. Dispatch through a platform adapter.
6. Return a truthful success, failure, unsupported, or cancelled result.
7. Present the result in the conversation.

Unknown input must never be interpreted as permission to execute an arbitrary shell command, open an arbitrary URI, send a message, or change a device setting. Sensitive or consequential actions require a clear confirmation step. Device commands must use supported Android APIs and explicit user interaction.

## 4. Voice subsystem

### 4.1 Speech recognition

Use Android `SpeechRecognizer` through a platform adapter, with lifecycle-safe creation, cancellation, and destruction. Request `RECORD_AUDIO` only when the user starts a voice feature, explain the foreground-only use in an in-app rationale, and obtain Android runtime permission after the user confirms. Handle denial, permanent denial, missing recognition service, network-required recognizers, no-match, timeout, recognizer-busy, and service-disconnected outcomes.

- Never start hidden or continuous background listening.
- Never retain raw audio by default.
- Show an obvious listening state and provide a stop/cancel action.
- Prefer Arabic (Egyptian where supported) and English language options; expose language selection/fallback rather than silently changing language.
- Do not assume on-device recognition is available on every Android device.
- Request offline recognition where supported, but disclose that the installed Android recognition service may process audio according to its own provider and device settings.

### 4.2 Speech synthesis

Use Android `TextToSpeech` behind a platform adapter. Initialize and release it with lifecycle ownership, check language/voice availability, and report fallback when the preferred feminine voice is unavailable. Allow speech rate and voice selection to be configured later. Text responses must remain usable when TTS is unavailable.

### 4.3 Voice state machine

Model at least: `IDLE`, `REQUESTING_PERMISSION`, `LISTENING`, `PROCESSING`, `SPEAKING`, `ERROR`, and `CANCELLED`. Invalid transitions must be rejected or safely normalized. A new request cancels or completes the previous request deterministically.

## 5. AI provider abstraction

Define a provider contract for optional reasoning, but do not bind the application to one vendor.

- Local command handling must work without a network connection or API key.
- Cloud providers are opt-in and configured by the user.
- API keys must never be committed, embedded in source, placed in build logs, or stored in plain preferences.
- Use Android Keystore-backed protection for locally stored credentials if credential persistence is introduced.
- Apply request timeouts, cancellation, bounded retries, response-size limits, and explicit error mapping.
- Do not transmit microphone audio or conversation history to a provider without a clear user-visible action and disclosure.
- Treat provider output as untrusted text; it cannot directly invoke privileged platform actions.

## 6. Local memory and data lifecycle

Persistent memory is post-MVP. When introduced, use Room behind repository interfaces and define a schema/migration policy.

- Store only information needed for user-requested assistant functionality.
- Make memory visible, editable, exportable, and deletable by the user.
- Provide a memory-off mode and clear retention behavior.
- Do not store raw audio, credentials, or sensitive personal data as conversational memory.
- Keep backups disabled unless a reviewed product decision explicitly changes that policy.
- Use encryption/Keystore-backed key management where sensitive local data genuinely requires it; document residual risks.

## 7. Android platform capabilities

All integrations must use documented Android APIs and respect runtime permissions and OS restrictions.

- Settings and other safe destinations: explicit intents with ActivityNotFoundException handling.
- Microphone: runtime permission only when voice capture is invoked.
- Notifications/reminders: request notification permission where required; schedule only after user intent/confirmation.
- Overlay bubble: post-MVP; requires a separate explanation, explicit user enablement, visible off switch, and graceful behavior when permission is denied.
- Contacts, messages, calls, location, files, accessibility, and other sensitive surfaces are not enabled by default. Each needs a feature-specific purpose, permission analysis, consent, and tests before implementation.
- No root requirement, hidden accessibility control, permission bypass, or covert device inspection.

## 8. Privacy and security baseline

### Assets
Conversation text, microphone access, user preferences, optional provider credentials, memory database, and Android actions.

### Principal threats
Unauthorized audio capture, accidental data transmission, secret leakage, prompt injection through provider responses, unintended command execution, overbroad permissions, insecure local storage, and misleading success messages.

### Required controls
- Least-privilege manifest; add permissions only with a reviewed feature.
- No microphone, network, contacts, location, SMS, phone, or overlay permission without a corresponding implemented and documented feature.
- No secrets in Git, source, resources, CI variables printed to logs, or test fixtures.
- Explicit consent and visible state for microphone and cloud operations.
- Strict command allow-list; provider text is never executable authority.
- Safe error messages that do not expose tokens, private content, or stack traces to users.
- Dependency versions reviewed and updated deliberately; scan dependencies and repository changes in CI where feasible.
- Keep Android backup disabled unless a documented threat review supports enabling it.

## 9. Reliability and accessibility

- Handle process recreation and Activity lifecycle changes without duplicate speech sessions.
- Provide cancellation and recovery from every long-running operation.
- Preserve user-entered text across transient UI recomposition.
- Support RTL layout and Arabic text rendering; test mixed Arabic/English content.
- Provide content descriptions, sensible touch targets, scalable text, and sufficient contrast.
- Keep the text interface functional when speech services, network, or cloud providers are unavailable.

## 10. Verification strategy

### Automated tests
- Unit tests for parser normalization, Arabic/English intents, unknown input, routing, policy/confirmation rules, and voice state transitions.
- Fake-based tests for speech adapters, provider failures, cancellation, and permission outcomes.
- Compose UI tests for text submission, empty input, RTL/mixed-language rendering, errors, and accessibility semantics.
- Instrumentation tests for Android intent and lifecycle behavior when an emulator/device is available.

### Static and security checks
- Gradle configuration and dependency resolution.
- Kotlin compilation through the unit-test task.
- `git diff --check` and manifest permission review.
- Dependency vulnerability/license review before release.
- Secret scanning and repository history checks before any public release.
- Verify that no test or CI workflow packages or uploads an APK without owner authorization.

### CI policy
The current workflow is verification-only and must run unit tests and non-packaging checks. It must not invoke APK/AAB assembly or artifact upload. Any future artifact-producing workflow requires explicit owner authorization before it is enabled or dispatched.

## 11. MVP acceptance criteria

MVP is not complete until all of the following are implemented and verified:

1. Stable native Android application structure and Compose interface.
2. Arabic and English text input/output with correct RTL handling.
3. Typed, allow-listed local command routing with safe unknown-command behavior.
4. Basic speech recognition initiated only by the user, with permission and lifecycle handling.
5. Basic TextToSpeech output, with voice/language availability fallback.
6. Clear listening/speaking/processing/cancelled/error states.
7. Offline text and local-command operation; no cloud key required.
8. Explicit handling of denied permissions, unavailable speech services, cancellation, and platform intent failures.
9. Unit tests for core logic and automated CI verification passing.
10. Privacy/security baseline and documentation matching actual behavior.
11. No unsupported claims about device testing, capabilities, or completed actions.

An MVP may be considered functionally implemented before a distributable package exists. **APK creation remains blocked until explicit owner permission**, independently of engineering readiness.

## 12. Post-MVP roadmap

1. Add a provider-neutral local/cloud AI interface and a mock provider test suite.
2. Add opt-in cloud provider configuration and secure credential handling.
3. Add user-controlled Room memory, retention, export, and deletion.
4. Add reminders and task workflows with explicit confirmations and notification permission handling.
5. Add optional floating assistant bubble after overlay threat review and user enablement.
6. Add richer diagnostics only through documented Android APIs and user-visible scopes.
7. Prepare signing, release automation, and distribution only after separate explicit authorization.

## 13. Current implementation inventory

The repository contains a Compose chat-style screen with Arabic RTL and English LTR presentation, Arabic/English language selection, a deterministic local assistant engine with typed Settings action, Arabic/English help and unsupported device-status responses, a shared mixed-script language detector, an allow-listed intent parser/router, phrase and Unicode-normalization tests, local-engine and language-detection tests, a pure voice-session state reducer with tests, and Android SpeechRecognizer/TextToSpeech adapters wired to a user-initiated voice flow. The microphone runtime permission is declared and requested only after the user presses the voice button. Active recognition and speech output are cancelled when the app leaves the foreground. Voice output uses the Android system voice for the selected language; a dedicated feminine-voice selection setting is not implemented yet. Provider integration, persistent memory, reminders, overlay, wake-word/background listening, and device diagnostics remain unimplemented.

This inventory must be updated as code changes. Do not mark a feature complete based solely on a design, interface, stub, or successful compilation.

## 14. Engineering decision log

- **APK gate:** no package build, signing, upload, or distribution without explicit owner permission.
- **Execution model:** local-first, cloud optional and user-configured.
- **Voice privacy:** foreground, user-initiated capture only; no hidden listening.
- **Android integration:** documented platform APIs; no root or permission bypass.
- **Repository independence:** this project is not coupled to MIDO, MASA-AI, or MASA-BIO.
