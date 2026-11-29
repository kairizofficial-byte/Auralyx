# Auralyx - YouTube Music Client

**Rebranded from MetaList (com.metrolist → com.lumina.auralyx)**

## Overview
Auralyx is a YouTube music/metadata client that provides:
- Video/music browsing from YouTube
- Account management (sign in with Google)
- Playlists and music library
- Lyrics display from multiple providers
- Audio recognition (ShazamKit)
- Music scrobbling (Last.fm)
- YouTube InnerTube API integration

## Features

### Music Playback
- Stream YouTube videos/music
- Create and manage playlists
- Download for offline playback (premium)

### Lyrics
Integrated lyrics from:
- LRClib
- KuGou
- Last.fm
- ShazamKit recognition

### Account
- Google sign-in
- Subscriptions management
- Watch history sync

### Premium Features
- Offline downloads
- Background playback
- Audio quality selection

## Requirements
- Android 5.0+ (API 21)
- Internet connection
- Google account (optional)

## Building from Source

### Prerequisites
- Android Studio Hedgehog or newer
- JDK 17+
- Android SDK 34

### Clone
```bash
git clone https://github.com/kairizofficial-byte/Auralyx.git
cd Auralyx
```

### Build
Open in Android Studio and build.

## Architecture

See [docs/ARCHITECTURE_BLUEPRINT.md](docs/ARCHITECTURE_BLUEPRINT.md) for detailed architecture.

## Disclaimer
This project is an independent, open-source YouTube client. It is not affiliated with or endorsed by YouTube, Google, or Meta. Use at your own risk and comply with YouTube's Terms of Service.

## License
TODO: Add license

## Contributing
TODO: Add contribution guidelines

## Credits
- Based on MetaList open-source project
- Built with Jetpack Compose, Ktor, Hilt
- YouTube InnerTube API (unofficial)

## Changelog

### 4.3.6 → Auralyx
- Rebranded from MetaList to Auralyx
- Updated to modern Android architecture
- Clean codebase with proper patterns
- Enhanced documentation