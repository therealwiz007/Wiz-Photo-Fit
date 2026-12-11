# SONNET_TO_HAIKU - Wiz Photo Fit 1.4.0 (5)

Branch feat/photo-fit-1.4.0 (from main 22ba021). Not merged. Package com.wizlabs.photofit, versionCode 5 / 1.4.0, minSdk 26, target 36.

## Results
- Unit tests 107 / 0 failures. Release APK 2,261,430 B (built unsigned locally; CI signs the AAB).
- Emulator smoke only. Full QA, store art, and listing rewrite are NOT DONE (see STATUS.md and store-assets/PRE_PUBLISH_CHECK.md).

## Shared kit changes
- D:\Claude Code\wiz-update: ReviewPolicy.MIN_ASK_GAP_MS = 30 days, MAX_ASKS check removed; ReviewPolicyTest updated (29/30 days, noAskCap). Copied into the repo by hand.
- D:\Claude Code\wiz-labs-handoff\sound-kit: recipes.py (Snip recipes s_*), presets/photofit.json. UNCOMMITTED there (other unrelated uncommitted files exist; not touched).
- WIZAPPS_PLAN.md section 4.1 rows for Share card, More Wiz apps, Shortcuts: commit 4599112 on main of wiz-labs-handoff (docs: only).
- Note: handoff said 1.3.0 (4) status; confirm in Publishing overview whether 1.3.0 (4) Production is live.

## Needs a human / Haiku
- Production: staged 20 percent, then 100 percent after 3 clean days (write the due date). Release name `5 (1.4.0)`, notes <=500 chars per locale (fastlane changelogs/5.txt, 18 locales).
- Listing: en-US + hi-IN with 8 shots (NEW shots not made; reuse 1.3.0 set until Opus/Sonnet adds them).
- Store-listing experiment: title `Wiz Photo Fit: SSC Photo & Sign` vs current, 50/50.
- Custom store listing for India using hi-IN text and hi shots.
- Promotional content card: "Exam season: photo + signature in one go".
- Read Publishing overview first and confirm whether 1.3.0 (4) Production is live.
- Data safety: no new data collected; Send feedback only opens the user's mail app (policy updated).
- Translations: ~85 core keys per locale; machine translated, Hindi needs native review.
