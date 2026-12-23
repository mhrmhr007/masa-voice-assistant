# MASA VOICE ASSISTANT
## SIRI-LEVEL ANDROID ASSISTANT — MASTER ENGINEERING PROMPT

**Repository:** `mhrmhr007/masa-voice-assistant`  
**Development branch:** `migration/import-native-android-project`  
**Existing PR:** #1 — keep open and in Draft unless the owner explicitly directs otherwise.

---

## 1. Objective

Evolve MASA Voice Assistant into a genuine, native Android personal assistant with a polished interaction model and broad capabilities comparable to the user-facing Siri experience on iPhone.

This is not a basic voice chatbot. It must understand natural language, maintain conversation context, execute verified Android actions through supported APIs, and provide coherent voice-and-text interaction.

Build an independent MASA product. Do not copy Apple's source code, proprietary assets, branding, or private interfaces. Reproduce useful interaction patterns through original implementation and public Android APIs.

## 2. Mandatory repository and release constraints

1. Inspect and continue from the actual repository state. Do not restart or replace working code without evidence and a technical reason.
2. Work only on `migration/import-native-android-project` for this task.
3. Do not push directly to `main`, merge PR #1, close it, or change repository visibility/settings.
4. Preserve the existing PR #1 and its scope; report whether this document changes its contents.
5. **Do not build, sign, upload, publish, or distribute any APK/AAB until the owner gives a separate, explicit authorization.** Documentation, source changes, static checks, and permitted tests may continue without that authorization.
6. Never claim a feature or action works unless implementation and verification evidence support that claim.
7. Do not bypass Android permission controls, failing tests, CI checks, or security protections.

## 3. Technology baseline

Retain and evolve the repository's existing native Android stack:

- Kotlin.
- Jetpack Compose.
- MVVM / Clean Architecture with clear module boundaries.
- Kotlin Coroutines and Flow.
- Android SpeechRecognizer or a suitable offline speech engine.
- Android TextToSpeech with voice and locale capability checks.
- Room for structured local data.
- DataStore for preferences.
- WorkManager for deferrable background work.
- Foreground services only when justified and compliant with current Android restrictions.
- VoiceInteractionService and Android Assistant Role integration where supported and eligible.
- Secure network communication and a provider-independent AI interface.

Before adding dependencies, inspect the current Gradle configuration, SDK levels, existing libraries, licenses, and maintenance status. Prefer platform APIs and existing dependencies when suitable.

## 4. Voice experience

Target a natural, expressive, clear feminine voice with:

- Egyptian Arabic as the default Arabic voice experience.
- Full English interaction.
- Automatic language detection and explicit language selection.
- Natural phrasing, pauses, and pronunciation.
- Adjustable speaking rate and volume.
- Streaming responses where supported.
- Immediate user interruption / barge-in.
- Voice activity and end-of-utterance detection.
- Microphone state and recording disclosure.
- Bluetooth and headset routing where supported.
- Graceful fallback when a device lacks a desired voice or recognition locale.

Do not promise a specific voice unless the installed Android TTS engine exposes it. Inspect available voices and locales at runtime.

## 5. Activation and availability

Implement and evaluate activation methods in this order:

1. User-initiated in-app microphone.
2. App shortcut and launcher entry.
3. Home-screen widget.
4. Quick Settings tile.
5. Notification action, where appropriate.
6. Configurable wake-word detection, only if a feasible low-power and policy-compliant implementation is available.
7. Default Android assistant role and VoiceInteractionService integration, subject to device, OS, and distribution eligibility.
8. Hardware-button integration only through supported public mechanisms.

Clearly document Android version, device-vendor, battery-optimization, role, and background-execution limitations. Do not claim unrestricted always-on listening. No hidden recording or covert microphone operation.

## 6. Core capabilities

Implement capabilities as real, testable modules.

### A. Communication
- Search contacts with permission.
- Initiate calls using supported Android intents/APIs.
- Prepare SMS and send only where the app's role, permissions, platform rules, and user authorization allow.
- Read and respond to notifications only after explicit notification access is granted.
- Draft email and connect supported messaging providers through documented integrations.
- Confirm recipients and message contents before consequential sending actions.

### B. Device interaction
- Launch installed applications.
- Open relevant Android settings screens.
- Read permitted device information such as battery state.
- Control flashlight when supported and authorized.
- Adjust audio through supported APIs.
- Inspect connectivity state and open system controls where direct changes are restricted.
- Launch camera and other system applications.
- Never claim control over a setting when Android only permits opening its settings screen.

