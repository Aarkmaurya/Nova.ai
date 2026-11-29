# NOVA AI Versioning Policy

Every app update, feature release, or bug-fix release must increment both Android `versionCode` and `versionName` in `app/build.gradle.kts`.

- Bug fix: increment patch (example `0.3.0` → `0.3.1`).
- Small feature/improvement: increment patch or minor according to scope.
- New phase/major feature set: increment minor (example `0.2.0` → `0.3.0`).
- `versionCode` always increases by at least 1 for every distributed build.
- Record the old/new version and changes in `UI_REDESIGN_CHANGELOG.md` and the next sequential `memoryN.md`.

Current release target: `versionName = 0.3.0`, `versionCode = 3`.
