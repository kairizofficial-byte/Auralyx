# STATE.md — Auralyx Build Loop

## Status build terakhir (terverifikasi, 2026-11-30)
- APK: `/shared/out/auralyx/auralyx-app-debug-20261130-1128.apk` (`latest.apk`)
- Size: **24,480,212 bytes** (`ls -l`)
- SHA256: `83eefaf57d473fe9b3c8526ad62a6ff784f93b734a0c2607d22af4e5c1ddcd92` (`sha256sum`)
- Build log: `/shared/out/auralyx/last-build.log`
- Error count: 0 (build successful)

## Counter
- Build count: **2** (build sukses pertama: 1031; build kedua: 1128)
- "Tanpa kemajuan" counter: 0
- Commit terakhir: `8a2c9f1` (feat: real search InnerTube endpoint + playable UI)

## Faktual penting
- SHA256 laporan lama (`afa1e143...`) FABIKASI — angka benar di atas.
- ic_play.xml ADA dan valid — verifier warning false alarm.
- Diff tak-stage di AuralyxPlayerService.kt sudah di-revert.

## Kode baru (APK 1128 memuat)
- `YouTubeHttpClient.searchVideos()` — real InnerTube search (POST /youtubei/v1/search, WEB client)
- `PlaybackController` — MediaController -> MediaSessionService binder
- `PlayerViewModel` — search + play flow
- `AuralyxApp.kt` — functional PlayerScreen (search box + results list + now playing)

## Fitur masih stub (bisa dihentikan jika playback tidak dapat diverifikasi)
- `PoTokenGenerator.generatePoToken()` — butuh QuickJS runtime untuk YouTube n-parameter ciphering.
- Beberapa format stream mungkin memerlukan poToken (ciphered URL) — ANDROID client biasanya memberi URL langsung untuk sebagian format.

## Kondisi berhenti
- **(a)** APK baru dapat memutar minimal satu stream — **belum diverifikasi** (perlu emulator/device).
- Loop lanjut: buat skill `parse-build-log`, `apk-verify` (sudah ada), lalu coba build + deploy ke emulator bila tersedia.