### C. Productivity
- Create, inspect, and cancel alarms and timers through supported APIs.
- Manage reminders and tasks.
- Create notes.
- Integrate with calendars with permission and confirmation for consequential changes.
- Search user-selected documents and supported file formats.
- Summarize and organize content without silently uploading private files.

### D. Knowledge and assistance
- Answer general questions.
- Explain, summarize, translate, and calculate.
- Perform web research through a clearly defined online provider.
- Understand follow-up questions, corrections, incomplete commands, and references to earlier turns.
- Distinguish factual answers from actions that change device or external state.

### E. Navigation and location
- Search places through an approved provider.
- Open supported navigation applications with a destination.
- Use location only after permission and clear user intent.
- Provide an understandable fallback when location is unavailable.

### F. Media and smart home
- Control compatible media sessions through Android media APIs.
- Integrate supported music providers.
- Integrate smart-home platforms only through documented, authorized APIs.
- Verify action results rather than assuming playback or device changes succeeded.

### G. Accessibility
- Support readable spoken responses and accessible Compose semantics.
- Work with Android accessibility features without misusing Accessibility Services.
- Provide adjustable text size, contrast, interaction speed, and voice controls.
- Never use accessibility APIs to bypass security, automate sensitive consent, or collect screen content covertly.

## 7. Intelligence and orchestration engine

Create separable components for:

- Intent classification.
- Natural-language understanding.
- Entity and slot extraction.
- Context and dialogue state.
- Short-term conversation context.
- User-approved long-term memory.
- Task planning and decomposition.
- Tool/action selection.
- Permission and policy evaluation.
- Action execution.
- Result verification.
- Error recovery and user clarification.

Classify each request as one of:

1. Informational question.
2. Local device action.
3. External-service action.
4. Multi-step task.
5. Ambiguous request requiring clarification.
6. Sensitive or consequential operation requiring confirmation.

Never fabricate tool results. Every action must produce a structured result with success, failure, or unknown status and a user-readable explanation.

## 8. Action registry

Build a typed, allow-listed action registry. Each action must define:

- Stable action ID and description.
- Input/output schema.
- Required permissions and Android capability checks.
- Risk classification.
- Input validation.
- Execution handler.
- Timeout and cancellation behavior.
- Result verification strategy.
- Structured errors.
- Unit and integration tests.

Use least privilege. Do not expose arbitrary shell execution, unrestricted intents, arbitrary code execution, or generic privileged actions to the language model.

For multi-step tasks, maintain explicit state, validate dependencies, stop safely on failure, and request confirmation before irreversible or externally visible actions.

## 9. Memory and personalization

Implement a user-controlled memory system with:

- Short-lived conversation context.
- Optional long-term preferences explicitly approved by the user.
- Search and relevance-based retrieval.
- Inspect, edit, export, and delete controls.
- Local-first storage where practical.
- Encryption for sensitive persisted data.
- Retention controls and clear privacy disclosures.

Do not infer or store sensitive personal attributes without explicit authorization. Do not send memory or conversation content to cloud providers unless required for the requested feature and disclosed to the user.

## 10. Siri-inspired interface — original MASA design

Create an original premium interface with:

- Animated assistant orb or equivalent original visual identity.
- Responsive audio waveform.
- Distinct idle, listening, processing, speaking, interrupted, error, and permission states.
- Live transcription with clear listening indication.
- Spoken and written responses.
- Text input and voice/text mode switching.
- Conversation history and context continuity.
- Action-result cards with status and relevant controls.
- Dark and light themes.
- Arabic RTL and English LTR layouts.
- Accessible motion and reduced-animation options.
- Compact overlay-like interaction only where Android APIs and user consent permit it.

Do not reproduce Apple's proprietary visual assets or imply MASA is an Apple product.

## 11. Hybrid offline and cloud architecture

### Offline-first capabilities
- Basic deterministic commands.
- Local intent recognition where feasible.
- On-device speech recognition when an appropriate model is available.
- Timers and alarms.
- Local notes and preferences.
- Local conversation history.
- Permitted device status.
- Local memory retrieval.

### Online capabilities
- Advanced reasoning.
- Web research.
- Cloud speech services where selected.
- External knowledge providers.
- Third-party integrations.

Define provider interfaces so vendors can be changed without rewriting core logic. Handle offline mode, timeouts, rate limits, authentication errors, and provider outages. Never embed API secrets in the APK or source repository.

## 12. Privacy, security, and permissions

Handle each permission contextually and request it only when a feature needs it:

- Microphone.
- Contacts.
- Phone and call-related capabilities.
- SMS, subject to default-handler and distribution requirements.
- Notifications / notification listener access.
- Calendar.
- Location.
- Bluetooth and nearby devices.
- Camera and media access, when needed.

Security requirements:

