# NOVA AI Project Memory 16 — Fresh Autonomous Foundation
Date: 2026-11-30

User requested a new Android source project from scratch without requiring the previous ZIP. This baseline is not a reconstruction of the prior APK internals.

Identity: NOVA — The Autonomous Android Intelligence. Core loop: Understand → Observe → Think → Plan → Execute → Verify → Report. Professional, calm, confident butler personality; Hindi/English/Hinglish; respectfully use Sir when natural; never claim unverified success.

Baseline:
- Package com.aark.novaai
- versionName 0.4.0, versionCode 5
- Kotlin + Android Views/XML, JDK 17, compileSdk 35, minSdk 26
- Gemini REST chat using gemini-2.5-flash; user enters own API key.
- Animated orbital AI core, local chat history, speech recognition, settings, safe allow-listed app launching.
- Accessibility service is declared but is a placeholder; no automation is active.
- Screen Vision, OCR, full agent planner, TTS playback controls, extracted memory and Obscura integration are pending.
- Source has not been Gradle-built or device-tested in this environment.

Screen recording inspected: dark teal/cyan UI, orbital animated core with changing states, conversation panel, bottom online/vision/mic/history controls, settings for model/voice/personality/permissions/memory and automation.

Obscura is a separate Rust/V8 headless browser with CDP and MCP. Treat as a separately hosted authenticated service, not bundled into APK. Do not expose unauthenticated CDP.

Build in safe phases with consent, allow-lists, bounded actions, verification and honest capability reporting.
