# Changelog

All notable changes to the Auralyx project will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.0.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [4.3.6] - 2024-01-XX

### Changed
- **Rebranding**: Renamed from MetaList to Auralyx
- **Package**: Changed from `com.metrolist` to `com.lumina.auralyx`
- **App Name**: "Auralyx" (YouTube Music Client)

### Architecture
- **Clean Architecture**: Implemented MVVM pattern with Repository
- **Dependency Injection**: Hilt for DI
- **State Management**: StateFlow replacing legacy patterns
- **UI Framework**: Jetpack Compose Material 3

### Dependencies
- Kotlin: 2.0.x
- Ktor Client: 2.3.x
- Room: 2.6.x
- Hilt: 2.49+
- Compose: 1.6.x

### Documentation
- Added ARCHITECTURE_BLUEPRINT.md with full analysis
- Added UPGRADE_PLAN.md with migration roadmap
- Added README.md with project overview

## [4.3.6] - Original Release (MetaList)

### Security Audit
- Analyzed embedded JavaScript solvers (yt.solver.core.min.js)
- Identified native QuickJS library for BotGuard solutions
- Documented security considerations

### Features
- YouTube InnerTube API client
- Music playback and playlists
- Lyrics from 4 providers
- ShazamKit audio recognition
- Last.fm scrobbling

---

## Unreleased

### Planned
- [ ] Migrate to official YouTube API (if available)
- [ ] Implement adaptive icon
- [ ] Add dark theme customization
- [ ] Performance optimizations
- [ ] Accessibility improvements
- [ ] Full test coverage

## Version History

| Version | Date | Notes |
|---------|------|-------|
| 4.3.6 | 2024 | Original MetaList release |
| 2024.1 | - | Auralyx rebranding |