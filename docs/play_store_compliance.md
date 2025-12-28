# Google Play Store Compliance Document

**App Name:** Echoes Between Notifications  
**Package Name:** com.echoesbetween.game  
**Version:** 1.0.0  
**Target SDK:** 34 (Android 14)  
**Min SDK:** 29 (Android 10)

## Executive Summary

Echoes Between Notifications is a puzzle game that uses Android's lifecycle events as a core gameplay mechanic. This document explains our technical implementation and compliance with Google Play policies.

---

## Lifecycle Usage Justification

### What We Do

We use `ProcessLifecycleOwner` to detect when the app transitions between foreground and background states. This is the **core gameplay mechanic** - changes to the game world occur only during these transitions.

### Why We Do It

The game's central concept is "what changes when you're not looking?" Players:
1. Observe a room with objects
2. Background the app (switch away, lock phone)
3. Return to find changes
4. Guess what changed

This creates a unique, mindful gaming experience that requires lifecycle awareness.

### Technical Implementation

```kotlin
class GameLifecycleObserver : DefaultLifecycleObserver {
    
    override fun onStart(owner: LifecycleOwner) {
        // App is now in foreground
        // Calculate pause duration and notify ViewModel
    }
    
    override fun onStop(owner: LifecycleOwner) {
        // App is going to background
        // Record timestamp for pause duration calculation
    }
}
```

### Registration

The observer is registered in `EchoesApplication.onCreate()`:

```kotlin
lifecycleObserver = GameLifecycleObserver()
lifecycleObserver.register()  // Uses ProcessLifecycleOwner
```

---

## Background Behavior Disclosure

### What Happens When Backgrounded

When the user backgrounds the app:
1. We record the current timestamp
2. We mark the session as "paused"
3. **No background processing occurs**
4. **No services are started**
5. **No work is scheduled**

When the user returns:
1. We calculate elapsed time
2. We apply deterministic mutations to the game state
3. Game continues normally

### What We DO NOT Do

| Behavior | Status |
|----------|--------|
| Run background services | ❌ NO |
| Schedule WorkManager jobs | ❌ NO |
| Use AlarmManager | ❌ NO |
| Access network in background | ❌ NO |
| Track user location | ❌ NO |
| Access sensors | ❌ NO |
| Play audio in background | ❌ NO |
| Show background notifications | ❌ NO |

### Deterministic Mutations

All game mutations are **deterministic** based on:
- Room seed (generated at level start)
- Level number

This means:
- Same seed + level = same changes every time
- No randomness occurs during background
- No actual computation happens while backgrounded
- Mutations are calculated upon resume, not during background

---

## No Deceptive Background Processing

### Transparency

- Users are explicitly told "Background the app to reveal changes"
- The game mechanic is obvious and intentional
- No hidden or undisclosed background activity

### User Control

Users can:
- Simply not background the app (no changes occur)
- Clear app data to reset all state
- Uninstall at any time

### Battery Impact

Our lifecycle usage has **zero battery impact** because:
- No code runs while backgrounded
- No wake locks
- No scheduled tasks
- No persistent connections

---

## Ad Policy Compliance

### Ad Placement

- Ads are shown **only** on level completion screens
- Ads **never** appear during gameplay
- Ads **never** interrupt lifecycle transitions
- Ads **never** appear unexpectedly

### Ad Integration

```kotlin
// Ads shown only after level completion
is NavigationEvent.ShowLevelComplete -> {
    adManager.showInterstitialAd(activity) {
        navController.navigate("level_complete")
    }
}
```

### Ad Unit IDs

We use Google's official test ad unit IDs:
- Interstitial: `ca-app-pub-3940256099942544/1033173712`

Production IDs will be configured via build configuration for release builds.

---

## Permissions Usage

### Requested Permissions

| Permission | Purpose | Justification |
|------------|---------|---------------|
| `INTERNET` | Load ads | Required for AdMob |
| `ACCESS_NETWORK_STATE` | Check connectivity | AdMob requirement |
| `VIBRATE` | Haptic feedback | Accessibility feature |

### Permissions NOT Requested

- `ACCESS_FINE_LOCATION` / `ACCESS_COARSE_LOCATION`
- `CAMERA` / `RECORD_AUDIO`
- `READ_CONTACTS` / `READ_CALL_LOG`
- `READ_EXTERNAL_STORAGE` / `WRITE_EXTERNAL_STORAGE`
- `FOREGROUND_SERVICE`
- `RECEIVE_BOOT_COMPLETED`
- `WAKE_LOCK`

---

## Data Safety

### Data Collection

| Data Type | Collected | Shared | Purpose |
|-----------|-----------|--------|---------|
| Personal info | No | N/A | - |
| Location | No | N/A | - |
| Photos/Videos | No | N/A | - |
| Audio | No | N/A | - |
| Contacts | No | N/A | - |
| Game progress | Yes (local only) | No | Save/restore game |
| Advertising ID | Yes (by AdMob) | Yes (AdMob) | Personalized ads |

### Data Storage

- All game data stored locally using Room database
- No cloud backup of game data
- No server-side storage

---

## Target Audience

### Age Rating

- Suitable for all ages
- No violent content
- No mature themes
- No user-generated content
- No social features

### COPPA Compliance

- No personal data collection from any users
- No account creation required
- No behavioral tracking
- AdMob configured for general audiences

---

## Technical Specifications

### Manifest Declarations

```xml
<uses-permission android:name="android.permission.INTERNET" />
<uses-permission android:name="android.permission.ACCESS_NETWORK_STATE" />
<uses-permission android:name="android.permission.VIBRATE" />

<application
    android:name=".EchoesApplication"
    ... >
    
    <meta-data
        android:name="com.google.android.gms.ads.APPLICATION_ID"
        android:value="${ADMOB_APP_ID}" />
        
</application>
```

### No Restricted APIs

We do not use:
- Background location
- SMS/Call log access
- All files access
- Accessibility services (beyond standard)
- VPN service
- Device admin

---

## Compliance Checklist

| Requirement | Status |
|-------------|--------|
| Privacy Policy | ✅ Provided |
| Data Safety Form | ✅ Ready to complete |
| No deceptive behavior | ✅ Verified |
| Transparent lifecycle use | ✅ Documented |
| Appropriate ad placement | ✅ Implemented |
| No background services | ✅ Verified |
| Minimal permissions | ✅ Implemented |
| Age-appropriate content | ✅ Verified |

---

## Contact Information

For any questions regarding this compliance document or our app's behavior, please contact us through the Play Store listing or our GitHub repository.

---

*This document is accurate as of December 2024 and applies to version 1.0.0 of Echoes Between Notifications.*
