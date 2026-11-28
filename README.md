# Guess the Country 🌍

A flag-recognition quiz built with Kotlin and Jetpack Compose for the EMSI Mobile Development mini-project. The application logic and UI are implemented in a single `MainActivity.kt` file.

## Features

- Enter a player name and choose Easy, Medium, or Hard difficulty.
- Answer five flag questions using Unicode flag emoji.
- Get immediate answer feedback and earn 2 points per correct answer, for a maximum score of 10.
- Switch between light and dark themes during the quiz.
- Restart the quiz, play again with the same profile, or create a new profile.

## Difficulty timers

| Difficulty | Time per question |
| --- | ---: |
| Easy | 15 seconds |
| Medium | 10 seconds |
| Hard | 5 seconds |

## Requirements

- Android Studio with Android SDK Platform 37 installed.
- JDK 17 or newer (Android Studio's bundled JDK is suitable).
- An Android device or emulator running API 24 or newer.

Gradle downloads the required Android and Jetpack Compose dependencies during project sync.

## Open and run

1. Clone this repository and open its root folder in Android Studio.
2. Allow Gradle sync to finish and install any requested Android SDK components.
3. Select the `app` run configuration and an emulator or connected device.
4. Click **Run**.

To build a debug APK from a terminal:

```bash
./gradlew :app:assembleDebug
```

On Windows:

```powershell
.\gradlew.bat :app:assembleDebug
```

The APK is written to `app/build/outputs/apk/debug/app-debug.apk`.

## Run unit tests

```bash
./gradlew :app:testDebugUnitTest
```

On Windows:

```powershell
.\gradlew.bat :app:testDebugUnitTest
```

## Project structure

- `app/src/main/java/com/example/guessthecountry/MainActivity.kt` — activity, Compose screens, theme, question data, quiz state, and countdown.
- `app/src/main/AndroidManifest.xml` — launcher activity declaration.
- `app/build.gradle.kts` — Android, Kotlin Compose compiler, and Compose dependencies.

## Quiz questions

The quiz asks players to identify the flags of Morocco, Japan, Brazil, Canada, and Switzerland. Each question has three answer choices and only one correct answer.
