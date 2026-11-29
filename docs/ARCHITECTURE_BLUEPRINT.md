# ARCHITECTURE BLUEPRINT - Auralyx (MetaList)

## Overview
**App Name:** Auralyx (MetaList YouTube Music Client)  
**Package:** `com.metrolist` (to be rebranded to `com.lumina.auralyx`)  
**Version:** 4.3.6  
**APK Size:** 44.8 MB  
**Architecture:** Kotlin Multiplatform, Jetpack Compose, MVVM, Clean Architecture

---

## 1. Core Architecture

### Package Structure (`com.metrolist` - source)

```
com.metrolist/
├── music/                    # Main application package
│   ├── App.kt               # Application class with DI setup
│   ├── MainActivity.kt      # Main Activity with Navigation
│   ├── ui/                   # UI Components (Jetpack Compose)
│   │   ├── screens/         # Individual screen composables
│   │   ├── component/       # Reusable UI components
│   │   ├── theme/           # App theming, colors, typography
│   ├── viewmodels/          # ViewModel classes
│   ├── models/              # Data models
│   ├── utils/               # Utility functions
│   ├── db/                  # Room database layer
│   ├── playback/            # Media playback logic
│   ├── sync/                # Sync functionality (LastFM, etc.)
│   └── recognition/           # Audio recognition (ShazamKit)
│
├── innertube/               # YouTube InnerTube API client
│   ├── InnerTube.kt         # Main API client
│   └── models/              # YouTube API response models
│
├── innertubex/              # Extended InnerTube functionality
│   └── YouTubeClient.kt     # YouTube API client configuration
│
├── third-party/             # External integrations
│   ├── lastfm/              # Last.fm scrobbling
│   ├── shazamkit/           # Shazam music recognition
│   ├── kugou/               # KuGou lyrics service
│   ├── lrclib/              # Lyrics service
│   └── paxsenix/            # Lyrics provider
│
└── yt_ejs/                   # YouTube JavaScript solvers
    ├── yt.solver.core.min.js
    └── yt.solver.lib.min.js
```

### Key Dependencies (from APK Analysis)
- **Kotlin:** 2.4.0
- **Jetpack Compose:** Material 3
- **Ktor Client:** HTTP client for YouTube API
- **OkHttp:** Network interceptor
- **Coroutines Flow:** Reactive state management
- **Room:** Local database
- **Coil3:** Image loading
- **Accompanist:** Navigation, permissions
- **Hilt:** Dependency Injection (Dagger)
- **Kotlinx Serialization:** JSON parsing
- **Datastore:** Preferences storage

---

## 2. Feature Map

### Primary Modules
| Module | Purpose | Components |
|--------|---------|------------|
| **Music** | Core YouTube music client | Playlists, Library, Search, Account |
| **Innertube** | YouTube API wrapper | browse, search, playback, account |
| **Playback** | Media player | Audio engine, queue, notifications |
| **Lyrics** | Lyrics fetching | Multiple providers, display |
| **Recognition** | Audio fingerprinting | ShazamKit integration |
| **Sync** | External services | Last.fm scrobbling |

### Navigation Flow
```
MainActivity
├── MainScreen (Jetpack Compose NavHost)
│   ├── HomeScreen (Search + Recommendations)
│   ├── LibraryScreen (Playlists, Uploads, History)
│   ├── ExploreScreen (Browse content)
│   ├── AccountScreen (Settings, Subscriptions)
│   └── PlayerScreen (Full-screen player)
```

---

## 3. Permissions

### Required Permissions
```xml
<uses-permission android:name="android.permission.INTERNET" />
<uses-permission android:name="android.permission.FOREGROUND_SERVICE" />
<uses-permission android:name="android.permission.POST_NOTIFICATIONS" />
<uses-permission android:name="android.permission.WAKE_LOCK" />
```

### Audio Focus (AudioManager)
- Request audio focus before playback
- Handle focus loss/gain events
- Duck volume for other apps

---

## 4. Services & Receivers

### Services (from DEX analysis)
- No explicit foreground services detected in manifest
- Inline playback sessions via Player View
- Coroutine workers for background tasks

### Broadcast Receivers
- NetworkStateReceiver (implicit via ConnectivityManager)
- BatteryReceiver (implicit via PowerManager)
- MediaButtonReceiver (for media controls)

---

## 5. Data Models

### Core Models (from Innertube)
```
Video:
- videoId (String)
- title (String)
- author (String)
- thumbnail (String)
- duration (Long)
- viewCount (String)
- likeCount (Long)

Music Track:
- trackId (String)
- title (String)
- artist (String)
- album (String)
- duration (Long)
- thumbnails (List)
- lyricsAvailable (Boolean)

Playlist:
- playlistId (String)
- title (String)
- author (String)
- videos (List<Video>)

Account:
- name (String)
- email (String)
- subscriptions (List<String>)
```

---

## 6. Native Libraries

