# NOVA AI — Memory 13: Phase 1 Chat UI Improvements

Date: 2026-11-28

## User-approved scope
- User chose a small first increment to avoid too much simultaneous change.
- Phase 1 is limited to Chat UI polish: response action toolbar, microphone/voice controls, composer/keyboard behavior, thinking/listening status, and scroll behavior.
- Dashboard, Settings, and broader features are deferred to later phases.
- Preserve Gemini streaming, Stop/cancellation wiring, chat sessions, API key handling, voice input, voice conversation, TTS, and Auto Speak.

## Changes in this source increment
- `ui/ChatScreen.kt`
  - Introduces a pastel gradient chat backdrop, translucent surfaces, and indigo accent styling.
  - Reworks response actions into a spaced toolbar with ripple feedback and 44dp minimum touch controls; Copy, Like, Dislike, Listen, Share, and More remain.
  - Restyles mic, voice conversation, Send, and Stop controls to consistent 48dp controls.
  - Makes the inline thinking indicator more visible.
  - Hides the keyboard when full voice conversation is activated.
  - Adds `scrollIfNearBottom()` so streaming updates can avoid pulling the user away from older messages.
- `MainActivity.kt`
  - Applies light system bars while Chat is displayed and restores the existing dark system bars on Home.
  - Uses near-bottom-only scrolling during streaming.
  - Keeps ordinary one-shot microphone input visually separate from full voice conversation (prevents the full voice mode button being marked active for a normal mic tap).
- `AndroidManifest.xml`
  - Sets `windowSoftInputMode="adjustResize"` for the Activity.
- `PHASE_1_CHAT_UI_IMPROVEMENTS.md` documents scope and verification.

## Preserved behaviors
- Gemini streaming request flow and cancellation wiring.
- ChatManager session persistence and New Chat.
- API key management.
- SpeechRecognizer, voice conversation loop, TextToSpeech and Auto Speak preference wiring.
- Existing response action callbacks. Like/Dislike still only show Toast feedback; backend feedback persistence is not part of this UI phase.

## Verification boundary
- Source archive integrity passed before edits.
- No Gradle executable, Android SDK, or Gradle wrapper was available in the environment. Android compilation and APK generation were NOT run.
- No device/runtime test was run. Build via the existing GitHub Actions workflow and test keyboard resizing, action toolbar taps, microphone permission, one-shot voice input, full voice conversation, STOP, streaming, and scroll anchoring on-device.
