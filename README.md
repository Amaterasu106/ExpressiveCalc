<p align="center">
  <img src="assets/icon.png" width="112" alt="Expressive Calc Icon" />
</p>

<h1 align="center">Expressive Calc</h1>

<p align="center">
  A sleek, lightweight, <strong>standalone</strong> Material 3 Expressive Android calculator app (no root required) with scientific functions, unit converter, programmer mode, finance tools, history, and live theme switching.
</p>

<p align="center">
  <a href="https://github.com/Amaterasu106/ExpressiveCalc/releases/latest">
    <img src="https://img.shields.io/github/v/release/Amaterasu106/ExpressiveCalc?style=flat-square&color=6750A4" alt="Latest Release" />
  </a>
  <img src="https://img.shields.io/badge/Android-8.0%2B-256B4E?style=flat-square" alt="Android 8.0+" />
  <img src="https://img.shields.io/badge/Size-~77%20KB-0061A4?style=flat-square" alt="APK Size" />
  <img src="https://img.shields.io/badge/License-MIT-8C5D00?style=flat-square" alt="MIT License" />
</p>

---

## Highlights

- **Material 3 Expressive Design**
  - Seamless flat edge-to-edge display with slender auto-sizing numerals
  - Custom spring-physics morphing keys (`Expressive`, `Pill`, and `Squircle` shapes)
  - Adaptive vector icon with monochrome themed icon support (Android 13+)
  - Haptic feedback & smooth modal bottom sheets
- **Live Theme Switcher**
  - **Appearance:** System / Light / Dark + **AMOLED Pure Black** toggle
  - **8 Curated Palettes:** Dynamic (Material You wallpaper on Android 12+), Lavender, Botanical, Ocean, Terracotta, Citrus, Berry, Graphite
  - Instant preview across the entire app without losing your expression
- **4 Built-in Modes**
  1. **Calculator (Standard & Scientific):** Live preview, floating-point noise cleanup (`0.1 + 0.2 = 0.3`), implicit multiplication, smart percentages (`200+10% = 220`), trig/inverse/hyperbolic functions, `DEG`/`RAD`, `ln`/`log`, powers/roots, Lanczos Gamma factorial, memory register (`MC`/`MR`/`M+`/`M−`), `Ans`, and persistent searchable history (grouped by Today / Yesterday / Earlier)
  2. **Unit Converter:** 11 NIST-accurate categories (Length, Weight, Temperature, Area, Volume, Speed, Time, Data, Energy, Pressure, Angle) with animated swap
  3. **Programmer:** Simultaneous `HEX` / `DEC` / `OCT` / `BIN` display, `QWORD` / `DWORD` / `WORD` / `BYTE`, bitwise ops (`AND`, `OR`, `XOR`, `NOT`, `<<`, `>>`, `MOD`)
  4. **Finance Tools:** Tip & Split Bill, Discount with tax, and Loan / EMI with visual Principal vs. Interest bar

## Screenshots

<p align="center">
  <img src="assets/screenshots/calculator.jpg" width="240" alt="Standard Calculator" />
  <img src="assets/screenshots/scientific.jpg" width="240" alt="Scientific Calculator" />
  <img src="assets/screenshots/unit-converter.jpg" width="240" alt="Unit Converter" />
</p>

## Install

Download `ExpressiveCalc.apk` from the [Releases](https://github.com/Amaterasu106/ExpressiveCalc/releases) page.

## Build from Source

Requires OpenJDK 17+, `aapt2`, `d8`, `apksigner`, and Android API 35 `android.jar`.

```bash
chmod +x build.sh
ANDROID_HOME=/path/to/android-sdk \
KEYSTORE_PATH=/path/to/release.jks \
KEYSTORE_PASS=... KEY_PASS=... KEY_ALIAS=expressive \
./build.sh
```

Unit tests for the math, programmer, and unit converter engines live in `build_tools/EngineTest.java`.

## License

MIT License — see [LICENSE](LICENSE).
