# NOVA AI — Phase 1 Chat UI Improvements

Date: 2026-11-28

## Scope
This increment intentionally focuses on the Chat screen only. Dashboard, Settings, chat-session architecture, Gemini model configuration, and unrelated features are out of scope.

## Changes
- Refreshed the Chat screen with a soft pastel gradient backdrop, translucent composer/status surfaces, and indigo accents.
- Redesigned assistant response actions as a consistent, spaced toolbar with larger 44dp touch targets and ripple feedback. Existing Copy, Like, Dislike, Listen, Share, and More actions remain available.
- Improved the microphone, voice-conversation, Send, and Stop controls with consistent 48dp circular styling and clearer active states.
- Voice conversation activation now dismisses the keyboard; ordinary single-turn microphone input no longer incorrectly switches the full voice-conversation button into its active state.
- Made the thinking indicator more visible.
- Added `adjustResize` to the Activity so the chat layout can respond to the keyboard.
- Streaming scroll updates now follow the bottom only when the user is already near the bottom, reducing forced jumps while reading older messages.
- Updated Chat screen system bars to coordinate with the pastel surface; Home restores the previous dark system-bar colors.

## Preserved
- Gemini request and streaming client APIs.
- Stop/cancel action wiring.
- Chat session persistence and New Chat behavior.
- API key handling.
- Voice input, full voice conversation, TTS, and Auto Speak preference wiring.
- Existing response action behaviors (Like/Dislike remain informational Toast feedback in this phase).

## Verification
- ZIP source archive integrity: passed before editing.
- Android build: NOT run; this environment has no Gradle executable or Android SDK configured, and this source archive has no Gradle wrapper.
- Device/runtime testing: NOT run. The user must build with GitHub Actions and test keyboard/IME, action controls, mic permissions, voice conversation, streaming, and scrolling on-device.
