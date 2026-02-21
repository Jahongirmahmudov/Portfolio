# Fulcrum (Android, Kotlin + Jetpack Compose)

Fulcrum is a strict daily-focus Android app where users complete AI-generated homework tasks before device freedom during configured focus windows.

## Included
- MVVM architecture
- Compose strict dark UI (charcoal/black with steel-blue accent)
- Room local persistence for settings + tasks
- WorkManager daily task generation
- Foreground service + SYSTEM_ALERT_WINDOW focus shield overlay
- Optional consent-based AccessibilityService skeleton
- Emergency 60-second pause once per day
- AI prompt templates and JSON contract models for task generation + verification

## AI integration
Configure `AiClient(endpoint, apiKey)` in:
- `MainViewModel.factory(...)`
- `DailyTaskWorker`

Current defaults are offline-safe and use local fallbacks if endpoint is blank or invalid.

## Security and transparency
The app does **not** bypass Android security controls. Overlay and Accessibility capabilities require explicit user consent through Android permission settings.
