# Changelog

All notable changes to **TeslaDroid** are documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.0.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

---

## [Unreleased]

### Fixed
- Video no longer stops in Drive when the local VPN is off (plain `http://<ip>:8099` link). The MSE fallback uses a `<video>` element, which the Tesla browser blocks while driving. The page now switches automatically to a software H.264 decoder (OpenH264 built to WebAssembly, BSD-2-Clause) that draws to the canvas and handles the phone's High-profile, level 6.0 stream. Force it with the "Software video decoder" checkbox at the bottom of the in-car apps menu (shown on http links, remembered), or `?sw=1` on the URL.

### Changed
- The dashboard "Dim Screen" tile is now a switch. Off: the phone screen is never dimmed (auto or manual). On: it dims right away while streaming, then follows the auto-dim timer.

## [2.0.0] - 2026-11-29

### Added
- **Autonomous Wireless ADB Engine (No Shizuku Required)**:
  - Full parity with ATTD v7.25 backend architecture.
  - Native embedded ADB TLS client (`io.github.muntashirakon.adb`) with mDNS auto-discovery (`PairWatchService`).
  - Seamless notification-based pairing: enter the 6-digit PIN directly from Android's notification shade via `PairReplyReceiver`.
  - Self-elevated `app_process` daemon (`teslamirror_svc`) launching with `shell` privileges (UID 2000) and bidirectional IPC over `BridgeProvider`.
  - Automatic `WRITE_SECURE_SETTINGS` permission grant to maintain persistent ADB connectivity.
  - Shizuku is now completely optional (retained as a collapsible legacy alternative in the readiness checklist).
- **New In-Vehicle Browser UI & Vehicle Protocol**:
  - Updated `index.html` (446 KB) with modern player controls, low-latency WebSockets, and in-car interface.
  - Native Tesla Vehicle Command BLE integration (`CarControl` with full protobuf definitions: lock, unlock, doors, trunk, frunk, flash, honk, climate, vent, windows, charge port).
  - Simulated vehicle sound synthesizer (`EngineSound` module with Synth, Cabin, Reverb, and resonance models).
- **Localized Voice Assistant Packs**:
  - Added native Ukrainian (`uk`) and multilingual voice prompt packs (`say/*_uk_*.pcm`).
- **Streamlined Readiness Checklist**:
  - Revamped Material 3 Permissions bottom sheet with 1-click ADB Pairing, quick developer settings navigation, and real-time pairing status indicators.

---

## [1.0.0] - 2026-10-19

### Added
- **Modern Jetpack Compose UI**: Complete Material 3 dashboard engineered with obsidian titanium styling, high contrast indicators, and driver-focused ergonomics.
- **Independent High-Performance Engine Architecture**:
  - Native CIO server operating on port 8443 (HTTPS + WSS) with integrated TLS termination.
  - Low-latency virtual display streaming pipeline with MediaCodec hardware encoding (H.264 / HEVC / H.265).
  - Bi-directional touch and multi-touch input injection via Shizuku privileged system bridge (`/dev/input`).
- **Smart Connectivity & Automation**:
  - **Bluetooth Trigger**: Automatic stream launch when connected to vehicle Bluetooth, with automatic 30-second shutdown timer upon disconnection.
  - **Wi-Fi Network Trigger**: Automatic stream launch when connecting to designated Wi-Fi networks (secondary phone hotspot, in-car router, etc.) and auto-stop on disconnect.
  - **Automated Hotspot Management**: Auto-starts phone's mobile hotspot on stream launch and disables it on session completion.
  - **Short URL Redirection**: 6-character short codes for instant typing in Tesla's built-in Chromium browser.
- **Display & Audio Customization**:
  - Configurable bitrate (Auto, 4–20 Mbps), frame rate (20–60 FPS), and virtual display density (160–400 DPI).
  - Uncompressed PCM audio mode and low-bandwidth Opus audio compression.
  - Left-hand drive sidebar docking (Strip left) and hardware orientation lock (Pin rotation).
  - Integrated odometer, trip telemetry, and speed overlay.
- **Navigation & Anti-Jamming Cybersecurity**:
  - **GPS Shield (Anti-Jamming & Spoofing Protection)**: Advanced cybersecurity navigation feature protecting navigation applications (Waze, Google Maps) against satellite anomalies, RF jamming, and spoofing attacks through seamless cellular and Wi-Fi fused positioning fallback.
- **Multimodal AI In-Cabin Assistant**:
  - Google Gemini live multimodal voice assistance with configurable voice profiles.
  - Wake-word detection ("Hey Tesla") and animated edge glow UI effects.
  - In-browser interactive floating assistant button.
- **Battery & Display Protection**:
  - Configurable screen auto-dimming to preserve OLED panels and minimize thermal buildup while streaming.
