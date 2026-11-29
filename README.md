# NOVA AI Phase 2 — Full App UI + Chat History
Date: 2026-11-29
Target release: 0.3.0 (versionCode 3)

## Goals
- Apply one pastel peach/lavender visual language across Dashboard, Chat, History and Settings.
- Use dark/black icons on light rounded controls.
- Use a top-right white rounded New Chat control with a pencil/edit glyph.
- Keep the chat response actions to Copy, Like, Dislike and Listen; remove Share and More for now.
- Keep response action toolbar transparent so it blends into the chat background.
- Add a History screen backed by locally persisted conversation sessions.
- Preserve Gemini streaming, cancellation, voice input/conversation, TTS/Auto Speak and encrypted API-key handling.

## Implementation map
1. `core/NovaPalette.kt` — shared pastel color tokens.
2. `ui/components/NovaUi.kt` — reusable light surfaces, cards, controls and page background.
3. `ui/HomeDashboardScreen.kt` — pastel dashboard with New Conversation, Chat History and Settings.
4. `ui/ChatScreen.kt` — pencil New Chat button, black icon controls, four response actions, transparent action row and matching composer.
5. `ui/HistoryScreen.kt` — saved chat list with title/date/message count and reopen/delete actions.
6. `chat/ChatManager.kt` — session listing, switching, rename and deletion helpers using existing local SharedPreferences JSON storage.
7. `MainActivity.kt` — History navigation and selected-session restoration.
8. `app/build.gradle.kts` — increment versionName/versionCode for this release.

## Persistent history behavior
The existing ChatManager already stores session JSON in app-private SharedPreferences. Phase 2 extends this store rather than introducing a second database. Conversations remain on the device and are restored after app restart.

## Validation status
Source edits and ZIP integrity are checked. No Gradle/Android SDK build or physical-device runtime test has been performed in this environment. GitHub Actions build and device testing are still required.
