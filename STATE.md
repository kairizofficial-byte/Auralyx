# STATE.md — Auralyx Build Loop

## Status build terakhir (terverifikasi, 2026-11-30)
- APK: `/shared/out/auralyx/auralyx-app-debug-20261130-1128.apk` (`latest.apk`)
- Size: **24,480,212 bytes** (`ls -l`)
- SHA256: `295c61306ede2d520d31395c3df737ed64bd2bad90e50b60d6a99da4cb3d84a0` (`sha256sum`)
- Build log: `/shared/out/auralyx/last-build.log`
- Error count: 0 (build successful)

## Counter
- Build count: **2** (build sukses pertama: 1031; build kedua: 1128)
- "Tanpa kemajuan" counter: 0
- Commit terakhir: `b0caa16` (feat: search InnerTube + playable UI via MediaSessionService)

## Faktual penting
- SHA256 build 1031: `83eefaf5...` — build pertama setelah fix utama.
- SHA256 build 1128: `295c6130...` — build kedua setelah tambahkan search + UI.
- ic_play.xml ADA dan valid — verifier warning false alarm.
- Diff tak-stage di AuralyxPlayerService.kt sudah di-revert.

## Kode baru (APK 1128 memuat)
- `YouTubeHttpClient.searchVideos()` — real InnerTube search (POST /youtubei/v1/search, WEB client)
- `PlaybackController` — MediaController -> MediaSessionService binder
- `PlayerViewModel` — search + resolve stream + playback flow
- `AuralyxApp.kt` — functional PlayerScreen (search box + results list + now playing)

## Fitur masih stub
- `PoTokenGenerator.generatePoToken()` — butuh QuickJS runtime untuk YouTube n-parameter ciphering.
- Beberapa format stream mungkin memerlukan poToken (ciphered URL) — ANDROID client biasanya memberi URL langsung untuk sebagian format.

## Kondisi berhenti
- **(a)** APK baru dapat memutar minimal satu stream — **belum diverifikasi** (tidak ada device/emulator tersedia).
- **(b)** Tidak ada 6 build tanpa kemajuan.
- **(c)** Maks 40 build — belum mencapai.

## Lanjutan
- Build selesai. Tidak ada device untuk verifikasi playback langsung (`adb` tidak tersedia, tidak ada KVM).
- User dapat memberi `lanjut` untuk mencoba build ulang atau membuat skill baru.