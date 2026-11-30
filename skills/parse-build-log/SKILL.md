# parse-build-log

**Use when:** Menganalisis log build untuk mengidentifikasi akar error dan jumlah error per komponen.

**Behavior:** Membaca last-build.log lalu mengekstrak informasi error dengan pola tertentu.

## Langkah-langkah

1. Baca file `/shared/out/auralyx/last-build.log`
2. Parse baris yang mengandung `e:` (error)
3. Kelompokkan error berdasarkan file sumber
4. Hitung total error

## Output

- Total error count
- Error per file
- Error type summary (Int mismatch, Unresolved reference, dll)
- Rekomendasi perbaikan

## Referensi

- Build log di `/shared/out/auralyx/last-build.log`
- Error pattern: `e: file://...:line:col Unresolved reference|Argument type mismatch|Cannot infer type`