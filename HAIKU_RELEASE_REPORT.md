# Haiku release report: Wiz Photo Fit 1.4.0 (5). STOPPED before merge

Date: 2026-12-11. Branch `feat/photo-fit-1.4.0` @ e963971 (not merged). Result: **stopped at PRE_PUBLISH_CHECK step 8 (landmark rule). Nothing merged, built for release, uploaded or sent to Play.**

## Stop reason
- `store-assets/PRE_PUBLISH_CHECK.md` step 8, landmark line: shots 1 and 4 use the NASA public-domain portrait (a real, recognisable face). Plan §12.4 and checklist step 8 require "no faces". `store-assets/ASO_NOTES.md` line 76 records the rule as **not met**; the line is marked PARTIAL, which is not an allowed marker.
- Not on Opus's accepted-known-issues list, so it is a stop, not a known issue. Decision needed (owner): replace the portrait input in shots 1 and 4 with a non-face or illustrated input, or a landmark in frame. Then re-shoot, re-mark step 8, and re-run Haiku.
- Other lines not in the PASS / FAIL / NOT DONE / NOT TESTED / N/A set (Opus accepted the known issues, but the markers should be cleaned up): step 4 "PARTIAL" (idle CPU 7 % on emulator, premium bar 8/10); step 5 and step 8 "PARTIAL" lines.

## Version
- applicationId com.wizlabs.photofit, versionCode 5, versionName 1.4.0, minSdk 26, targetSdk 36, compileSdk 36 (not changed by this run).

## Build and tests (re-run this session)
- `gradle --offline :app:testDebugUnitTest` with local Gradle 8.11.1: BUILD SUCCESSFUL. Tests 119 run, 0 failures, 0 errors, 0 skipped (summed from `app/build/test-results/testDebugUnitTest`). Round-2 changes are covered by this run.
- `assembleRelease` not run (stopped before the merge gate). CI AAB not built or signer-checked (no merge).

## Play Console
- Not opened in this run (Claude in Chrome not loaded; stop came before any shipping step).
- 1.3.0 (4): state **not verified this session**. Per `WIZAPPS_PUBLISHED.md`: Production in review since 2026-12-09, Alpha live. Check Publishing overview before any 1.4.0 action.
- 1.4.0 (5): **not uploaded, not sent**. No draft created. No store listing experiment, custom India listing, promo card or Production staging was done (Haiku prompt steps 5 to 8).

## Checklist status
- Steps 0 to 7, 9 to 11: as Sonnet marked them, re-read here. Step 8 blocked (above). The 6-group audit (step 4) and per-screen goal notes (step 5) are NOT DONE per Sonnet.
- Step 2: CI signing NOT TESTED (no merge, no CI AAB).
- Standard debt: unchanged by this run (Sonnet: idle CPU, premium bar, TalkBack, large-screen, keyboard/IME, ar-XB, ru/id shots, Hindi native review, face in shots).

## Next steps
1. Owner decision on the face in shots 1 and 4 (see Stop reason). Sonnet or Opus re-shoots, updates `PRE_PUBLISH_CHECK.md` step 8 and `ASO_NOTES.md`.
2. Re-run Haiku with the §2.4 prompt on `feat/photo-fit-1.4.0` after that fix.
3. Check Play Publishing overview for 1.3.0 (4) first. If still in review, prepare 1.4.0 as a draft only (do not send) unless Play offers to merge into the running review.
