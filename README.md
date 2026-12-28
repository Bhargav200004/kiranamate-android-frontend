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

- **One-Tap Google Sign-In:** Quick, passwordless onboarding using Android Credential Manager with personalized welcome popups for new and returning users.
- **Personal Grocery Lists:** Add, edit, delete, and mark items as *Purchased* or *Pending* with quantity, unit, and price tracking, grouped by date.
- **Shared Groups & Invite Codes:** Create a group for your household or roommates, share a 6-character invite code, and collaborate on a single shopping list.
- **Real-Time Updates:** Instant list updates across group members powered by Firebase Cloud Messaging (FCM) push notifications.
- **Automatic Server-Offline Handling:** Detects when the backend server is unavailable, informs the user, and automatically retries reconnecting.

---

## 🛠 Tech Stack

- **Language & UI:** Kotlin, Jetpack Compose, Material 3, Lottie Animations
- **Architecture:** MVVM + Repository Pattern, Hilt (Dependency Injection), Kotlin Coroutines & StateFlow
- **Networking & Auth:** Retrofit, OkHttp, Google Credential Manager (OAuth / JWT), DataStore
- **Real-Time & Notifications:** Firebase Cloud Messaging (FCM)

---

## 🚀 Getting Started

1. **Clone the repository** and open the project in **Android Studio**.
2. **Add configuration:**
   - Add your Google Web Client ID to `local.properties`:
     ```properties
     CLIENT_ID=your_google_web_client_id
     ```
   - Place your `google-services.json` file inside the `app/` directory.
   - Update `BASE_URL` in `app/src/main/java/com/example/kiranamate_android_frontend/di/NetworkModule.kt` to point to your backend server.
3. **Build & Run** on an Android emulator or physical device (Min SDK 24).

