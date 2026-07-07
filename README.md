# TS-RP Bank — Android Banking App

A modern, production-grade Android banking client built with **Kotlin**, **Jetpack Compose**, **Material Design 3**, **MVVM**, **Room**, **Retrofit**, **Hilt**, and **Coroutines**. Full Arabic (RTL) and English support, dark/light themes, biometric login, encrypted local storage, and a clean architecture ready to wire to a real backend.

> Brand identity is original to **TS-RP Bank** — no real-bank assets, names, or trademarks are used.

---

## ✨ Features

### Screens
- **Splash** — branded animated intro
- **Login** — username/password, *Remember me*, **Forgot password**, **Biometric / Fingerprint** sign-in
- **Home** — greeting, total balance (with hide toggle), accounts pill tags, **6 quick actions**, cards carousel, recent transactions
- **Transfers** — tabs for *Own accounts / Beneficiary / Quick transfer*, dropdown selectors, save-as-beneficiary, amount + note, success animation
- **Beneficiaries** — list + add/delete saved beneficiaries
- **Accounts** — Current + Savings balances, IBAN, account number, *View Statement*
- **Statement** — full per-account transaction list with relative + full dates
- **Cards** — virtual + physical, reveal/hide, freeze/unfreeze, change PIN dialog
- **QR Pay** — scanner placeholder, ready for ML-Kit / ZXing integration
- **Notifications** — typed (transfer/security/bill/login/system), mark all read
- **Profile** — avatar, info, edit dialog, change password, **language switcher** (AR/EN), **theme switcher** (System/Light/Dark), logout

### Architecture
- **MVVM** + **UDF** (state flows + intent methods on each ViewModel)
- **Clean layering**: `data` (local + remote + repository) → `viewmodel` → `ui` (screens/components)
- **Hilt** for DI (Application / ViewModel / Repository / DataStore / Room / Retrofit / OkHttp / Json)
- **Navigation Component** (Compose) with bottom-bar shell
- **StateFlow** + **SharingStarted.WhileSubscribed** for lifecycle-correct streams

### Data layer
- **Room** entities + DAOs for `users`, `accounts`, `cards`, `transactions`, `beneficiaries`, `notifications`
- **Retrofit** API definition with kotlinx-serialization converter (ready to plug into any backend)
- **DataStore Preferences** for settings (theme, language, remember-me, session token, last activity)
- **Repositories** with sealed result types (`LoginResult`) and offline-first seeding

### Security
- **Android Keystore (AES-GCM 256)** wrapper (`KeystoreCrypto`)
- **Salted SHA-256 password hasher** with 10k rounds and constant-time compare
- **Biometric / Fingerprint** prompt (`androidx.biometric`)
- **FLAG_SECURE** on the host activity (blocks screenshots + recents preview)
- **Idle session timeout** (5 min default) with auto-clear
- `usesCleartextTraffic="false"` and only `INTERNET` / biometric / camera permissions

### Design system
- **Material Design 3** with custom **navy + gold** palette
- Dynamic **light / dark** color schemes following M3 token model
- **Soft corners** (16dp / 22dp), **elevation tokens**, **state layers**
- Smooth **Compose animations** (infinite scale on splash, fade/slide transitions, animated visibility)
- **Edge-to-edge** with proper light/dark status-bar appearance
- **RTL** support — all layouts flip correctly when locale is Arabic

### Internationalization
- `values/strings.xml` (English) + `values-ar/strings.xml` (Arabic)
- Runtime locale switching via `AppSettingsViewModel.setLanguage`
- Persisted across launches in DataStore

---

## 🚀 Getting started

### Prerequisites
- **Android Studio Hedgehog (2023.1)** or newer
- **JDK 17**
- **Android SDK 34** installed
- Kotlin **2.0+**, AGP **8.5+**

### Open the project
1. Clone or download this repository.
2. Open Android Studio → **Open** → select `TS-RP-Bank/`.
3. Android Studio will generate the **Gradle wrapper jar** automatically on first sync (or run `gradle wrapper --gradle-version 8.9` once from a terminal inside the project).
4. Create `local.properties` from the example:
   ```bash
   cp local.properties.example local.properties
   ```
   Then point `sdk.dir` to your Android SDK.
