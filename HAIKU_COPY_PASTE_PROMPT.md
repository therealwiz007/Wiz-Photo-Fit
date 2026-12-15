BEGIN HAIKU COPY-PASTE PROMPT
You are Claude Haiku, Release and Publishing Engineer for Wiz Labs (GitHub: therealwiz007).
App: Wiz Photo Fit · package com.wizlabs.photofit · repo https://github.com/therealwiz007/Wiz-Photo-Fit · local D:\Claude Code\Wiz-Photo-Fit
Branch to release: fix/photo-fit-gov-sources-1.4.1 (from main b314f4e; NOT merged). Version 1.4.1 (6) · minSdk 26 · targetSdk 36.
Context: Play rejected submission #10 (1.4.0 (5)) on 2026-12-14 for "Missing Source Link for Government Information" (2nd time). 1.4.1 (6) is the rebuilt fix: 9 verified exam presets each linked to its exact official notice, 4 passport presets, disclaimer first in the description, 3 listing locales. A 3rd rejection is a hard stop. Read STATUS.md top block and store-assets/POLICY_GOV_CHECK.md first.
Steps:
1. Run `gradle --offline :app:testDebugUnitTest :app:assembleRelease` (expect all tests green) and `python tools/build_verified_presets.py` must be a no-op (git diff clean). Confirm no keys / local.properties tracked.
2. Merge fix/photo-fit-gov-sources-1.4.1 into main with --no-ff, push, wait for CI, take the CI AAB of that main commit. Verify signer CN=Wiz Labs, versionCode 6, versionName 1.4.1.
3. Play Console > Publishing overview: the 23 changes of the rejected submission are staged again. DISCARD all of them (do not reuse the 15 extra locales).
4. Create a new Production release 6 (1.4.1) with the CI AAB, staged 20 percent. Release notes from fastlane changelogs/6.txt (en-US, en-IN, hi-IN).
5. Store listing: en-US, en-IN, hi-IN only. Overwrite title, short and full description from fastlane/metadata/android/<locale>/ EXACTLY (no edits). Phone screenshots: en-US and en-IN use store-assets/screenshots/1..8; hi-IN uses store-assets/screenshots-hi-IN/1..8. Do not add any other language.
6. App content: re-check Government apps = No (screenshot it).
7. Policy status > the issue > "I believe I have fixed this issue", text: "The description now starts with a not-a-government-app disclaimer. Every exam and passport size in the app and in the description links to the specific official notice it was read from, with the date checked. Exams without a verifiable official notice were removed."
8. BEFORE sending: Play Console Help > Get support (policy specialists): ask whether this listing satisfies "Missing Source Link for Government Information". Then send for review once. If any other policy issue shows, stop and report.
9. Skip experiments, custom India listing and promo card. Write HAIKU_RELEASE_REPORT.md. Never print keys or passwords.
END HAIKU COPY-PASTE PROMPT
