# 📰 NewsFlowApp

<p align="center">
  <img src="https://img.shields.io/badge/Kotlin-Multiplatform-purple?style=for-the-badge&logo=kotlin" alt="Kotlin Multiplatform" />
  <img src="https://img.shields.io/badge/Android-3DDC84?style=for-the-badge&logo=android&logoColor=white" alt="Android" />
  <img src="https://img.shields.io/badge/iOS-000000?style=for-the-badge&logo=apple&logoColor=white" alt="iOS" />
  <img src="https://img.shields.io/badge/License-MIT-yellow?style=for-the-badge" alt="License" />
</p>

---

### 🚀 Elevating Mobile Development with Kotlin Multiplatform

**NewsFlowApp** is a sophisticated, state-of-the-art news aggregator designed to showcase the power of **Kotlin Multiplatform Mobile (KMM)**. By bridging the gap between Android and iOS through a single shared codebase for business logic, this project exemplifies modern mobile architecture, performance optimization, and premium UI/UX design.

> [!TIP]
> This project demonstrates my ability to architect complex cross-platform solutions without compromising on the native feel and performance of each platform.

---

## 📸 visual Showcase

Experience the fluid interface across different categories. Each screen is meticulously crafted using **Jetpack Compose** (Android) and **SwiftUI** (iOS), providing a truly native experience.

<p align="center">
  <img src="image/headline.png" width="30%" alt="Headlines" />
  <img src="image/business.png" width="30%" alt="Business News" />
  <img src="image/sports.png" width="30%" alt="Sports News" />
</p>

---

## ✨ Key Features

- 💎 **Seamless Cross-Platform Shared Logic**: ViewModels, Repositories, and Data Sources are shared using KMM.
- 🎨 **Modern Native UI**: Fully implemented with **Jetpack Compose** (Android) and **SwiftUI** (iOS).
- 🌓 **Adaptive Theming**: Full support for Dark & Light modes with **Material You** dynamic coloring on Android.
- 💾 **Robust Offline Caching**: Powered by **SQLDelight**, ensuring a seamless reading experience even without an internet connection.
- 🌍 **Global Reach**: Real-time news aggregation from around the world via **News API**.
- 🛠️ **clean Architecture**: Strictly following **MVVM** and **Unidirectional Data Flow** for maximum testability and scalability.

---

## 🛠 Tech Stack & Tools

| Category | technologies |
| :--- | :--- |
| **Core** | Kotlin Multiplatform Mobile (KMM), Coroutines, Flow |
| **UI Frameworks** | Jetpack Compose (Android), SwiftUI (iOS) |
| **Networking** | Ktor HTTP Client, Kotlin Serialization |
| **Persistence** | SQLDelight (Multiplatform Local DB) |
| **Dependency Injection** | Hilt (Android-side integration) |
| **Data Source** | News API |

---

## 🏗 Architecture Overview

The project is architected with a heavy focus on **Separation of Concerns** and **Reusability**.

- **Shared Module (`shared`)**: Contains the "Brain" of the app — domain models, business rules, and data management.
- **Native Apps (`androidApp`, `iosApp`)**: Focused solely on rendering the UI and handling platform-specific capabilities.

```mermaid
graph TD
    A[News API] --> B(Ktor Client)
    B --> C[Repositories]
    D[(SQLDelight Cache)] <--> C
    C --> E[Shared ViewModels]
    E --> F{Platform UI}
    F --> G[Jetpack Compose - Android]
    F --> H[SwiftUI - iOS]
```

---

## 📂 Project Structure

```text
NewsFlowApp/
├── androidApp/          # Android Native UI (Jetpack Compose)
├── iosApp/               # iOS Native UI (SwiftUI)
├── shared/               # The Multiplatform Core
│   ├── commonMain/       # Shared ViewModels, Repositories, Data Logic
│   ├── androidMain/      # Android-specific implementations
│   └── iosMain/          # iOS-specific implementations
└── image/                # Visual assets & Screenshots
```

---

## 🔧 Getting Started

### 1. Prerequisites
- **JDK 17+**
- **Android Studio** (for Android development)
- **Xcode** (for iOS development, macOS required)

### 2. Setup API Key
Get your free API key from [News API](https://newsapi.org).
Create a `local.properties` file in the root directory:
```properties
NEWS_API_KEY=your_api_key_here
```

### 3. Build & Run
- **Android**: Run the `:androidApp` module in Android Studio.
- **iOS**: 
  ```bash
  ./gradlew :shared:embedAndSignAppleFrameworkForXcode
  ```
  Then open `iosApp/iosApp.xcodeproj` and run.

---
