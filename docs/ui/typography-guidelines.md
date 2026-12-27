# Pedoman tipografi Alya

## Typeface utama

Plus Jakarta Sans adalah keluarga huruf standar untuk seluruh antarmuka Alya. Semua peran Material 3—display, headline, title, body, dan label—menggunakan `AlyaFontFamily`.

## Satu sumber kebenaran

- Berkas font berada di `app/src/main/res/font/`; deklarasi keluarga dan bobot berada di `ui/theme/Font.kt`.
- Pemetaan seluruh peran Material 3 berada di `ui/theme/Type.kt` melalui `AppTypography`.
- `ui/theme/Theme.kt` menerapkan `AppTypography` kepada `MaterialTheme`. Jangan membuat sistem font global kedua.

## Aturan mengganti font tampilan

1. Saat mengganti font UI utama, tambahkan berkas font beserta lisensinya, lalu ubah `AlyaFontFamily` di `Font.kt`.
2. Pertahankan pemetaan bobot Normal, Medium, SemiBold, Bold, dan ExtraBold. Jangan memalsukan bobot jika berkas font aslinya tidak tersedia.
3. Komponen baru harus mewarisi `MaterialTheme.typography` melalui peran Material 3. Hindari `FontFamily.Default` atau font sistem yang ditulis langsung pada komponen.
4. Jangan menetapkan `fontFamily` lokal pada setiap `Text`. Pengecualian harus memiliki alasan semantik dan konsisten, misalnya teks kode atau wordmark.
5. `bbhBartle` hanya untuk aksen dekoratif yang memang dirancang memakai karakter tulisan tangan. Jangan gunakan untuk tombol, menu, metadata, navigasi, atau teks isi.
6. Jangan mengubah ukuran, line-height, letter-spacing, dan bobot sekaligus hanya untuk menyesuaikan font baru. Tinjau skala Material 3 secara menyeluruh.
7. Uji Home, Search, Library, Settings, playlist, dialog, mini-player, dan full player. Periksa teks panjang, bahasa dengan diakritik, layar kecil, serta skala teks aksesibilitas.

## Lisensi

Plus Jakarta Sans dirancang oleh Tokotype dan didistribusikan dengan SIL Open Font License 1.1. Salinan lisensi disertakan di `app/src/main/assets/fonts/OFL.txt`.
