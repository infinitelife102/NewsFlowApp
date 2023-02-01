# NewsFlowApp — Development guide

## Environment

- **JDK**: 17 or higher recommended
- **Android**: Open the project in Android Studio and run the `androidApp` module
- **iOS**: Open `iosApp/iosApp.xcodeproj` in Xcode. Build the shared framework first:
  ```bash
  ./gradlew :shared:embedAndSignAppleFrameworkForXcode
  ```

## API key

- Get a key from [News API](https://newsapi.org) and add `NEWS_API_KEY=...` to `local.properties`
- `local.properties` is in `.gitignore` and must not be committed

## After changing the shared module

- After editing Kotlin in `shared/`, run Gradle sync for Android. For iOS, run `embedAndSignAppleFrameworkForXcode` again, then build in Xcode

## Tests

- Android unit tests: `./gradlew :shared:testDebugUnitTest`
- Shared code tests live in `shared/src/commonTest` and `androidTest`

## Packages and identifiers

- **Shared**: `app.newsflow`, database `app.newsflow.database`, utils `app.newsflow.utils`
- **Android**: `app.newsflow.android` (namespace and applicationId)
- **iOS**: Bundle ID `app.newsflow.ios`

## Replacing app icons

- **Android**: Edit `androidApp/src/main/res/drawable/app_logo_foreground.xml` (foreground vector), `mipmap-anydpi-v26/` (adaptive icon), and `values/app_logo_background.xml` (background color)
- **iOS**: Replace the PNG assets in `iosApp/iosApp/Assets.xcassets/AppIcon.appiconset/` for each required size
