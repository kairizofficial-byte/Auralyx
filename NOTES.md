# Build Issues and Workarounds

## Unresolved API Compatibility Issues

### 1. YouTubeHttpClient.kt (Ktor 2.3.x API Mismatch)
- `connectTimeout()` / `readTimeout()` expect Long but Int is passed
- Ktor request builder APIs (`get`, `post`, `url`, `parameters`, `body`) require proper imports from `io.ktor.client.request.*`

### 2. YouTubeStreamGenerator.kt (Data Layer)
- Uses `getPlayerResponse()` which doesn't exist in YouTubeApiClient interface
- References `StreamUrl` type which is undefined
- Uses `mime`, `type` properties from YouTube API response models

### 3. AuralyxPlayerService.kt (Media3 ExoPlayer)
- Uses `MetadataItem` which is not available in Media3 1.4.1
- `notification` package structure changed in newer Media3 versions
- `ic_play` drawable doesn't exist in resources

### 4. AuralyxApp.kt (Material3 Icons)
- `androidx.compose.material3:material3:1.2.1` requires additional `material3-icons` dependency for `Icons` object
- Alternatively, use Material2 icons or custom drawables

### 5. AuralyxTheme.kt (Material3 Typography)
- `inverseOn` parameter removed from `darkColorScheme()` and `lightColorScheme()` in Material3 1.2+
- `fontFamily` import path changed to `androidx.compose.ui.graphics.font.FontFamily`

## Dependencies to Add

```kotlin
// Material3 Icons
implementation("androidx.compose.material3:material3-icons:1.2.1")
```

## Next Steps

1. Add Material3 icons dependency
2. Fix Ktor client with proper imports and timeout values
3. Update YouTube API client to match expected interface
4. Fix Media3 player service imports
5. Add missing drawable resources or use Material icons