# Orion Store Submission Guide — Expressive Calc

Submission tracking and metadata for [`RookieEnough/Orion-Data`](https://github.com/RookieEnough/Orion-Data).
Previous issue [`#5095`](https://github.com/RookieEnough/Orion-Data/issues/5095) was closed as `not_planned` on 2026-12-28 (without comment).

## 1. Repository & Release
- **GitHub repo:** `https://github.com/Amaterasu106/ExpressiveCalc` (Public, MIT License)
- **Release tag:** `v1.0.0`
- **Attached asset:** `ExpressiveCalc.apk` (`com.expressive.calc`)
- **Icon URL:** `https://raw.githubusercontent.com/Amaterasu106/ExpressiveCalc/main/assets/icon.png`

## 2. Pre-Resubmission Checklist
- [x] Public repo with MIT License
- [x] Unique `id` (`expressive-calc`), `packageName` (`com.expressive.calc`), and description distinguishing it from `sebsies/ExpressiveCalc` (One UI root module)
- [x] Valid 512×512 PNG icon (`assets/icon.png`)
- [x] 3 app screenshots added under `assets/screenshots/` (`calculator.jpg`, `scientific.jpg`, `unit-converter.jpg`)
- [x] Portable `build.sh` with env-based signing config
- [x] All **11 Java source files** present under `src/com/expressive/calc/` (9 missing files recovered from `v1.0.0` `ExpressiveCalc.apk`; verified via full `aapt2` + `javac` + `d8` build and `EngineTest` **40/40 passed**):
  - `MainActivity.java`
  - `MathEngine.java`
  - `PrefsStore.java`
  - `ProgrammerEngine.java`
  - `RatioBarView.java`
  - `SegmentedPillView.java`
  - `ThemePalette.java`
  - `ThemeSwatchView.java`
  - `UnitConverter.java`
- [ ] *(Recommended)* Re-sign the next release APK with a dedicated release keystore instead of `debug.jks` (keep the keystore private and gitignored).

## 3. Orion-Data Re-Submission Issue
Open a new issue at:
`https://github.com/RookieEnough/Orion-Data/issues/new`

**Title:**
```text
App Submission [1 App] - Expressive Calc
```

**Body:**
````markdown
### App Submission Request

I would like to submit the following apps to Orion Store.

```json
[
  {
    "name": "Expressive Calc",
    "id": "expressive-calc",
    "description": "Standalone Material 3 Expressive Android calculator app (not a root/One UI module) with scientific functions, 11-category unit converter, 64-bit programmer mode, finance tools (Tip, Discount, EMI), searchable history, and 8 live themes including Dynamic Material You and AMOLED black.",
    "icon": "https://raw.githubusercontent.com/Amaterasu106/ExpressiveCalc/main/assets/icon.png",
    "repoUrl": "https://github.com/Amaterasu106/ExpressiveCalc",
    "githubRepo": "Amaterasu106/ExpressiveCalc",
    "gitlabRepo": "",
    "gitlabDomain": "",
    "codebergRepo": "",
    "releaseKeyword": "apk",
    "packageName": "com.expressive.calc",
    "category": "Utility",
    "author": "Amaterasu106",
    "downloadUrl": "",
    "screenshots": [
      "https://raw.githubusercontent.com/Amaterasu106/ExpressiveCalc/main/assets/screenshots/calculator.jpg",
      "https://raw.githubusercontent.com/Amaterasu106/ExpressiveCalc/main/assets/screenshots/scientific.jpg",
      "https://raw.githubusercontent.com/Amaterasu106/ExpressiveCalc/main/assets/screenshots/unit-converter.jpg"
    ],
    "platform": "Android"
  }
]
```
````

## 4. After Maintainer Approval
Once a maintainer adds the `approved` label, Orion Data's `app_submission.yml` workflow automatically adds Expressive Calc to `apps.json`. Every future GitHub release with an `.apk` asset auto-updates in Orion Store.
