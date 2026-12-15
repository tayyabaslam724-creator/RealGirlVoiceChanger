# Real Girl Voice Changer — Android starter project

This is a starter Android Studio project, not a compiled APK.

## Current prototype
- Requests microphone permission and records an AAC/M4A voice note.
- Plays an offline higher-pitch preview using Android playback parameters.
- Includes an explicit placeholder for an online AI voice-conversion service.

## Important limitations
- The offline preview changes playback speed/pitch. It does **not** perform natural female voice conversion and does not export a processed audio file.
- The online AI feature is not connected to a provider yet. A real natural-sounding voice-conversion service needs an HTTPS API, a server-side API key, and provider terms/consent checks.
- WhatsApp sharing is not wired in this starter. For a production build, add AndroidX `FileProvider`, expose the app's private audio directory, and share a `content://` URI with `Intent.ACTION_SEND` and MIME type `audio/mp4`.

## Build
1. Install Android Studio (current stable) and Android SDK 35.
2. Open this folder in Android Studio.
3. Let Gradle sync.
4. Connect an Android phone with USB debugging enabled, or use an emulator.
5. Run the `app` configuration.

To make an APK: **Build → Build Bundle(s) / APK(s) → Build APK(s)**.

## Before publishing
- Add proper FileProvider sharing.
- Implement a secure backend endpoint for AI conversion; never embed a private API key in the APK.
- Add data-use disclosure, user consent, deletion controls, and tests on real devices.
