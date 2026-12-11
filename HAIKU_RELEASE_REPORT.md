# Wiz Photo Fit 1.4.0 (5) - Play resubmission (2026-12-11)

## Result
- Sent to Google Play review once, 2026-12-11, via Publishing overview "Send 23 changes for review" (dialog count 23 confirmed).
- Right after sending, Publishing overview showed "Changes in review" with "Running quick checks for commonly found issues" (up to 14 minutes remaining). No review verdict yet.
- No resolve/appeal box was offered; the prepared sentence was not used.

## What was sent
- Production: 5 (1.4.0), versionCode 5, CI AAB from merge b314f4e, signer CN=Wiz Labs. "Start full rollout" (decision recorded by Opus; basis: WIZAPPS_PUBLISHED.md commit cf215f1).
- 4 (1.3.0) rejected release discarded before this submission.
- Countries/regions: 177 countries plus rest of world.
- Store listings: 16 languages added (en-AU, en-CA, en-GB, en-IN, es-419, es-ES, es-US, pt-BR, pt-PT, id, ar, ru-RU, tr-TR, vi, fr-CA, fr-FR); en-US and hi-IN short and full descriptions changed.
- en-US phone screenshots replaced (store-assets/screenshots/1..8.png). hi-IN uses the inherited en-US set (no own set yet).
- Government apps declaration: "No" (already saved).

## Policy issue answered
- Rejection of 4 (1.3.0), 2026-12-11: "Misleading Claims: Missing Source Link for Government Information".
- Fix: official source links in the store listing (OFFICIAL WEBSITES block) and in-app; "Not affiliated with any government..." disclaimer in every listing.

## Open items
- Check review result about 2026-12-18.
- After approval: hi-IN screenshots, title experiment, India custom listing, promo card, spec refresh with official sources.
- PRE_PUBLISH_CHECK items still open: premium bar 8/10, idle CPU, Play steps 12 not run.
- Debug-symbols warning ignored (non-blocking).

---

# Earlier report (2026-12-11, before resubmission)

# Haiku release report: Wiz Photo Fit 1.4.0 (5). Merged and CI-built; NOT sent to Play (policy rejection)

Date: 2026-12-11. Branch `feat/photo-fit-1.4.0` @ 29e7fe6, merged `--no-ff` into `main` as `4c336ee`. Signing fix on `main` as `cbcd4dd` (CI green on this SHA).

## Result
- Merged and built. CI AAB and APK built and signed from `cbcd4dd`.
- **Not submitted to Play.** Play Console shows **Update rejected** (Dec 11, 2026): "Misleading Claims policy: Missing Source Link for Government Information". The app lists government exam sizes and rules in its store text without a clear official (.gov) source link. The 1.4.0 listing carries the same claims, so sending it now would likely be a second rejection in a row (PLAN §13.1 hard stop). Nothing was sent, promoted, or staged by this run.
- Production 20 % / 100 % not done. Hindi and other listing experiments not done.

## Pre-publish check (PRE_PUBLISH_CHECK steps 0-11, re-read)
- No FAIL and no unmarked lines. Accepted known issues (NOT DONE / NOT TESTED) left as marked: spec refresh, idle CPU (phone check), premium bar 8/10, ar/ru/id shot sets, hi-IN shot 4 name field, Arabic number order, TalkBack, tablet, keyboard/IME, airplane/low-storage paths.
- Step 8 (portraits): consent logged in `wiz-labs-handoff/WIZ_ANSWERS.md` (2026-12-11, exception to §12.4 for the 4 supplied portraits). Raw portraits are not in the repo.
- Discrepancy to fix: step 8 text still says shot 1 shows the "(mine)" preset copy. STATUS.md round 3 says "(mine)" is gone. Confirm from `store-assets/screenshots/1.png` before the next listing upload.

## Build and tests (this session)
- `gradle --offline :app:testDebugUnitTest :app:assembleRelease` with local Gradle 8.11.1: BUILD SUCCESSFUL. Tests 119 run, 0 failures, 0 errors, 0 skipped. Local release APK unsigned, 2,342,906 B.
- Version: applicationId `com.wizlabs.photofit`, versionCode 5, versionName 1.4.0, minSdk 26, targetSdk 36, compileSdk 36.

## CI and signing
- First CI run on the merge (`4c336ee`, run 48718611296) **failed**: `app/build.gradle.kts` evaluated `file("D:/Claude Code/Key/keystore.properties")` on every build; the Linux runner parsed `D:` as a URI and failed (`URISyntaxException`). Trivial break, fixed by reading the common-key file only in the non-CI branch (logic unchanged). Commit `cbcd4dd` (`fix(build): read common signing props only when KEYSTORE_FILE is unset`), pushed to `main`.
- Local `assembleRelease` after the fix: BUILD SUCCESSFUL.
- CI run 48718864300 on `cbcd4dd`: **success**. Artifacts (local, git-ignored): `dist/ci/Wiz Photo Fit (1.4.0) AAB/Wiz Photo Fit (1.4.0).aab` (5,037,940 B, under 10 MB, no split needed) and `dist/ci/Wiz Photo Fit (1.4.0) APK/Wiz Photo Fit (1.4.0).apk` (2,351,098 B).
- AAB signer `CN=Wiz Labs` (Common key). APK verified with apksigner: signer `CN=Wiz Labs`. aapt2: package `com.wizlabs.photofit`, versionCode 5, versionName 1.4.0, targetSdk 36, label "Photo Fit".
- No keys, local.properties or APK/AAB tracked in git (checked with `git ls-files`).

## Play Console (Claude in Chrome)
- Publishing overview read: "Some recent changes were rejected"; **"Submit 23 changes for review"** is pending, not clicked. The 23 changes include the 1.3.0 (4) "Start full rollout" and the 177-country change from the earlier submission, plus the 18-locale listing text.
- Dashboard: Production shows "Active · 7 active devices · 177 countries". Which version is served was not verified in this run.
- Policy status: "Update rejected", Misleading Claims, Missing Source Link for Government Information, enforced Dec 11. Previous version still listed on Google Play.
- Not done: the 1.4.0 draft release, the AAB upload, the store listing experiment, the India custom listing, the promo card, Production staging.
- Notice: the 23 unsubmitted changes are still staged in Play. Discard or edit them before any new submission. Haiku did not discard them.

## Next steps (owner / Opus decision)
1. Fix the government-info source issue: add official .gov source links (or remove the government-job claims) in the en-US and hi-IN full descriptions, and any translated listing with the same claims. `presets.json` already has per-preset sources to draw on.
2. Decide whether the 23 staged changes are re-used or discarded.
3. Re-run Haiku for Play upload only after the listing text is fixed. Then 1.4.0 (5) as a draft; send only if the rejection is cleared.
4. Confirm the step 8 "(mine)" wording against the shot.