| Library | Purpose | Size |
|---------|---------|------|
| `libquickjs.so` | JavaScript execution for BotGuard/poToken | ~2.3 MB |
| `libdatastore_shared_counter.so` | Atomic counters | ~50 KB |
| `libandroidx.graphics.path.so` | Graphics rendering | ~50 KB |

---

## 7. JavaScript Solvers

Located in `assets/yt_ejs/`:
- `yt.solver.core.min.js` - Core solver framework
- `yt.solver.lib.min.js` - YouTube-specific solver functions

Used for:
- Generating poTokens for YouTube
- Solving BotGuard challenges
- Signature derivation for video playback

---

## 8. Database Schema

### Room Entities (from DEX analysis)
- `PlaylistEntity` - Stored playlists
- `VideoEntity` - Downloaded/browsed videos
- `AccountEntity` - Account preferences
- `SettingsEntity` - App preferences

---

## 9. Security Analysis

### Potential Issues Found
1. **Hardcoded Client IDs**: May contain YouTube API keys
2. **JavaScript in Assets**: BotGuard solver embedded
3. **Native Libraries**: Potential attack surface in quickjs
4. **Obfuscated Resources**: Resource IDs are obfuscated (hex names)

### Recommendations
- Audit native library loading
- Review JavaScript solver for malicious code
- Check for telemetry/beacon endpoints

---

## 10. Build Configuration

### Target SDK Info
- Target SDK: Android 14 (API 34 likely)
- Min SDK: API 21+ (JellyBean)
- Compile SDK: 34

### ABI Support
- arm64-v8a
- armeabi-v7a
- x86
- x86_64

---

## 11. Issues & Deprecated APIs

### Known Issues
1. Decompiled code has `UnsupportedOperationException` in several methods
2. Synthetic class names make debugging difficult
3. Inline lambdas produce complex nested classes
4. Ktor coroutines not fully restored

### Deprecated APIs
- Some `HttpUtils` methods
- Legacy `View` imports mixed with Compose

---

## 12. Clean-Room Refactoring Plan

### Phase 1: Project Setup
1. Create new Kotlin project with package `com.lumina.auralyx`
2. Set up Gradle with modern dependencies
3. Configure Jetpack Compose, Hilt, Room, Ktor

### Phase 2: Core Architecture
1. Implement MVVM pattern
2. Create clean data layer
3. Build Compose-based UI

### Phase 3: Feature Implementation
1. YouTube InnerTube client rewrite
2. Media playback engine
3. Lyrics integration
4. Account management

### Phase 4: Rebranding
1. Change package to `com.lumina.auralyx`
2. Update app name to "Auralyx"
3. New icon and theming
4. Privacy policy update

---

## 13. File Checksums

### APK Metadata
- **SHA256:** (to be calculated)
- **MD5:** (to be calculated)
- **SHA1:** (to be calculated)

### Key Files
- `classes.dex`: Main application code
- `classes2.dex`: ViewModels, UI
- `classes3.dex`: Native hooks
- `AndroidManifest.xml`: App configuration
- `resources.arsc`: Compiled resources

---

## 14. YouTube JavaScript Solver Analysis

### yt.solver.lib.min.js (151,562 bytes)

**Bundled Dependencies:**
- **meriyah v6.1.4** - JavaScript parser (ISC license)
- **astring v1.9.0** - AST generator (MIT license)

**Purpose:**
- Parse and execute YouTube cipher/JavaScript solvers
- Generate `n` parameter solutions for video URLs
- Derive signature functions for video playback

### yt.solver.core.min.js (7,605 bytes)

**Purpose:**
- Core solver framework
- Generate JavaScript code at runtime
- Handle `sig` and `n` parameter challenges

### Technical Details

The solvers work by:
1. Extracting JavaScript from YouTube's player
2. Identifying `signature` and `n-parameter` functions
3. Generating executable code via QuickJS
4. Caching decoded tokens for playback URLs

**Dependencies:**
```javascript
// meriyah - AST parsing
// astring - Code generation
// QuickJS - Runtime execution
```

### Security Implications
- Embedded JS engine (QuickJS) runs in native library
- Potential vector for code injection via malicious player JS
- BotGuard bypass mechanism

---

## 15. Source File Inventory

### Java Source Files (jadx decompiled)
- **Total .java files:** ~400+
- **Packages:** com.metrolist.*
- **Main package structure:**
  - `music/` - UI and app logic
  - `innertube/` - YouTube API client
  - `innertubex/` - Extended YouTube client
  - `third-party/lastfm/` - Scrobbling
  - `third-party/shazamkit/` - Recognition
  - `third-party/kugou/` - Lyrics
  - `third-party/lrclib/` - Lyrics API

---

## 16. Git History

Initial commit prepared. Ready to push when GitHub PAT is provided.

### Files Ready for Repository:
- `docs/ARCHITECTURE_BLUEPRINT.md`
- `docs/UPGRADE_PLAN.md`
- `README.md`
- `CHANGELOG.md`