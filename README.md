# K53 Pass (`com.perpcorp.k53pass`)

<div align="center">

[![Android CI/CD — Build, Test & Release APK](../../actions/workflows/android-ci-cd.yml/badge.svg)](../../actions/workflows/android-ci-cd.yml)
![Platform](https://img.shields.io/badge/Platform-Android%20(API%2024%E2%80%9336)-0B7A4B?style=flat-square&logo=android)
![UI](https://img.shields.io/badge/UI-Jetpack%20Compose%20M3-155EEF?style=flat-square&logo=jetpackcompose)
![Persistence](https://img.shields.io/badge/Offline%20First-Room%20%2B%20Firestore%20Sync-F59E0B?style=flat-square)
![Exam Format](https://img.shields.io/badge/K53%20Format-68%20Questions%20%7C%20Codes%201%2C%202%20%26%203-161B22?style=flat-square)

**Offline-first South African K53 Learner's Licence prep app with randomized 68-question mock exams, instant-feedback topic quizzes, 32 custom vector SARTSM road sign flashcards, Room persistence, and optional Google Sign-In cloud backup.**

<p align="center">
  <img src="app/src/main/res/drawable/img_k53_emblem_banner.jpg" alt="K53 Pass Emblem Banner" width="100%" style="border-radius: 12px; box-shadow: 0 4px 12px rgba(0,0,0,0.15);"/>
</p>

[Quick Navigation](#-interactive-explorer) • [Try a Mini K53 Quiz](#-interactive-k53-mini-quiz-try-right-here) • [Architecture](#-architecture--data-flow) • [Build & CI/CD](#-cicd-pipeline--release-apk)

</div>

---

## 🧭 Interactive Explorer

<details open>
<summary><b>1. What's Inside — Real Production Implementation (Zero Stubs)</b></summary>

Every screen, database table, vector road sign, exam rule, and sync path in **K53 Pass** is fully implemented:

| Module | Implementation | Highlights |
| :--- | :--- | :--- |
| **Question Engine** | `K53QuestionBank.kt` | **98 curated K53 questions** filtered by vehicle code (`CODE_1`, `CODE_2`, `CODE_3`) with shuffled question & option order on every run. |
| **Mock Exam & Quiz Engine** | `PracticeSessionViewModel.kt` | **68-question timed exam** (60 min countdown, auto-submit on expiry, question navigator grid, flag-for-review) + **Quick Topic Quizzes** with locked instant explanations. |
| **Authentic K53 Scoring** | `K53Models.kt` & `ScoreResultScreen.kt` | Enforces **independent section pass marks**: Rules ≥22/30, Signs ≥23/30, Controls ≥6/8. Failing one section fails the sitting, with mistake-only answer filtering. |
| **SARTSM Vector Signs** | `RoadSignCanvas.kt` & `K53SignBank.kt` | **32 custom Compose `Canvas` road signs** (Regulatory, Warning, Guidance, Temporary, Road Markings & Signals) with 3D flip flashcards and grid reference view. |
| **Driving School Booking** | `BookingScreen.kt` & `K53Models.kt` | Book **Kasi Driving School** learner classes, yard practice & road-driving lessons (Code 1/2/3, Manual/Auto, Material 3 `DatePickerDialog`, time slots) with direct [Facebook Page](https://www.facebook.com/KasiDrivingSchool/?wtsid=rdr_0pgnAFgVzRALsNE82&from_intent_redirect=1) + Android Sharesheet handoff. |
| **Offline-First Room DB** | `K53LocalDatabase.kt` | Local SQLite v2 storage (`local_profile`, `local_test_attempts`, `local_sign_mastery`, `local_bookings`) with `MIGRATION_1_2` so the entire app works offline with no login required. |
| **Optional Cloud Backup** | `ProgressSyncRepository.kt` & `GoogleAuthHelper.kt` | Google Sign-In via Jetpack `CredentialManager` (`GetSignInWithGoogleOption`), automatic offline-to-Firestore backfill (`profile`, `testAttempts`, `signMastery`, `bookings`), and strict owner-only `firestore.rules`. |
| **Adaptive Compose UI** | `MainActivity.kt` & `ui/screens/*` | Edge-to-edge M3 theme, 5-tab `NavigationBar` on phones and `NavigationRail` on ≥600dp tablets/foldables, custom typography & adaptive launcher icon. |

</details>

<details>
<summary><b>2. K53 Vehicle Codes & Independent Pass Mark Reference</b></summary>

| Vehicle Code | Coverage | Rules Pass Mark | Signs Pass Mark | Controls Pass Mark |
| :--- | :--- | :---: | :---: | :---: |
| **Code 1** (`CODE_1`) | Motorcycles, scooters & tricycles (`16+` ≤125cc, `18+` >125cc) | **22 / 30** (max 8 errors) | **23 / 30** (max 7 errors) | **6 / 8** (max 2 errors) |
| **Code 2** (`CODE_2`) | Light motor vehicles ≤3,500 kg GVM (`17+`) | **22 / 30** (max 8 errors) | **23 / 30** (max 7 errors) | **6 / 8** (max 2 errors) |
| **Code 3** (`CODE_3`) | Heavy motor & articulated vehicles >3,500 kg GVM (`18+`) | **22 / 30** (max 8 errors) | **23 / 30** (max 7 errors) | **6 / 8** (max 2 errors) |

</details>

---

## 🎯 Interactive K53 Mini-Quiz (Try Right Here!)

Test yourself directly in this README — expand each question to reveal the answer and official K53 rule.

<details>
<summary><b>Q1 (Rules of the Road):</b> What is the general maximum speed limit inside an urban area in South Africa when no speed sign is posted?</summary>

- **A.** `60 km/h` ✅
- **B.** `80 km/h`
- **C.** `50 km/h`
- **D.** `70 km/h`

> **K53 Rule:** Under the National Road Traffic Act, the default general speed limit inside an urban area is **60 km/h** unless another limit is indicated by a road sign.

</details>

<details>
<summary><b>Q2 (Road Signs & Signals):</b> A yellow-backed temporary speed limit sign showing `40` is placed beside a permanent `80 km/h` sign. Which limit applies?</summary>

- **A.** `80 km/h`
- **B.** `60 km/h` (average of both)
- **C.** `40 km/h` ✅
- **D.** `40 km/h` only for Code 3 trucks

> **K53 Rule:** Temporary yellow SARTSM signs (**TR201-40**, **TW336**) always **override** permanent white/blue/green signs in roadworks or hazard zones.

</details>

<details>
<summary><b>Q3 (Vehicle Controls — Code 1 / 2 / 3):</b> Why must a Code 3 heavy vehicle driver visually inspect the fifth-wheel kingpin jaws and perform a tug test after coupling?</summary>

- **A.** To warm up the rear differential oil
- **B.** To verify the locking jaws are fully closed around the kingpin before driving ✅
- **C.** To bleed air out of the fuel line
- **D.** To calibrate the speedometer

> **K53 Rule:** A visual check of the locked fifth-wheel jaws combined with a gentle tug test prevents trailer separation on the road.

</details>

---

## 🏗 Architecture & Data Flow

```mermaid
flowchart TB
    UI["Jetpack Compose M3 Screens<br/>(Home, TestsHub, PracticeSession, ScoreResult, Flashcards, Booking, Progress)"]
    VM["ViewModels & StateFlow<br/>(DashboardViewModel, PracticeSessionViewModel)"]
    REPO["ProgressSyncRepository<br/>(Offline-First + Sync Coordinator)"]
    BANK["Offline Banks<br/>(98 Questions + 32 Canvas Signs)"]
    ROOM["Room SQLite<br/>(K53LocalDatabase)"]
    AUTH["CredentialManager<br/>(Optional Google Sign-In)"]
    CLOUD["Cloud Firestore<br/>(users/{uid}/* + firestore.rules)"]

    UI --> VM
    VM --> BANK
    VM --> REPO
    REPO --> ROOM
    AUTH --> REPO
    REPO -->|When Signed In| CLOUD
```

<details>
<summary><b>Project Directory Map</b></summary>

```text
app/src/main/java/com/perpcorp/k53pass/
├── MainActivity.kt                      # Edge-to-edge host, adaptive NavBar / NavRail, tab routing
├── auth/
│   ├── AuthScreen.kt                    # Optional Google Sign-In + "Continue Offline" flow
│   └── GoogleAuthHelper.kt              # Jetpack CredentialManager + Firebase Auth bridge
├── data/
│   ├── K53QuestionBank.kt               # 98 randomized K53 questions (Rules, Signs, Code 1/2/3 Controls)
│   ├── K53SignBank.kt                   # 32 SARTSM road sign definitions & driver actions
│   ├── ProgressSyncRepository.kt        # Room offline persistence + Firestore sync & backfill
│   ├── FirestoreErrorHandler.kt         # Structured Firestore error diagnostics
│   └── local/K53LocalDatabase.kt        # Room database, entities, and DAOs
├── model/K53Models.kt                   # Domain enums, quiz models, and Firestore POJOs
├── ui/
│   ├── components/
│   │   ├── CommonComponents.kt          # VehicleCodeSelector, SectionReadinessRow, PassFailBadge
│   │   └── RoadSignCanvas.kt            # Custom vector Compose Canvas renderer for all 32 signs
│   ├── screens/
│   │   ├── HomeScreen.kt                # Readiness dashboard, weak-area focus, quick launch
│   │   ├── TestsHubScreen.kt            # Mock exam & quick quiz launcher
│   │   ├── PracticeSessionScreen.kt     # Exam timer, navigator sheet, flagging & instant feedback
│   │   ├── ScoreResultScreen.kt         # Section pass/fail breakdown & mistake filter
│   │   ├── FlashcardsScreen.kt          # 3D flip deck & grid sign reference
│   │   ├── BookingScreen.kt             # Kasi Driving School practice & lesson booking + Facebook/Share handoff
│   │   └── ProgressScreen.kt            # History, stats, delete confirmation & optional cloud sync
│   └── theme/                           # Material 3 colors, shapes, bundled Google Fonts
└── viewmodel/
    ├── DashboardViewModel.kt            # Live profile, attempt history & sign mastery streams
    └── PracticeSessionViewModel.kt      # Timed exam loop, section scoring & persistence
```

</details>

---

## 🛠 Local Build & Test Commands

> **Prerequisites:** JDK 21, Android SDK (`API 36` / Build Tools), and Gradle `9.3.1` (note: this repo uses system `gradle` and `gradle/wrapper/gradle-wrapper.properties` rather than committing a binary `gradlew` jar).

```bash
# 1. Run all unit & Robolectric Compose UI tests
gradle :app:testDebugUnitTest

# 2. Build a Debug APK
gradle :app:assembleDebug

# 3. Build a signed Release APK locally (uses env vars expected by app/build.gradle.kts)
KEYSTORE_PATH=/path/to/upload-key.jks \
STORE_PASSWORD=your_store_password \
KEY_PASSWORD=your_key_password \
VERSION_CODE=10 \
VERSION_NAME=1.0.10 \
gradle :app:assembleRelease
```

---

## 🚀 CI/CD Pipeline & Release APK

The workflow in [`.github/workflows/android-ci-cd.yml`](.github/workflows/android-ci-cd.yml) runs automatically **on every push** (and pull requests / manual dispatches):

1. **Ascending Version Numbering:** Computes a strictly monotonic `VERSION_CODE` on every push using `VERSION_CODE_OFFSET + github.run_number` and `VERSION_NAME=1.0.${VERSION_CODE}`, injecting them into `app/build.gradle.kts`.
2. **Automated Verification:** Executes `gradle :app:testDebugUnitTest` (question bank invariants + Robolectric Compose end-to-end CUJ tests).
3. **Signed Release APK:** Builds `:app:assembleRelease`, packages `k53-pass-v<VERSION_NAME>-vc<VERSION_CODE>.apk` plus a `.sha256` checksum, uploads it as a GitHub Actions artifact, and creates a tagged GitHub Release on pushes.

<details>
<summary><b>Configuring Production Signing Secrets in GitHub</b></summary>

Without repository secrets, the CI workflow automatically signs builds with a temporary CI keystore (`alias: upload`) so every push still outputs a verifiable signed APK. For Play Store or persistent upgrades, add these **Repository Secrets** (`Settings → Secrets and variables → Actions`):

| Secret / Variable | Type | Description |
| :--- | :--- | :--- |
| `RELEASE_KEYSTORE_BASE64` | Secret | Base64-encoded JKS/PKCS12 keystore containing key alias `upload` (`base64 -w0 my-upload-key.jks`). |
| `RELEASE_STORE_PASSWORD` | Secret | Keystore password. |
| `RELEASE_KEY_PASSWORD` | Secret | Key password for alias `upload`. |
| `VERSION_CODE_OFFSET` | Variable *(optional)* | Integer offset added before `github.run_number` if migrating an existing Play Console track. |

</details>