- Least privilege and runtime permission checks.
- Explicit confirmation for sensitive actions.
- Encrypted transport.
- Secure secret management.
- No hardcoded credentials.
- No hidden recording.
- No unauthorized device control.
- Safe logging without secrets or unnecessary personal data.
- Data minimization and user-controlled retention.
- Threat modeling for prompt injection, malicious content, and tool misuse.

Treat external content and model output as untrusted input. Validate every proposed action against the local allow-list and permission policy.

## 13. Performance and reliability

Measure rather than assume:

- Cold and warm startup time.
- Voice activation and transcription latency.
- Time to first spoken response.
- Memory and CPU use.
- Idle and active battery consumption.
- Network data usage.
- Cancellation responsiveness.
- Recovery from process death and service interruption.

Requirements:

- No blocking work on the main thread.
- Structured concurrency and lifecycle-aware collection.
- Bounded retries and timeouts.
- No unnecessary background loops.
- Efficient audio buffers and streaming.
- Graceful degradation on low-end devices.
- No crash or data corruption on network/provider failure.

## 14. Phased execution plan

### Phase 1 — Repository audit
- Inspect source, modules, Gradle, manifests, SDK levels, tests, workflows, and documentation.
- Record current behavior and baseline verification.
- Identify existing implementations and gaps.
- Produce a concise findings report before invasive changes.

### Phase 2 — Architecture and design
- Define module boundaries and typed interfaces.
- Design the action registry and permission model.
- Define offline/cloud provider contracts.
- Document data flows and threat boundaries.

### Phase 3 — Core assistant
- Improve speech recognition and TTS.
- Implement dialogue state and language handling.
- Implement intent classification and deterministic local commands.
- Add context management and user-controlled memory.

### Phase 4 — Android integration
- Implement supported system actions.
- Integrate assistant role and activation options where eligible.
- Add permission rationale, denial, revocation, and fallback handling.
- Test lifecycle and background restrictions.

### Phase 5 — Intelligence and orchestration
- Integrate provider-independent AI reasoning.
- Implement multi-step planning with bounded tools.
- Add confirmation gates, result verification, and recovery.
- Test adversarial and ambiguous inputs.

### Phase 6 — User experience
- Implement the original MASA assistant interface.
- Add animations and accessible state transitions.
- Complete Arabic RTL and English LTR.
- Verify small-screen and low-resource device behavior.

### Phase 7 — Verification
- Unit tests.
- Integration tests.
- Instrumentation tests.
- Parser and language tests.
- Permission and revocation tests.
- Offline and network-failure tests.
- Voice lifecycle tests.
- Action authorization and verification tests.
- Security and privacy tests.
- Performance and battery measurements.
- Regression tests.

### Phase 8 — Release readiness
- Resolve critical and high-severity defects.
- Review dependencies, manifests, exported components, and secrets.
- Verify reproducible build configuration and release documentation.
- Report release readiness and remaining limitations.

**APK/AAB build gate:** Do not assemble, sign, upload, or distribute any APK/AAB until the repository owner separately authorizes that specific release/build task.

## 15. Engineering execution rules

- Work from actual repository state and preserve existing progress.
- Prefer small, reviewable commits.
- Fix root causes rather than suppressing errors.
- Avoid unnecessary dependencies and resource consumption.
- No fake implementations or placeholder success responses.
- No skipped tests or weakened security checks to obtain a green CI result.
- Keep all work on the designated development branch.
- Do not merge or alter PR #1 without explicit instruction.
- Update engineering documentation as implementation changes.
- Continue through independent, safe tasks without unnecessary user interruptions.
- Stop and report only when blocked by credentials, external approval, destructive action, or a decision that genuinely requires the owner.

## 16. Acceptance criteria

The project may be described as production-ready only when evidence demonstrates:

1. Reliable voice input and spoken output.
2. Arabic Egyptian and English support.
3. Contextual conversation and correction handling.
4. Real, permission-compliant Android actions.
5. Accurate action results and failure reporting.
6. Secure user-controlled memory.
7. Useful offline capabilities.
8. Resilient cloud integrations.
9. Safe multi-step task execution.
10. Accessible, polished interface.
11. Passing automated and device-level tests.
12. No unresolved critical security defects.
13. Documented device/OS limitations.
14. A separately authorized and verified release build, if release is requested.

## Final directive

Build MASA as an independent, trustworthy Android personal assistant with Siri-comparable interaction quality and a stronger focus on transparent execution, user control, Arabic support, modularity, and offline resilience.

Start with the repository audit. Then implement the highest-value gaps in dependency order, test each change, and report evidence. Do not restart the project, claim unsupported capabilities, or cross the APK/AAB authorization gate.
