# NewsFlowApp

A news feed app for Android and iOS built with **Kotlin Multiplatform Mobile (KMM)**.

## About

NewsFlowApp shares business logic in Kotlin and uses native UI: **Jetpack Compose** on Android and **SwiftUI** on iOS.

- **Material You** theming with dynamic color on Android
- **Dark and light** themes
- **Offline cache** — read saved articles without a connection
- **Global news** — country-specific feeds

## Build & Run

### Requirements

- JDK 17+
- Android Studio (for Android)
- Xcode (for iOS, macOS only)
- [News API](https://newsapi.org) key

### Setup

1. Clone the repository.

2. **News API key** (never commit the key):
   - Copy `local.properties.example` to `local.properties` and add:
   ```properties
   NEWS_API_KEY=your_newsapi_key_here
   ```
   - Or set the `NEWS_API_KEY` environment variable.  
   - `local.properties` is gitignored.

3. **(Optional)** For Firebase Crashlytics/Analytics, add `google-services.json` to the `androidApp` directory, or remove the Firebase-related dependencies from the Gradle files if you do not use them.

### Android

```bash
./gradlew :androidApp:assembleDebug
```

APK output: `androidApp/build/outputs/apk/`

### iOS

```bash
./gradlew :shared:embedAndSignAppleFrameworkForXcode
```

Then open `iosApp/iosApp.xcodeproj` in Xcode and run the app.

## Project structure

```
NewsFlowApp/
├── androidApp/          # Android app (Jetpack Compose)
├── iosApp/               # iOS app (SwiftUI)
├── shared/               # KMM shared module
│   ├── commonMain/       # Shared Kotlin (ViewModels, data, utils)
│   ├── androidMain/      # Android-specific code
│   └── iosMain/          # iOS-specific code
└── build.gradle.kts
```

### Package layout (shared)

- `app.newsflow` — root
  - `data` — local/remote data sources, repositories, models
  - `domain` — domain models, use cases, repository interfaces
  - `presentation` — screen state and shared ViewModels
  - `utils` — utilities, extensions, serialization
- `app.newsflow.database` — SQLDelight database

### Android app

- `app.newsflow.android` — DI, Compose UI, theme

## Tech stack

- **Kotlin Multiplatform Mobile** — shared logic for Android and iOS
- **Kotlin Coroutines & Flow** — async and reactive state
- **Jetpack Compose** (Android) / **SwiftUI** (iOS)
- **SQLDelight** — local DB for saved articles
- **Ktor** — HTTP client
- **Kotlin Serialization** — JSON
- **Hilt** — Android dependency injection
- **News API** — news data

## Architecture

- **MVVM** — Model · View · ViewModel
- **Shared ViewModels** — only the UI is platform-specific; state and logic are shared
- **Unidirectional data flow** — Flow-based state

## License

MIT License. See [LICENSE](LICENSE) for details.
