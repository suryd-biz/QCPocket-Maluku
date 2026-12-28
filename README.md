# QC Pocket Maluku (`com.syd.qcpocket.maluku`)

Aplikasi Android *offline-first* (Kotlin + Jetpack Compose + Material 3) khusus untuk pengawasan Quality Control proyek **Pembangunan Sekolah Rakyat Tahap IIIb Provinsi Maluku-1** (TA 2026–2027, lokasi Kab. Kepulauan Aru & Kab. Maluku Tenggara).

Aplikasi ini menggunakan *applicationId* terpisah sehingga dapat dipasang berdampingan dengan versi proyek NTT di perangkat yang sama.

## Isi Database (`app/src/main/assets/rks_sr_maluku_master_db.json`)
- **41 modul QC**: Umum & Persiapan (A, B), Arsitektur (D.1–D.32 lengkap), Struktur Buku C (7 bab), Struktur & Fondasi Buku 2 (Pasal 1–12), MEP (Bab 1–12).
- **12 tabel teknis**: Kelas Paparan SNI 2847:2019, Pembongkaran Bekisting, Camber, Perkerasan Paving, Perbandingan Proctor, Baku Mutu Air Permenkes 2/2023, Support Pipa, Detektor FA, BJLS Ducting, Baja Tulangan SNI 2052:2024, Garansi, dan Interval Pengujian.
- **48 konflik dokumen & potensi RFI** (`RFI-MLK-01` s.d. `RFI-MLK-48`) lengkap dengan tingkat prioritas, rekomendasi QC, dan PIC.
- **22 istilah teknis** (kamus lapangan).
- **5 kalkulator QC offline**: K ↔ f'c beton (+ cek paparan laut Maluku), Berat & Toleransi Baja SNI 2052:2024, Volume Beton & Mortar AAC/Plesteran, Paving Block/Floor Hardener/Epoxy, serta Sampling Silinder & Loading Test SNI 8460-2017.

## Catatan Keterbacaan Dokumen Sumber
Dari 497 halaman PDF sumber, terdapat dua potongan kecil yang belum terbaca utuh:
1. MEP Bab 1 hal. 2–8 (antara item 1.2.1 poin 12 dan pasal 1.4).
2. MEP Bab 12 setelah pasal 16.9.4 poin 2 `AXIAL FAN` (hal. 155+, termasuk sub-bab Referensi Produk 12.11).

## Cara Build APK di GitHub Actions (Tanpa Android Studio Lokal)
1. Buat repository baru di GitHub (misalnya `QCPocket-Maluku`).
2. Ekstrak seluruh isi ZIP ini dan *push* ke branch `main`.
3. Buat keystore terpisah di komputer lokal (jangan pernah di-commit ke repo):
   ```bash
   keytool -genkey -v -keystore release-maluku.jks -keyalg RSA -keysize 2048 -validity 10000 -alias qcmaluku
   ```
4. Encode file `.jks` menjadi Base64 (PowerShell Windows):
   ```powershell
   [Convert]::ToBase64String([IO.File]::ReadAllBytes("release-maluku.jks")) | Set-Clipboard
   ```
5. Tambahkan 4 *Repository Secrets* di **Settings → Secrets and variables → Actions**:
   - `KEYSTORE_BASE64`
   - `KEYSTORE_PASSWORD`
   - `KEY_ALIAS` (mis. `qcmaluku`)
   - `KEY_PASSWORD`
6. Buka tab **Actions → Build Signed Release APK (Maluku) → Run workflow**.
7. Unduh file `QC-Pocket-Maluku-v1.0.x.apk` dari tab **Releases**.

Workflow sudah menggunakan action modern berbasis Node.js 24 (`actions/checkout@v6`, `actions/setup-java@v5`, `gradle/actions/setup-gradle@v6`, dan `softprops/action-gh-release@v3`).
