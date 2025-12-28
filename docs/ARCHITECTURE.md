# Architecture Documentation

## Overview

Echoes Between Notifications follows Clean Architecture principles with a clear separation between layers:

```
┌─────────────────────────────────────────────────────────────┐
│                      Presentation Layer                      │
│  ┌─────────────┐  ┌──────────────┐  ┌────────────────────┐ │
│  │   Screens   │  │  Components  │  │    ViewModels      │ │
│  │  (Compose)  │  │  (Compose)   │  │  (State + Events)  │ │
│  └─────────────┘  └──────────────┘  └────────────────────┘ │
└─────────────────────────────────────────────────────────────┘
                              │
                              ▼
┌─────────────────────────────────────────────────────────────┐
│                       Domain Layer                           │
│  ┌─────────────────────────┐  ┌───────────────────────────┐ │
│  │        Models           │  │        Use Cases          │ │
│  │ RoomObject, Room,       │  │  RoomMutationUseCase      │ │
│  │ GameState, RoomChange   │  │  (generate, mutate, score)│ │
│  └─────────────────────────┘  └───────────────────────────┘ │
└─────────────────────────────────────────────────────────────┘
                              │
                              ▼
┌─────────────────────────────────────────────────────────────┐
│                        Data Layer                            │
│  ┌─────────────────────────┐  ┌───────────────────────────┐ │
│  │      Repository         │  │    Local (Room DB)        │ │
│  │  GameRepository         │  │  DAOs, Entities           │ │
│  └─────────────────────────┘  └───────────────────────────┘ │
└─────────────────────────────────────────────────────────────┘
```

## Layer Details

### Presentation Layer

**Components:**
- `MainActivity.kt` - Entry point, sets up Compose and navigation
- `GameViewModel.kt` - Manages UI state and handles user interactions
- `ui/screens/` - Full-screen composables (MainMenu, Game, Settings, etc.)
- `ui/components/` - Reusable UI components (RoomObjectView, GameButton, etc.)
- `ui/theme/` - Material 3 theming

**State Management:**
- Uses StateFlow for reactive UI updates
- Single source of truth in ViewModel
- Unidirectional data flow

### Domain Layer

**Models:**
- `RoomObject` - Represents an object in the room (position, color, type)
- `Room` - Container for objects with level and seed
- `RoomChange` - Sealed class for different change types
- `GameState` - Current game session state
- `GameSettings` - User preferences

**Use Cases:**
- `RoomMutationUseCase` - Core game logic:
  - `generateRoom()` - Creates deterministic room layouts
  - `mutateRoom()` - Applies changes based on seed
  - `validateGuess()` - Checks player guesses
  - `calculateScore()` - Computes level score

### Data Layer

**Repository:**
- `GameRepository` - Abstracts data sources, provides domain models

**Local Database (Room):**
- `GameDatabase` - Room database configuration
- `GameStateDao` - Game state CRUD operations
- `RoomObjectDao` - Object persistence
- `PlayerProgressDao` - Progress tracking
- `GameSettingsDao` - Settings persistence

## Key Patterns

### Lifecycle Integration

```kotlin
class GameLifecycleObserver : DefaultLifecycleObserver {
    override fun onStop(owner: LifecycleOwner) {
        // App backgrounded - trigger mutation
        pauseTimestamp = System.currentTimeMillis()
        hasPausedThisSession = true
    }
    
    override fun onStart(owner: LifecycleOwner) {
        // App resumed - emit pause event
        if (hasPausedThisSession) {
            _pauseEvent.value = PauseEvent(...)
        }
    }
}
```

### Deterministic Mutations

```kotlin
fun mutateRoom(room: Room, level: Int): Pair<Room, List<RoomChange>> {
    val random = Random(room.seed + level * 1000)
    // Same seed always produces same changes
    // ...
}
```

### State Flow

```
User Action → ViewModel → UseCase → Repository → Database
                ↓
           UI State ← ViewModel ← Observe Changes
```

## Data Flow

### New Game Flow
1. User taps "Start Game"
2. ViewModel calls `startNewGame()`
3. UseCase generates room with random seed
4. Repository saves to Room database
5. UI state updates with new room objects

### Pause/Resume Flow
1. User backgrounds app
2. ProcessLifecycleOwner triggers `onStop`
3. GameLifecycleObserver records timestamp
4. User resumes app
5. `onStart` calculates pause duration
6. ViewModel receives PauseEvent
7. UseCase mutates room deterministically
8. Repository saves new state
9. UI updates to show mutated room

### Guess Flow
1. User taps object
2. ViewModel checks against changes list
3. Haptic feedback (if enabled)
4. UI updates found state
5. If all found → level complete

## Threading

- **Main Thread**: UI, ViewModel state updates
- **IO Dispatcher**: Database operations (via Room + Flow)
- **Default Dispatcher**: Use case computations

## Dependencies

```
app
├── Compose BOM (UI framework)
├── Room (Database)
├── Lifecycle (ProcessLifecycleOwner)
├── Navigation Compose
├── DataStore (Preferences)
├── AdMob (Ads)
└── Coroutines (Async)
```

## Testing Strategy

1. **Unit Tests**: Domain logic, entities, converters
2. **Integration Tests**: Repository with in-memory database
3. **UI Tests**: Compose testing (TODO)

## Security Considerations

- No network calls for game logic (offline-first)
- AdMob uses test IDs only in code
- No sensitive data collection
- State stored only locally
