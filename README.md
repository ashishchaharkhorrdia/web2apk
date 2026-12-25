# Ashish Chahar - Native Android App Wrapper
<div>
  <img sre="logo.png" alt="logo" width="140">
  <img src="logo2.webp" width="320">
</div>

Official native Android application wrapper for **[https://ashish-chahar.netlify.app/](https://ashish-chahar.netlify.app/)**.

## Overview

This application wraps the web portfolio and services of Ashish Chahar into a high-performance, full-screen native Android application using AndroidX WebView and Jetpack Compose.

## Key Features

- **Full-Screen Edge-to-Edge Experience**: Renders the website immersive and edge-to-edge without any browser toolbars, URL bars, or extra headers.
- **Hardware Back Navigation**: Integrates `BackHandler` to allow seamless in-app page history navigation via the device's physical/gesture back button.
- **Offline Error Handling**: Displays a friendly offline connection recovery screen with a retry button when network connectivity is lost.
- **External Intent Handling**: Safely intercepts and launches external links (`tel:`, `mailto:`, `whatsapp:`, `intent:`) in native applications.
- **Loading Progress Indicator**: Smooth top progress indicator tracking page loading state.

## Tech Stack

- **Language**: Kotlin
- **UI Framework**: Jetpack Compose (Material 3)
- **Component**: AndroidX `WebView` & `WebChromeClient`
- **Build System**: Gradle (Kotlin DSL)

## Build & Distribution

To compile the signed APK or AAB artifact locally or via Gradle:

```bash
gradle assembleRelease
```

The generated APK artifact will be available at:
`app/build/outputs/apk/release/app-release.apk`
