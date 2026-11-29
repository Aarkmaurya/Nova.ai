# Phase 3.1 — Icon-only controls

Updated `ui/ChatScreen.kt` to use compact symbols instead of visible text labels:
- 🎙 microphone beside the message field
- ➤ send
- 🔊 read latest response
- 🔇 / 🔊 automatic speech off/on
- 🔊 speaker control below each assistant response
- ■ stop while a response is generating

Accessibility `contentDescription` text is retained/updated so icon-only controls remain identifiable to screen readers.

This is a source change only. An Android Gradle build and device runtime test have not been run in this environment.
