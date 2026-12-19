# Noor-ul-Quran (نور القرآن)

An offline-first Android Quran reading app built with **Kotlin** and **Jetpack Compose**, featuring a Classic Islamic Green theme, complete Uthmani Arabic script, colour-coded word-by-word Urdu meanings, two offline Urdu translations, ruled printed Mushaf mode, Ayah-by-Ayah recitation, live Prayer Times, Collections, Notes, Search, Backup/Restore, and one-tap **In-App Updates** via GitHub Releases.

## Features

- **100% Offline Complete Quran:** All 114 Surahs, 30 Parahs, and 6,236 Ayahs bundled locally (`quran_urdu.json` & `quran_wbw_ur.json`).
- **Colour-Coded Word-by-Word Urdu Meanings:** Read each Arabic Ayah followed directly by crimson Arabic + cobalt Urdu word-by-word meanings and full Urdu translation.
- **Two Offline Urdu Translations:** Switch between *Maulana Fateh Muhammad Jalandhri* and *Maulana Abul A'ala Maududi*, or compare both in **Dual Urdu** mode.
- **Printed Mushaf Mode + Auto Scroll:** Continuous Arabic Mushaf layout with horizontal guide lines, `﴿١﴾` markers, and floating Auto Scroll playback.
- **Ayah-by-Ayah Audio & Offline Downloads:** Stream or cache Surahs offline from multiple reciters (*Mishary Rashid Alafasy*, *Abdul Basit*, *Al-Husary*, *Al-Minshawi*) with an optional **"Play Urdu translation after each ayah"** toggle and interactive seek bar.
- **5-Tab Navigation:** `Collections`, `Parah`, `Quran` (with live 5-Salah Prayer Timeline & Hijri date header + floating `Resume` bar), `Mushaf`, and `Bookmarks`.
- **Full-Text Search with Keyword Highlighting:** Search Arabic or Urdu across all 6,236 Ayahs with filter scope and highlighted matched words.
- **6 Reading Themes & Full Bundled Fonts:** Classic Green (default), Blue, Dark (Charcoal & Gold), Dusk (Midnight Blue), Night, and Sepia themes, with complete Arabic (`Scheherazade New`) and Urdu (`Gulzar`, `Noto Nastaliq Urdu`) fonts.
- **In-App Auto-Updates (No Uninstall Needed):** Checks GitHub Releases automatically on startup and via **Settings → Check Update** or **⋮ → Check for Updates**, downloading and installing newer signed releases directly in-place.

## Publishing an In-Place Update

1. Add your single permanent release keystore once in **GitHub Repository Settings → Secrets and variables → Actions**:
   - `KEYSTORE_BASE64`, `STORE_PASSWORD`, `KEY_ALIAS`, `KEY_PASSWORD`
2. Whenever you push changes, tag a new version and push the tag:
   ```bash
   git tag v1.0.1
   git push origin v1.0.1
   ```
3. GitHub Actions (`.github/workflows/release.yml`) automatically builds a signed APK with an incremented `versionCode` and publishes it to GitHub Releases. Existing users immediately see the in-app **Update** prompt and upgrade without uninstalling.

## Building Locally

1. Open the project in **Android Studio**.
2. Run `./gradlew assembleDebug` (or `./gradlew assembleRelease` with your signing keystore).

## License

Licensed under the [MIT License](LICENSE).
