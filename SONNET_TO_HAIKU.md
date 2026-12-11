# SONNET_TO_HAIKU - GOV-SOURCE FIX (read this block first; it supersedes the 1.4.0 text below where they differ)

Play rejected 1.4.0 (5) on 2026-12-11: Misleading Claims, "Missing Source Link for Government Information". Fix branch `fix/photo-fit-gov-sources-1.4.0` (pushed; tip = `git rev-parse origin/fix/photo-fit-gov-sources-1.4.0`), still versionCode 5 / 1.4.0 (5, never uploaded). A SECOND rejection is a hard stop (WIZAPPS_PLAN 13.1).
Results: 122 unit tests / 0 failures, release build OK (2,347,830 B unsigned local). Emulator evidence in store-assets/qa/gov-fix/. Per-locale proof for Opus: store-assets/POLICY_GOV_CHECK.md.
Round 2 added ID/passport official sources, PAN -> incometax.gov.in, no DNS Changer in footers, "36" sizes; tests now 123. Use the fastlane text exactly as committed.
Haiku steps (handoff section 5):
1. `main` still holds the unfixed code. MERGE `fix/photo-fit-gov-sources-1.4.0` into `main` with `--no-ff`, push, and only THEN take the CI AAB of that `main` commit (verify signer CN=Wiz Labs, versionCode 5, versionName 1.4.0).
2. In Play: reuse the staged changes but OVERWRITE the default + every translated full description with the fastlane text of this branch (18 locales; full descriptions now contain the disclaimer as paragraph 2 and an "Official sources" section). Also overwrite short descriptions/titles if they differ. Release notes from changelogs/5.txt.
3. Upload the CI AAB as 1.4.0 (5) on Production 20 %.
4. In Policy status, if Play offers a "resolve / I've made changes" button for this issue, use it with: "Added official source links (store listing + in-app on every exam) and a not-affiliated-with-government disclaimer in the listing and app."
5. Send for review once. If Play shows any OTHER policy issue, stop and report (hard stop if it becomes a 2nd rejection).
6. Do not change URLs or wording of the disclaimer. Not verifiable by curl and NOT used: icar.nta.nic.in, aissee.nta.nic.in, bpsc.bih.nic.in, onlineservices.nsdl.com, tin.tin.nsdl.com.
NOT DONE: spec refresh; screenshots not regenerated (no official/government wording in any caption); About + Result link not emulator-tested.

----- previous 1.4.0 (5) handoff below -----

# SONNET_TO_HAIKU - Wiz Photo Fit 1.4.0 (5)

Branch feat/photo-fit-1.4.0 (from main 22ba021). Not merged. Package com.wizlabs.photofit, versionCode 5 / 1.4.0, minSdk 26, target 36.

## Results
- Unit tests 119 / 0 failures (not re-run after round 2: only bidi isolate characters in 2 screens changed; the build is green). Release APK 2,342,906 B (built unsigned locally; CI signs the AAB).
- Emulator QA done on AVD wiz35 (see STATUS.md "Gates" and store-assets/qa/): font 2.0, ar RTL, en-XA, update card, FakeReviewManager, release cold start 614 ms (median of 3), 48 dp audit, contrast 22/22 AA.
- Re-marked store-assets/PRE_PUBLISH_CHECK.md line by line. Remaining NOT DONE / NOT TESTED lines have reasons there.
- Round 2: mascot in 2 of 8 shots; big RTL values read "24 KB"; idle CPU 1.3.0 vs 1.4.0 measured the same way = equal (emulator limit, phone check needed); premium-bar gaps + 1.5.0 fixes in STATUS.md.
- Round 3: shots 1 and 4 (en + hi) re-shot with consented portraits supplied by the developer (WIZ_ANSWERS.md 2026-12-11); shot 1 uses the stock SBI PO / Clerk preset, no "(mine)". Raw portraits are not in the repo. Open: no rival side-by-side for the premium bar (NOT DONE, 1.5.0).

## Store assets (done)
- 8 en shots store-assets/screenshots/1..8.png and 8 hi shots store-assets/screenshots-hi-IN/1..8.png (real adb captures in store-assets/raw/, framed by tools/store-art/make_shots.py). Order = CAPTIONS.md. Screenshot 3 is "36 exams. / Ready to go." (no 2026 claim).
- Listing text: en-US (+ en-IN/GB/AU/CA copies) and hi-IN rewritten; es, pt, id, ar, ru, tr, vi, fr got a translated feature block. LISTING_COUNTS.md all OK. Short descriptions of the 7 non-en/hi locales unchanged.
- PHOTO_CREDITS.md (Wikimedia Commons: Taj Mahal CC BY-SA 4.0, India Gate and Gateway of India Free Art Licence; portraits supplied by the developer with consent).
- Feature graphic unchanged.

## Shared kit changes
- D:\Claude Code\wiz-update: ReviewPolicy.MIN_ASK_GAP_MS = 30 days, MAX_ASKS check removed; ReviewPolicyTest updated (29/30 days, noAskCap). Copied into the repo by hand.
- D:\Claude Code\wiz-labs-handoff main: sound-kit/presets/photofit.json committed as 178e4bb (only that file).
- D:\Claude Code\wiz-labs-handoff\sound-kit\recipes.py: NOT committed (it also holds unrelated uncommitted user edits). Functions Sonnet added at the end of the file, to be committed later by whoever owns the file: s_toggle_on, s_toggle_off, s_pop, s_delete, s_error, s_success, s_fit_snap, s_measure_zip, s_voice, s_happy, s_surprised, s_worried, s_sleepy, s_dizzy, s_signature; helpers _zip, _blip, _snap. photofit.json references these recipes, so do not regenerate the pack until recipes.py is committed.
- WIZAPPS_PLAN.md section 4.1 rows for Share card, More Wiz apps, Shortcuts, Widget (none yet): commit 4599112 on main of wiz-labs-handoff (docs: only).

## Needs a human / Haiku
- Production: staged 20 percent, then 100 percent after 3 clean days (write the due date). Release name `5 (1.4.0)`, notes <=500 chars per locale (fastlane changelogs/5.txt, 18 locales).
- Listing: en-US with screenshots/ 1..8; hi-IN with screenshots-hi-IN/ 1..8 (upload one per call, order checked by zoom). Other locales: reuse the en set or leave as 1.3.0.
- Store-listing experiment: title `Wiz Photo Fit: SSC Photo & Sign` vs current, 50/50.
- Custom store listing for India using hi-IN text and the hi shots.
- Promotional content card: "Exam season: photo + signature in one go" (keep it free of any 2026 refresh claim).
- Read Publishing overview first and confirm whether 1.3.0 (4) Production is live.
- Data safety: no new data collected; Send feedback only opens the user's mail app (policy updated).
- Translations: all keys, machine translated; Hindi needs native review before hi-IN is promoted.
- Do not merge until Opus has seen the open items above.
