# SONNET_TO_HAIKU - Wiz Photo Fit 1.5.0 (7)

Branch `feat/photo-fit-1.5.0` from main 759eab7 (code commit cecb133; tip = `git rev-parse origin/feat/photo-fit-1.5.0`). NOT merged. Package com.wizlabs.photofit, versionName 1.5.0, versionCode 7 (Play has 6 = 1.4.1 live at 100 %), minSdk 26, target/compile 36. Release type: regular update + picked rows; necessary-only.
POLICY LOCK (Play rejected 1.3.0 and 1.4.0 for Misleading Claims): NOTHING in fastlane title/short/full, store-assets screenshots/icon/feature graphic, `app/src/main/assets/presets.json` (sha256 AC24985F...3750 unchanged) or `fastlane/hold-locales/` changed. Do not edit the listing or graphics in Play. Only changelogs/7.txt were added.

## Changes
1 contact email -> valvetecho77@gmail.com (Feedback.kt, both privacy-policy.html, index.html; grep 0). 2 `enableEdgeToEdge()` removed, `WizEdgeToEdge.kt` used. 3 Recent row of a one-part preset opens the photo picker in 1 tap; last custom size remembered. 4 stale Recents guard + calm "could not save" toast (low storage) + calmer "could not open" copy. 5 Arabic/RTL bidi isolates (`ui/components/Bidi.kt`, applied in S.t and SpecText.phys). 6 wiz-update synced to master 1.3 (update card text now "New fixes and features. Takes a few seconds." from master); rating/feedback/More apps/share card unchanged (already met). 7 Snip idle 10 fps + settles after 20 s. 8 version, README, changelogs/7.txt (en-US, en-IN, hi-IN: "Faster results, fixes, support email updated.").
Diff: `git diff --stat main...feat/photo-fit-1.5.0` = ~45 files (Kotlin edits, strings x10 locales, wiz-update copy, qa shots in store-assets/qa/2026-12-22/, docs).
New assets: store-assets/qa/2026-12-22/*.png (QA only). Replaced/deleted assets: none.

## Build and tests
`gradle --offline --no-daemon :app:testDebugUnitTest :app:assembleDebug :app:assembleRelease` = BUILD SUCCESSFUL. Unit tests 127 / 0 failures (123 + 4 new, Release15Test). Release APK unsigned local 2,346,898 B. Signing: CI secrets KEYSTORE_BASE64/PASSWORD/KEY_ALIAS/KEY_PASSWORD (Common key); local release is unsigned. Haiku: use the CI AAB of merged main, verify signer CN=Wiz Labs, versionCode 7, versionName 1.5.0.
Emulator wiz35 (API 35): dumpsys 1.5.0 / 7 verified after each install. PASS: home with stale recents, 1-tap picker from Recent, dark, ar, fake update card, idle CPU 0.0 % after settle. NOT TESTED: low-storage and picker-denied paths on a device, API 26, tablet, TalkBack, font 2.0, API 36, real phone.
Acceptance (handoff section 2): rows 1-8 done; row 3 taps: Home > picker 1 tap (one-part Recent), 2 taps (two-part Recent, Compress). Row 7 done.
Permissions diff: none. Data collected/shared: unchanged (nothing; offline). Privacy: https://therealwiz007.github.io/Wiz-Photo-Fit/privacy-policy.html; root + assets copies both updated (email only); Pages updates after merge to main.
Listing paths/counts: untouched (see LISTING_COUNTS.md from 1.4.1).
Known issues: ar-XB cannot show the bidi fix (pseudo-locale mirrors characters first); 8 locales of `save_failed` are machine translation; a Haiku KPI block in STATUS.md was uncommitted on main at branch time and is included in the branch.
Release instructions: Production track, release name `7 (1.5.0)`, staged 20 % then 100 % after 3 clean days, notes from fastlane/metadata/android/{en-US,en-IN,hi-IN}/changelogs/7.txt, Government apps = No (unchanged). Store contact email -> valvetecho77@gmail.com. Read the release recommendations after upload and report any edge-to-edge item left.
Decisions: see STATUS.md top block.
