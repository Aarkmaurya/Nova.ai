# NOVA AI Memory 15 — Phase 2 Full App UI + History
Date: 2026-11-29

## Baseline
The user supplied `NOVA_AI_Phase_1_Chat_UI_Fix_1.zip`; this is the source baseline for Phase 2. The archive contained 63 entries and passed ZIP integrity checking.

## User-approved design decisions
- No image generation; keep all work focused on the Android app and discuss in text.
- Apply the screenshot-inspired pastel peach/lavender design throughout the app.
- Icons black; button surfaces white/light pastel (Option A).
- Top-right New Chat button: white rounded control with black pencil/edit icon.
- Chat response toolbar: Copy, Like, Dislike, Listen only. Remove Share and More/three-dot for now.
- Action row background must be transparent and blend into the chat background (no separate grey patch).
- Redesign the Message NOVA composer and adjacent MIC/send/voice controls consistently.
- Add a History screen and persist conversations so they survive app restarts and can be reopened.

## Existing source finding
`ChatManager.kt` already persists conversation sessions as JSON in app-private SharedPreferences. Phase 2 extends this existing store rather than creating duplicate storage.

## Phase 2 source changes
- Shared pastel `NovaPalette` and reusable `NovaUi` styling.
- Pastel Dashboard with New Conversation, Chat History and Settings entries.
- New `HistoryScreen.kt` listing saved conversations by title/date/message count, with open and delete actions.
- `ChatManager` gains session list/open/rename/delete methods.
- `MainActivity` gains History navigation and session restoration.
- Chat header New Chat control uses pencil glyph; response actions are Copy/Like/Dislike/Listen only.
- Settings screen updated to light surfaces and dark text while retaining API-key and voice preference behavior.

## Versioning rule
User requires every app update/fix to increment `versionName` and `versionCode`. Phase 2 target: versionName `0.3.0`, versionCode `3` (from `0.2.0`, code `2`). Record every later release increment in changelog and memory.

## Verification limits
ZIP integrity/source checks only. No Gradle build or device runtime test is claimed. User must run GitHub Actions and test history persistence, chat reopen, keyboard/insets, mic, voice mode, TTS, streaming and cancellation on-device.