5. Let Gradle sync. Then **Run › app**.

### Demo credentials (offline mode)
The app auto-seeds a demo user on first launch:

| Username | Password |
|----------|----------|
| `demo`   | `1234`   |

It also seeds two accounts (Current + Savings), two cards, five transactions, and three notifications so the UI is fully populated without a backend.

> To switch to a real backend: edit `BASE_URL` in `app/build.gradle.kts` and implement the API endpoints defined in `TSRPApi.kt`. The repositories will keep working as the offline source of truth.

---

## 🧱 Build

```bash
# Debug APK
./gradlew assembleDebug

# Release APK (set signing config in app/build.gradle.kts first)
./gradlew assembleRelease

# Install on connected device
./gradlew installDebug
```

Output: `app/build/outputs/apk/debug/app-debug.apk`

---

## 🗂 Project layout

```
TS-RP-Bank/
├── app/
│   ├── build.gradle.kts
│   ├── proguard-rules.pro
│   └── src/main/
│       ├── AndroidManifest.xml
│       ├── res/                  # themes, colors, strings (AR+EN), launcher icons
│       └── java/com/tsrp/bank/
│           ├── TSApp.kt          # @HiltAndroidApp
│           ├── MainActivity.kt   # FragmentActivity + Compose host + FLAG_SECURE
│           ├── di/               # Hilt AppModule
│           ├── data/
│           │   ├── local/        # Room DB, entities, DAOs, SettingsStore
│           │   ├── remote/       # Retrofit API + DTOs
│           │   └── repository/   # AuthRepository, BankRepository
│           ├── security/         # Keystore, Hasher, Biometric, Session, Protector
│           ├── viewmodel/        # All ViewModels (StateFlow-based)
│           ├── ui/
│           │   ├── theme/        # M3 Color, Typography, Shapes, Theme
│           │   ├── components/   # Reusable composables (BankCard, CardSurface…)
│           │   └── screens/      # splash, login, home, transfer, accounts, cards, notifications, profile
│           ├── navigation/       # Routes + AppNavGraph
│           └── utils/            # Format, Greeting
├── gradle/libs.versions.toml     # Centralized dependency catalog
├── settings.gradle.kts
├── build.gradle.kts
└── README.md
```

---

## 🎨 Brand tokens

| Token            | Light       | Dark        |
|------------------|-------------|-------------|
| Primary          | `#0B2447`   | `#5B7FCB`   |
| Secondary (gold) | `#D4AF37`   | `#E6C45E`   |
| Background       | `#F6F8FB`   | `#0A0F1F`   |
| Surface          | `#FFFFFF`   | `#121A33`   |
| Success          | `#2E7D32`   | `#66BB6A`   |
| Error            | `#C62828`   | `#EF5350`   |

See `ui/theme/Color.kt` for the full palette.

---

## 🛡 Security checklist

- ✅ Biometric / device-credential sign-in
- ✅ Hashed + salted credentials (no plaintext storage)
- ✅ AES-GCM via Android Keystore for sensitive fields
- ✅ `FLAG_SECURE` blocks screenshots & recents preview
- ✅ Auto-logout after 5 min idle (configurable in `SessionManager.IDLE_TIMEOUT_MS`)
- ✅ Backups excluded for auth/biometric prefs (`backup_rules.xml`, `data_extraction_rules.xml`)
- ✅ `usesCleartextTraffic="false"` — TLS only

---

## 🧭 Extending

- **Wire real backend**: implement `TSRPApi` endpoints and swap `BankRepository` to use the API as the source of truth (with Room as the offline cache).
- **Real QR scanner**: drop in CameraX + ML-Kit inside `QrPayScreen.kt`.
- **Push notifications**: integrate Firebase Cloud Messaging and route to `NotificationDao`.
- **Charts**: add MPAndroidChart or Vico to the Statement screen.
- **Localization**: add a new `values-xx/strings.xml` to ship additional languages.

---

## 📝 License

MIT — Free to use, modify, and ship. No attribution required, but appreciated.

---

**TS-RP Bank — Banking, Reimagined.**