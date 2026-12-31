# Wiz Photo Fit

Android app by Wiz Labs: resize exam / government-form photos and signatures to the exact size and KB, make ID / passport photos with a print sheet, and batch-compress images.

- **1 permission (internet, used for Google Play app updates and, in a later version, ads). No third-party ads are shown and the build contains no ad SDK; a card for our own Wiz PDF Master app can appear after saving.** Face and background models are fetched once by Google Play services. Photos come from the system Photo Picker or camera app; everything runs on the phone.
- 9 verified exam presets (NEET UG, JEE Main, CUET UG, UGC NET, GATE 2026, UPSC, SSC CGL, WBJEE, MPSC) plus 5 passport photo sizes; each links to the specific official notice it was read from (checked 2026-12-15, tools/build_verified_presets.py), plus your own custom sizes (px / cm / mm / inch, DPI, KB range) that you can share as a code or QR.
- Kotlin + Jetpack Compose, minSdk 26, targetSdk 36. Package `com.wizlabs.photofit`.

## Build
```
ANDROID_HOME=~/Library/Android/sdk ~/.local/opt/gradle-8.11.1/bin/gradle --no-daemon :app:testDebugUnitTest :app:assembleDebug
```
CI (`.github/workflows/android.yml`) builds the signed release APK and AAB on every push to `main` using the `KEYSTORE_*` secrets, uploaded as "Wiz Photo Fit (version) APK/AAB".

Design: `../WIZ_PHOTO_FIT_SPEC.md`, `../WIZ_PHOTO_FIT_ARCHITECTURE.md`. Presets: `app/src/main/assets/presets.json`.

## Changelog
### 1.5.1 (8) - Wiz PDF Master card after saving

Play Console: declare **Contains ads = Yes** (the card promotes our own app).

### 1.5.0 (7) - Faster results, fixes, support email updated
Recent one-part exams open the photo picker in one tap, last custom size remembered, calm save-failed message, stale Recents guard, Arabic number isolates, WizEdgeToEdge (no enableEdgeToEdge), Snip idle 10 fps + settle, wiz-update 1.3, contact email valvetecho77@gmail.com. No listing/art/preset changes.

### 1.4.0 (5) - Make both, Fix a size error, resume, share card, 10 languages
- Photo and signature in one go; size-error sheet; continue where you left off; More Wiz apps; sound/vibration/mascot switches; 10 UI languages; launcher shortcuts.

### 1.3.0 (4) - Studio Indigo, livelier Snip, ad slots (ads OFF), new icon and store art, edge-to-edge
- New "Studio Indigo" theme (indigo + sky, light and dark). No black/yellow left in the app.
- Snip is always alive on Home (72 dp): blinks, breathes, glances at search, idle beat every 8-15 s; 10 emotions with eyebrows; reacts to search, downloads, checks, saving; four tap reactions with a haptic tick.
- `wiz-ads` 0.3 SDK-free module and `AdsSetup.kt`: slots `result`, `exam_list`, `about`, `result_exit`, `adfree` with `ENABLED=false` (zero height, no ad SDK, no AdMob dependency). Debug guard + `AdsSetupTest`.
- Launcher label "Photo Fit"; "Wiz Photo Fit" stays in About, update prompt and the Play title.
- New text-free launcher icon, splash, feature graphic and 8 screenshots captured from the real app.
- Android 15 edge-to-edge: no deprecated window APIs, cutout-safe in landscape.
- Removed the old offline, permission-count and ad-free wording (INTERNET is declared).

### 1.1.0 (2) - Studio Marigold redesign
- New light-first "Studio Marigold" look (dark theme follows the system), Plus Jakarta Sans + DM Mono, new text-free adaptive + monochrome icon, splash.
- Snip, a code-drawn mascot (first-run intro, empty states, model download/unavailable, result checks). Decorative, still when Battery Saver / reduce-motion is on.
- Search-first Home (ranked search over exams, ID sizes and your own sizes) and a Recent row (last 5, stored on the phone).
- Result screen: compliance check card (dimensions, KB, format, DPI, background colour, face size for ID photos) and a before/after compare slider with Original/Final buttons.
- Launcher label is now "Wiz Photo Fit". Preset values are unchanged (guarded by `PresetCountTest`).
- Tests: search ranking, compliance, Snip brain, recents, preset checksum.

### 1.0.0 (1)
- First release.
