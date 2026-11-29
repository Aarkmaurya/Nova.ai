# NOVA AI — Memory 12: UI Redesign & Navigation (2026-11-27)

## User-approved design decisions
- User confirmed the Phase 4 New Chat fixed APK builds successfully (user-reported; not independently verified).
- Redesign the app toward a polished, minimal ChatGPT-inspired experience while retaining NOVA's dark navy/cyan/purple identity.
- Dashboard: remove the large API Key Settings tile; expose Settings through a compact gear icon. Make Chat the primary action.
- Android system Back from API Settings and NOVA Chat must navigate to the dashboard instead of closing the app. Back from dashboard may exit normally.
- Chat screen: minimal header, large clean conversation area, no large assistant message cards. User messages remain visually distinct.
- Empty chat welcome: “How can I help you?” with “Ask me anything. I'm here to help.”
- Thinking indicator belongs inline at the assistant response location, not as a top status banner.
- Completed assistant replies get Copy, Like, Dislike, Listen, Share and More actions. More includes Regenerate, Copy and Share. Do not add Report yet.
- Composer: no Plus button (image/file upload is not implemented). Keep text input, mic input and audio-wave voice conversation button. Typing switches the right-side voice button to Send; while generating, show Stop.
- User approved removing the separate Auto Speak control from the chat composer and moving the preference to Settings.
- Voice-wave button selected as full voice conversation: explicit user start, visible Listening state, auto-submit recognized speech, speak NOVA reply, then listen again until user stops. Must not listen in background.

## Changes in this redesign ZIP
- Reworked HomeDashboardScreen, ChatScreen, MainActivity navigation/voice flow, ApiSettingsScreen preference placement, and ChatManager regenerate persistence.
- Existing Phase 4 ChatManager and Gemini streaming flow retained.
- Added system Back routing for Chat and Settings to Home.
- Added inline assistant thinking indicator and assistant response action row.
- Added explicit voice conversation loop using existing Android SpeechRecognizer and TextToSpeechManager.
- Auto Speak preference is now located in Settings instead of the chat composer.
- Plus/upload control intentionally omitted.

## Verification status and cautions
- Source ZIP structure and archive integrity should be checked before sharing.
- No Gradle wrapper is present in the repository ZIP and Gradle is not installed in this environment; Android compilation/APK build has NOT been run here.
- User must test the new ZIP with GitHub Actions. Treat any reported result as user-reported until logs are supplied.
- Voice conversation runtime must be tested on device with microphone permission and available Android speech recognition/TTS services.
- Preserve existing API-key security; never request or hardcode the user's API key.
