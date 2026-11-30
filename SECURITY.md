# Security Policy

## Supported Versions

| Version | Supported |
|---|---|
| `1.2.x` | Yes |
| `< 1.2.0` | No |

## Security & Privacy Architecture

- **Minimal Permission Model**: Dynamic Beta v1.2.1 beroperasi tanpa `NotificationListenerService`, tanpa `READ_PHONE_STATE`, tanpa `POST_NOTIFICATIONS`, dan tanpa `AccessibilityService`.
- **Verified In-App Updater**: Pemeriksaan pembaruan hanya mengakses API rilis resmi `https://api.github.com/repos/Vin14-dev/Dynamic-Beta/releases/latest`. File APK yang diunduh divalidasi oleh `ApkVerifier` terhadap package name `com.dynamicbeta.app` dan kesesuaian digest sertifikat penandatanganan sebelum instalasi.
- **No Hardcoded Secrets**: Keystore signing, password, dan kredensial rilis tidak pernah disimpan di dalam source code maupun repository.

## Reporting a Vulnerability

Jika Anda menemukan celah keamanan pada kode sumber, mekanisme overlay, atau sistem pembaruan APK:

1. **Jangan** mempublikasikan detail eksploitasi secara terbuka di GitHub Issues.
2. Laporkan secara privat melalui **GitHub Security Advisories** pada tab **Security > Advisories > Report a vulnerability** di repository `Vin14-dev/Dynamic-Beta`.
3. Sertakan informasi berikut:
   - Versi aplikasi dan Android OS yang terdampak.
   - Deskripsi kerentanan dan dampak potensial.
   - Langkah reproduksi yang jelas.

Laporan akan ditinjau secepat mungkin dan perbaikan akan dipublikasikan melalui rilis patch beserta dokumentasi pada `CHANGELOG.md`.
