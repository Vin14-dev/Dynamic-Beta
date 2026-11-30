# Contributing to Dynamic Beta

Terima kasih atas ketertarikan Anda untuk berkontribusi pada **Dynamic Beta**!

## Prinsip Kontribusi

- Pastikan seluruh perubahan selaras dengan arsitektur **MVVM + Clean Architecture** pada project (`core/`, `data/`, `domain/`, `features/`, `island/`, `presentation/`, `service/`).
- Pertahankan prinsip **Minimal Permission** — jangan menambahkan izin sensitif seperti `BIND_ACCESSIBILITY_SERVICE`, `BIND_NOTIFICATION_LISTENER_SERVICE`, atau `READ_PHONE_STATE` tanpa diskusi terlebih dahulu melalui Issue.
- Jaga kompatibilitas penuh dari **Android 8.0 (API 26)** hingga **Android 15+ (API 35)**.

## Langkah Berkontribusi

1. **Fork** repository `Vin14-dev/Dynamic-Beta`.
2. Buat branch baru dari `main`:
   ```bash
   git checkout -b feat/nama-fitur
   ```
3. Lakukan perubahan kode sesuai pedoman gaya Kotlin resmi (`kotlin.code.style=official`).
4. Jalankan seluruh unit test dan build debug sebelum membuat Pull Request:
   ```bash
   ./gradlew testDebugUnitTest assembleDebug
   ```
5. Pastikan tidak ada file sensitif (`*.jks`, `*.keystore`, `local.properties`, atau kredensial pribadi) yang ikut ter-commit.
6. Ajukan **Pull Request** dengan deskripsi jelas mengenai perubahan yang dilakukan serta hasil pengujian.

## Pelaporan Bug & Permintaan Fitur

Gunakan template Issue yang telah disediakan di `.github/ISSUE_TEMPLATE/` saat melaporkan bug atau mengusulkan fitur baru agar informasi perangkat, versi Android, dan langkah reproduksi tercatat lengkap.
