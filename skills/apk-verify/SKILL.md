# apk-verify

**Use when:** Memverifikasi hasil build APK - path, ukuran, checksum, checksum SHA256.

**Behavior:** Menggunakan tool `shell` untuk mengecek file APK yang dibuat.

## Langkah-langkah

1. Cek path APK yang dibuat
2. Hitung ukuran file
3. Hitung checksum SHA256
4. Verifikasi file tidak corrupt

## Contoh Penggunaan

```
apk-verify: /shared/out/auralyx/auralyx-app-debug-*.apk
```

## Output

- Path: lokasi file APK
- Size: ukuran file dalam bytes
- SHA256: checksum hash file
- Status: VALID / INVALID

## Referensi

- Build output di `/shared/out/auralyx/`
- Source project di `/shared/ws/apk-dev/auralyx/`