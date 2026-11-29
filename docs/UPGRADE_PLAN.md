# Upgrade Plan - Auralyx (MetaList to com.lumina.auralyx)

## Overview
This document outlines the technical upgrade plan for migrating MetaList (com.metrolist) to Auralyx (com.lumina.auralyx) with modern Android architecture.

---

## Phase 1: Environment Setup

### Current Analysis
- **Source Files:** Kotlin compiled to DEX, decompiled to Java via jadx
- **Build System:** Gradle (APK contains build metadata)
- **Target SDK:** API 34 (Android 14)
- **Min SDK:** API 21+

### Modernization Goals
1. Migrate from Java synthetic decompiled code to clean Kotlin source
2. Update dependencies to latest stable versions
3. Implement proper architecture patterns
4. Rebrand from MetaList to Auralyx

---

## Phase 2: Dependency Upgrades

### Current → Target

#### Network Layer
| Library | Current | Target | Notes |
|---------|---------|--------|-------|
| Ktor Client | API present | 2.3.x | Update to latest |
| OkHttp | v4.x | v5.x | New version available |
| Retrofit | Not detected | Optional | For REST APIs |

#### UI Frameworks
| Library | Current | Target | Notes |
|---------|---------|--------|-------|
| Jetpack Compose | Material 3 | Material 3 | Update to 1.6.x |
| Accompanist | v0.3x | Replace w/ official | Permissions, pager |
| Accompanist Pager | Legacy | Material3 TabRow | Built-in now |
| Coil | v2.x | v2.6.x | Latest stable |

#### Architecture
| Library | Current | Target | Notes |
|---------|---------|--------|-------|
| Hilt | Dagger Hilt | 2.49+ | Latest version |
| Room | v2.5x | v2.6.x | New APIs |
| DataStore | Present | 1.1.x | Latest stable |

#### Kotlin
| Library | Current | Target | Notes |
|---------|---------|--------|-------|
| Kotlin | 2.4.0 | 2.0.x | Update to stable |
| Coroutines | kotlinx-coroutines | 1.8.x | Latest stable |
| Serialization | kotlinx-serialization | 1.6.x | Latest stable |

#### Multimedia
| Library | Current | Target | Notes |
|---------|---------|--------|-------|
| ExoPlayer | Likely via Player lib | 2.19.x | Latest stable |
| Media3 | Possible | 1.3.x | New replacement |

---

## Phase 3: Architecture Redesign

### Clean Architecture Layers

```
presentation/
├── ui/
│   ├── screens/           # Compose screens
│   │   ├── home/
│   │   ├── library/
│   │   ├── search/
│   │   ├── player/
│   │   └── settings/
│   ├── components/        # Reusable composables
│   └── theme/             # Material3 theme
│
├── viewmodel/
│   ├── home/
│   ├── library/
│   ├── player/
│   └── settings/
│
├── di/                   # Hilt modules
│
domain/
├── model/                # Data classes
├── repository/           # Abstract repositories
├── usecase/              # Business logic
│
data/
├── remote/               # YouTube API client
│   ├── innertube/
│   └── dto/
├── local/                # Room database
│   ├── dao/
│   ├── entity/
│   └── converter/
└── mapper/               # Data transformation
```

### Key Design Decisions

1. **MVVM + Clean Architecture**
   - Repository pattern for data sources
   - UseCase/interactor for business logic
   - ViewModel for UI state

2. **Jetpack Compose Navigation 2**
   - Replace legacy navigation
   - Deep link support
   - Animated transitions

3. **Hilt Dependency Injection**
   - Single source of truth for DI
   - @Singleton, @ViewModelInject, @Inject
   - Modular components

4. **StateFlow over LiveData**
   - Kotlin Coroutines native
   - More efficient for Compose

---

## Phase 4: Code Migration Path

### Step 1: Analyze Decompiled Code
- Map `App$Companion$forgetAccount$2.java` to actual ForgetAccountUseCase
- Translate synthetic classes to proper Kotlin code
- Extract YouTube InnerTube API patterns

### Step 2: Create New Project Structure
```kotlin
// New package structure
com.lumina.auralyx
├── AuralyxApplication.kt
├── ui/
│   ├── navigation/
│   │   └── AppNavHost.kt
│   ├── screen/
│   │   ├── HomeScreen.kt
│   │   ├── LibraryScreen.kt
│   │   └── PlayerScreen.kt
│   └── component/
│
├── di/
│   ├── AppModule.kt
│   └── ViewModelFactory.kt
│
├── domain/
│   ├── model/
│   ├── repository/
│   └── usecase/
│
└── data/
    ├── remote/
    │   ├── YouTubeApiService.kt
    │   └── YouTubeApiRepository.kt
    ├── local/
    └── mapper/
```

### Step 3: Rebranding
- Change package from `com.metrolist` to `com.lumina.auralyx`
- Update app name in strings.xml
- Create new adaptive icon (Android 17+)
- Update branding assets

### Step 4: Feature Parity
Ensure all original features work:
- ✅ YouTube video/music browse
- ✅ Search
- ✅ Playlists
- ✅ Account management
- ✅ Lyrics display
- ✅ Audio recognition
- ✅ Last.fm scrobbling

---

## Phase 5: Testing & Validation

### Test Coverage Goals
1. **Unit Tests:** 80%+ on domain layer
2. **UI Tests:** Core navigation flows
3. **Integration Tests:** YouTube API interactions
4. **Performance:** Media playback, memory usage

### Testing Tools
- JUnit5 + Mockito for unit tests
- AndroidX Test for instrumentation
- Compose Testing for UI
- Bloks for screenshot testing

---

## Phase 6: Build & Deployment

### Gradle Configuration (KTS)
```kotlin
// build.gradle.kts
android {
    compileSdk = 34
    
    defaultConfig {
        minSdk = 24
        targetSdk = 34
        
        vectorDrawables.useSupportLibrary = true
    }
    
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    
    kotlinOptions {
        jvmTarget = "17"
    }
    
    buildFeatures {
        compose = true
    }
    
    composeOptions {
        kotlinCompilerExtensionVersion = "1.6.0"
    }
}
```

### Release Configuration
- Signing config with keystore
- ProGuard/R8 rules
- App Bundle (AAB) generation
- Beta testing on Play Console

---

## Known Issues from Decompilation

### 1. Code Obfuscation
- Package `com.metrolist` uses obfuscated sub-packages
- Resource IDs are numeric strings (e.g., `-6.xml`, `2T.xml`)
- Classes have synthetic names from Kotlin compiler

### 2. Decompilation Artifacts
- Methods throw `UnsupportedOperationException`
- Synthetic lambdas create complex nested classes
- Debug information stripped

### 3. JavaScript Solvers
- Embedded in `assets/yt_ejs/`
- Purpose: YouTube BotGuard solution
- Need analysis for integration approach

---

## Dependencies to Audit

### Critical for Modernization:
1. **YouTube API Key Management**
   - How client IDs are stored
   - Need for official YouTube API

2. **ShazamKit Integration**
   - Native library loading
   - API key requirements

3. **Lyrics Providers**
   - last.fm API key
   - KuGou service
   - LRClib service

4. **Google Play Services**
   - Music playback capabilities
   - Account integration

---

## Next Steps

1. [ ] Read complete jadx output for all Kotlin source files
2. [ ] Map InnerTube API methods to clean interfaces
3. [ ] Audit JavaScript solvers for YouTube playback
4. [ ] Create clean-room Kotlin implementation
5. [ ] Implement new branding
6. [ ] Build and test