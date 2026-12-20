# Orion Store Submission Guide — Expressive Calc

Orion Store pulls apps from public GitHub/GitLab/Codeberg repositories and releases via [`RookieEnough/Orion-Data`](https://github.com/RookieEnough/Orion-Data).

## 1. Repository & Release
- **GitHub repo:** `https://github.com/Amaterasu106/ExpressiveCalc` (Public)
- **Release tag:** `v1.0.0`
- **Attached asset:** `ExpressiveCalc.apk` (`com.expressive.calc`)
- **Icon URL:** `https://raw.githubusercontent.com/Amaterasu106/ExpressiveCalc/main/assets/icon.png`

## 2. Orion-Data Issue Submission
Open a new issue at:
`https://github.com/RookieEnough/Orion-Data/issues/new`

**Title:**
```text
App Submission [1 App] - Expressive Calc
```

**Body:**
```markdown
### App Submission Request

I would like to submit the following apps to Orion Store.

```json
[
  {
    "name": "Expressive Calc",
    "id": "expressive-calc",
    "description": "Lightweight Material 3 Expressive Android calculator with scientific functions, 11-category unit converter, 64-bit programmer mode, finance tools (Tip, Discount, EMI), searchable history, and 8 live themes including Dynamic Material You and AMOLED black.",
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
    "screenshots": [],
    "platform": "Android"
  }
]
```
```

*(Note: Once you add app screenshots to `assets/screenshots/` on GitHub, you can also include their `raw.githubusercontent.com` URLs in the `"screenshots"` array!)*

## 3. After Maintainer Approval
Once a maintainer adds the `approved` label, Orion Data's `app_submission.yml` workflow automatically adds Expressive Calc to `apps.json`. Every future GitHub release with an `.apk` asset auto-updates in Orion Store.
