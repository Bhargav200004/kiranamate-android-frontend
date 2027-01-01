# Kiranamate 🛒

**Your neighbourhood grocery list — organized, shared, and synced in real time.**

Kiranamate is an Android app that helps individuals, families, and roommates plan grocery shopping together without missing a thing. Manage your own personal shopping list or create shared groups with an invite code so everyone stays on the same page.

---

## 🎥 Video Demo

> **Loom Walkthrough:** _Coming soon — add your Loom link here!_

---

## 📸 Screenshots

| Sign-In & Welcome | Personal Grocery List | Shared Groups | Group Shopping List |
| :---: | :---: | :---: | :---: |
| _Add screenshot_ | _Add screenshot_ | _Add screenshot_ | _Add screenshot_ |

---

## ✨ Key Features

- **One-Tap Google Sign-In:** Passwordless onboarding via Android Credential Manager with personalized *Welcome* and *Welcome Back* popups.
- **Personal Grocery Lists:** Add, edit, delete, and mark items as *Purchased* or *Pending Purchase* with quantity, unit, and price tracking, grouped by date.
- **Shared Groups & Invite Codes:** Create a group for your household or roommates, share a 6-character invite code, and collaborate on a single shopping list.
- **Real-Time Updates:** Instant list sync across group members powered by Firebase Cloud Messaging (FCM) with Android 13+ notification support.
- **Smart Network & Server-Offline Handling:** Distinguishes between *No Internet Connection* (live `ConnectivityManager` monitoring) and *Server Unavailable* (automatic 10-attempt reconnect with manual retry).

---

## 🛠 Tech Stack

- **Language & UI:** Kotlin, Jetpack Compose, Material 3, Lottie Animations
- **Architecture:** MVVM + Repository Pattern, Hilt (Dependency Injection), Kotlin Coroutines & StateFlow
- **Networking & Auth:** Retrofit, OkHttp, Google Credential Manager (OAuth / JWT), DataStore
- **Real-Time & Release:** Firebase Cloud Messaging (FCM), R8/ProGuard Minification & Resource Shrinking

---

## 🚀 Getting Started

1. **Clone the repository** and open the project in **Android Studio**.
2. **Configure `local.properties`:**
   ```properties
   DEBUG_CLIENT_ID=your_debug_google_web_client_id
   RELEASE_CLIENT_ID=your_release_google_web_client_id

   # Optional — required only for signed release builds
   KEYSTORE_PATH=path/to/your/keystore.jks
   KEYSTORE_PASSWORD=your_keystore_password
   KEY_ALIAS=your_key_alias
   KEY_PASSWORD=your_key_password
   ```
3. **Add Firebase configuration:**
   - Place your `google-services.json` file inside the `app/` directory.
4. **Backend URLs:**
   - Configured per build type in `app/build.gradle.kts` (`BuildConfig.BASE_URL` for `debug` and `release`).
5. **Build & Run** the `debug` variant (`com.kiranamate.app.debug`) on an Android emulator or physical device (Min SDK 24).
