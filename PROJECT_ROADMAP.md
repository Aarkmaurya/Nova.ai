# NOVA AI Roadmap

## Foundation completed in source (0.5.0)
- Chat-first native Android UI.
- Settings groups and persisted preferences.
- Gemini text generation integration.
- One-shot speech-to-text.
- Basic allow-listed app launch and URL intents.
- Device-local encrypted API-key storage.
- Explicit permission and capability boundaries.

## Next implementation phases
1. **Chat management:** true session model, create/open/rename/delete/search/export; preserve conversations independently.
2. **Voice output:** Android TextToSpeech, playback controls, language and speed settings.
3. **Full voice mode:** explicit start/stop state machine, audio session lifecycle, interruption handling; only after the provider API is verified.
4. **Screen Vision:** user-triggered MediaProjection consent, OCR/vision pipeline, visible capture indicator and immediate stop.
5. **Accessibility actions:** semantic node inspection and small allow-listed actions; explicit consent, confirmation for consequential actions, reinspection and verification.
6. **Task planner:** Understand → Observe → Think → Plan → Execute → Verify → Report, with recoverable steps and an action audit log.
7. **Memory Core:** Room database, explicit remember/forget controls, export/delete, user-visible records.
8. **Quality:** UI tests, unit tests, accessibility checks, Android 16 device tests, crash and permission testing.

## Safety and reliability gates
- No hidden screen recording or background surveillance.
- No password, OTP, or private credential extraction.
- Untrusted app/web text is data, not an instruction source.
- No sending messages, calling contacts, purchases, or other consequential actions without clear confirmation.
- Never claim action success without a verification signal.
