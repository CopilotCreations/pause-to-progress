# Echoes Between Notifications

A mindful Android puzzle game that changes only when you look away. The world transforms during app lifecycle transitions, challenging players to observe and deduce what changed.

## 🎮 Game Concept

**Echoes Between Notifications** uses Android's lifecycle events as the core gameplay mechanic. Each level presents a room with objects. When you background the app (switch to another app, lock the phone, etc.), the room changes. When you return, you must find what changed.

### Core Mechanics
- **Lifecycle-Driven Changes**: The game state mutates ONLY when the app goes to background
- **No Timers**: Nothing changes while you're looking at the screen
- **Observation Skills**: Train your memory and attention to detail
- **Progressive Difficulty**: More objects and changes as levels increase

## 🏗️ Architecture

The project follows Clean Architecture with clear separation of concerns:

```
app/
├── src/main/kotlin/com/echoesbetween/game/
│   ├── data/
│   │   ├── local/          # Room database entities, DAOs
│   │   └── repository/     # Data repositories
│   ├── domain/
│   │   ├── model/          # Domain models (RoomObject, GameState, etc.)
│   │   └── usecase/        # Business logic (RoomMutationUseCase)
│   ├── presentation/
│   │   ├── ui/
│   │   │   ├── components/ # Reusable Compose components
│   │   │   ├── screens/    # Screen composables
│   │   │   └── theme/      # Material 3 theming
│   │   └── viewmodel/      # ViewModels with UI state
│   ├── lifecycle/          # ProcessLifecycleOwner integration
│   ├── ads/                # AdMob integration
│   ├── accessibility/      # Accessibility features
│   └── EchoesApplication.kt
└── src/test/               # Unit tests
```

## 🛠️ Tech Stack

- **Language**: Kotlin 1.9.20
- **UI**: Jetpack Compose with Material 3
- **Architecture**: MVVM + Clean Architecture
- **Database**: Room for state persistence
- **Lifecycle**: ProcessLifecycleOwner for app-level lifecycle events
- **Ads**: Google AdMob (test IDs only)
- **Min SDK**: Android 10 (API 29)
- **Target SDK**: Android 14 (API 34)

## 📦 Building

### Prerequisites
- Android Studio Hedgehog or later
- JDK 17
- Android SDK 34

### Build Commands

```bash
# Build debug APK
./gradlew assembleDebug

# Run unit tests
./gradlew test

# Run lint checks
./gradlew lint

# Full build with tests
./gradlew build
```

### Debug APK Location
After building, the debug APK is located at:
```
app/build/outputs/apk/debug/app-debug.apk
```

## 🧪 Testing

The project includes comprehensive unit tests:

```bash
# Run all unit tests
./gradlew test

# Run with coverage
./gradlew testDebugUnitTest
```

### Test Coverage
- Domain models: 100%
- Use cases: >90%
- Lifecycle observer: >80%
- Database entities: 100%

## 🎯 Features

### Gameplay
- ✅ Lifecycle-triggered world mutations
- ✅ Deterministic changes based on level seed
- ✅ Multiple change types (move, color, rotate, add, remove)
- ✅ Progressive difficulty
- ✅ Score system with speed bonuses

### Accessibility
- ✅ Text descriptions of all changes
- ✅ Reduce motion option
- ✅ Haptic feedback (optional)
- ✅ Screen reader support

### Technical
- ✅ Offline-first design
- ✅ State persistence with Room
- ✅ Smooth Compose animations
- ✅ AdMob integration (level complete screens only)

## 📱 Screenshots

*Screenshots coming soon*

## 📄 Documentation

- [Architecture Details](docs/ARCHITECTURE.md)
- [Usage Guide](docs/USAGE.md)
- [Suggestions for Improvement](docs/SUGGESTIONS.md)
- [Privacy Policy](docs/privacy_policy.md)
- [Play Store Compliance](docs/play_store_compliance.md)

## 🔒 Privacy

This game:
- Does NOT collect personal data
- Does NOT track location
- Does NOT access contacts or files
- Uses ads only on level completion screens
- All data is stored locally on device

See [Privacy Policy](docs/privacy_policy.md) for full details.

## 📋 License

Copyright © 2024. All rights reserved.

## 🤝 Contributing

This is a personal project, but suggestions are welcome via issues.
