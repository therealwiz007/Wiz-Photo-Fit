# Haiku release report: Wiz Photo Fit 1.5.0 (7)

Date: 2026-12-22 · Release engineer: Haiku 5.5 · Track: Production · Status: **sent to Google for review (staged 20 %)**

## Build and merge
- Source branch `feat/photo-fit-1.5.0` tip `3f2feef`; merged `--no-ff` into `main` as `35f4dfd` (previous main `759eab7`). Pushed `759eab7..35f4dfd`.
- Local checks on the branch: `gradle --offline --no-daemon :app:testDebugUnitTest :app:assembleRelease` = BUILD SUCCESSFUL. Unit tests 127 run, 0 failures, 0 errors (JUnit XML). Local release APK unsigned 2,346,898 B.
- applicationId `com.wizlabs.photofit`, versionCode 7, versionName 1.5.0, minSdk 26, targetSdk 36, compileSdk 36.
- CI run `51119517234` ("Wiz Photo Fit - Production APK and AAB") on `35f4dfd`: success.
- CI AAB: `D:\Claude Code\Wiz-Photo-Fit\dist\ci\Wiz Photo Fit (1.5.0) AAB\Wiz Photo Fit (1.5.0).aab` (5,044,666 B, under the 10 MB split limit, uploaded whole).
- Signer: `CN=Wiz Labs, OU=Wiz Labs, O=Wiz Labs, L=Ambala, ST=Haryana, C=IN` (jarsigner -certs).
- Play parsed the bundle as **version 7 (1.5.0)**, target SDK 36, API levels 26+, 4 ABIs.
- versionCode 7 read from source (`app/build.gradle.kts`) and the Play upload; aapt2 was not found locally, so the APK badging check was not run.

## Play Console (Production)
- Release name `7 (1.5.0)`. Track Production, app id `4976075306683317179`.
- Release notes (from `changelogs/7.txt`, 3 of 3 languages): en-US and en-IN "Faster results, fixes, support email updated."; hi-IN "तेज़ नतीजे, सुधार, सपोर्ट ईमेल अपडेट।"
- Staged rollout **20 %**, country availability "all targeted countries".
- Release review warnings: 1 warning, "1 message for version code 7": native code, no debug symbols uploaded (recommend symbol file). Not blocking. Action item: upload a native debug symbol file with the next release.
- Edge-to-edge: no edge-to-edge warning was shown for version code 7 at the review step.
- Save, then Publishing overview: "Submit 1 change for review" → "Send changes for review" clicked. Overview now shows **Changes in review: 7 (1.5.0), Start staged rollout at 20 %**. Quick checks were running ("up to 14 minutes remaining") at the time of the report.
- Store settings > Store listing contact details: email changed `blazewizofficial@gmail.com` → `valvetecho77@gmail.com`. Dialog confirmed "Change published" (this publishes immediately, separately from the release).
- Listing text, title, descriptions, screenshots, icon, feature graphic and locales were NOT touched (policy lock).
- Previous release: 6 (1.4.1) Production 100 %, 178 countries, still active.

## Compliance
- Permissions and Data safety: no change in this release (per SONNET_TO_HAIKU.md); not re-declared.
- Privacy policy URL unchanged: https://therealwiz007.github.io/Wiz-Photo-Fit/privacy-policy.html (email updated in the policy files on this branch; Pages serves after the merge).
- Government apps = No (unchanged).

## Pending / next steps
- Google review, usually up to 7 days. Re-check Publishing overview for the approval or rejection.
- **Rollout 100 %**: due 3 days after approval if vitals are clean (no new crash or ANR spike). Write the actual date into `WIZAPPS_PUBLISHED.md` once approved.
- Upload the native debug symbol file (warning above).
- Read the pre-launch report after review.

## Issues and notes
- The Play Console dashboard showed "Wiz DNS: Changes rejected" and "Wiz RingTask: Changes in review". Not part of this release; left alone.
- The Chrome profile was deviceId `0b464a84-c774-41d6-ad53-0b962fb0e7cd` (Play account Aashish Aggarwal / dev account 5669646636695105274), verified in use before each write.
- A first `git push` attempt returned a tool-side error and did not run; a second attempt succeeded and is confirmed by `759eab7..35f4dfd`.

Co-Authored-By: Claude Haiku 5.5 <noreply@anthropic.com>
