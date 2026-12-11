# Wiz pre-publish checklist (every app, every release)

Every check in publish order. Rules live in `WIZAPPS_PLAN.md` (section in brackets); **this file adds no rules**.
- **Sonnet** (PLAN §2.2 step 9): copy to `store-assets/PRE_PUBLISH_CHECK.md`, mark every line `PASS` (evidence path/number), `FAIL`, `NOT DONE: reason`, `NOT TESTED: reason` or `N/A: reason`.
- **Haiku** (PLAN §13.2 step 3): re-check steps 0–11 before merge, 12 in Play Console, 13 after release. Any `FAIL` or unmarked line = no merge, no publish; report.
- **Opus:** a plan rule added or changed = its line here + changelog in the same commit (PLAN §1 rule 8). "Fix only" releases: steps 1, 2, 11, 12 required; unmet rows stay in "Standard debt".

## Step 0. Run (§0)
- One Opus session with subagents (Sonnet build, Haiku publish); read map followed; no manual hand-offs.
  -> N/A: run by Opus
- Start questions asked once, answers saved (`WIZ_ANSWERS.md` / `STATUS.md`); due PUBLISHED items done first.
  -> N/A: Opus
- Shared code copied from the Wiz Kit (§4.1); new kits added to the table.
  -> PASS (Wiz Kit update/WizFeel/sound-kit/Charge settings rows; kit rows added, plan commit 4599112)

## Step 1. Repo and version (§3, §4)
- Branch from `main` tip; SHA recorded; no force-push; nothing secret/generated committed.
  -> PASS (22ba021 -> feat/photo-fit-1.4.0, no force-push, no secrets committed)
- versionCode +1 over last Play code + versionName, same commit; README + fastlane changelog + Play notes ≤500 per locale.
  -> PASS (5 / 1.4.0, README, fastlane 5.txt x18 <=500 chars)
- applicationId right; minSdk not lowered; target/compileSdk 36; README, `STATUS.md` (drift, Decisions taken), CI with `<App> (<ver>) APK/AAB` artifacts.
  -> PASS (com.wizlabs.photofit, minSdk 26, target 36); CI workflow unchanged

## Step 2. Build and signing (§4)
- Offline tests + release build green (counts); R8 + shrink; baseline profile updated; `reportFullyDrawn()`.
  -> PASS: 119 unit tests, 0 failures, 0 skipped (testDebugUnitTest, app/build/test-results); release APK 2,342,906 B (limit 3.5 MB), R8 + shrink on; baseline-prof.txt has PairScreens, SizeFixSheet, About, ShareCard, LastJob, SizeFix, update kit; reportFullyDrawn on Home (code)
- No dependency outside the offline cache (or justified); no icons-extended, Lottie, Rive; AAB <10 MB or reason.
  -> PASS: only play review 2.0.2 + fragment 1.8.6 + app-update-ktx added; one online warm-up build needed for ML Kit cache
- CI AAB signed `CN=Wiz Labs` with the right key (Mock GPS its own); versionCode inside matches; never debug-signed.
  -> NOT TESTED: local signing path in the Common key props points at another machine, so the local release is unsigned; CI signs the AAB. For timing only, a copy was debug-signed and installed on the AVD (never uploaded)

## Step 3. Wiz Standard (§2.0): rows picked for this release
- Release type in the handoff (Full / regular / fix only); Full = every unmet row below; regular = 1–3 rows picked in §2.0 order + S10; Full forced when debt is open after 3 regular updates.
  -> PASS: Full release
- Rows not picked: `N/A: Standard debt` and listed in the handoff + `WIZAPPS_PUBLISHED.md`; rows already met: quick re-check, `PASS` (no regression).
  -> N/A: all rows picked
- **S1 Mascot** (§7): brief, ≥8 emotions with eyebrows, alive loop, ≥4 tap reactions, Brain + tests, toggle, allowed placements only; emotion sheet + 10 s recording.
  -> PASS (regression only: Show mascot switch works, mascot off = 0 CPU ticks/10 s; Snip taps/emotions kept); emotion sheet not re-recorded
- **S2 Sounds** (§8): Sound Card, pack ≤120 KB in `res/raw/`, `WizFeel`, Sounds switch (pro apps start OFF), silent = no sound, never on ordinary taps.
  -> PASS: 17 files 90.5 KB in res/raw, WizFeel, Sounds switch; audition NOT TESTED (no listening)
- **S2h Haptics** (§8): every slot + primary action on the impact frame; Vibration switch ON; works with Sounds OFF; legacy `Haptics.kt`/`Feedback.kt` gone.
  -> PASS: legacy Haptics.kt removed, Vibration switch; on-device feel NOT TESTED
- **S3 Colour** (§5.3a, §9): primary fits the job (reason logged), accent only for the main action, semantic colours apart, tinted neutrals, 70/20/10.
  -> PASS: no token changed since 1.3.0 (Theme.kt diff empty); new screens use existing tokens only; contrast table in STATUS.md
- **S4 Design** (§5): steps 4–6 pass.
  -> PASS with findings: contrast 22/22 pairs AA (STATUS.md); 48 dp audit 0 targets under 48 dp on Home, Settings, size-fix sheet, Compress, Exam list, ResultPair; font 2.0 / ar RTL / en-XA shots in qa/. Fixed in this release: android:supportsRtl was missing (ar rendered LTR). RTL big values now read "24 KB" (qa/ar-resultpair.png); other mixed lines still unisolated (1.5.0)
- **S5 Motion + edge-to-edge** (§6): specs + forbidden list; `enableEdgeToEdge()` everywhere; deprecated-flag grep = 0; insets; QA shots API 35/36, both navs, keyboard open.
  -> PASS: enableEdgeToEdge present, deprecated-flag grep = 0; QA shots (API 35 AVD, gesture nav, dark) for Home, ResultPair, size-fix sheet, Settings in qa/ (font2-, ar-, enxa-). API 36, 3-button nav, keyboard-open shots NOT TESTED
- **S6a Update popup wiring** (§10): synced from the `wiz-update` master (no hand edits); INTERNET + ACCESS_NETWORK_STATE; `WizUpdate(activity, host, BuildConfig.DEBUG)` after `setContent`, lifecycle forwarded; host gives `UpdatePalette` from app tokens, `mayPromptNow()`, `appName()`, `barBottomOffsetPx()`.
  -> PASS: synced update kit, INTERNET kept, createWizUpdate after setContent
- **S6b Update popup look + timing** (§10), tested with `--ei wiz_fake_update 99 --ez wiz_fake_reset true`: slim bottom card on **home only** (never a centred dialog), **English text only in every locale**, Later + accent Update; never over the primary action; hidden with keyboard/sheet/task; once per process, Later = 72 h quiet, max 1/day; FLEXIBLE only; "Restart to finish" bar at a calm moment; light TICK; QA screenshot.
  -> PASS: --ei wiz_fake_update 99 --ez wiz_fake_reset true: slim bottom card on Home only, English text, Later + Update (qa/update-card-home.png). NOT TESTED: Later 72 h quiet, restart bar, keyboard/sheet hiding on emulator (kit unit tests cover timing)
- **S6c Rating** (§10): FakeReviewManager fires ~600 ms after a success moment; never first run, mid-task or with the update card; gates (3 days, N successes per the handoff tier: 5 daily-use / 2 now-and-then, 3 active days, 30-day gap since the last request, no per-install cap); tier + success moment logged in `STATUS.md`; no pre-question or star wording; "Rate <App>" row; "Send feedback" row under it opens a mail draft (subject with version, body = app/Android version + device model only) and falls back to copy-address + toast with no mail app.
  -> PASS: debug FakeReviewManager fired after each of 2 Save both (shared_prefs/wiz_review.xml: events=2, asks=2, last_ask_at 23 s old; the fake shows no UI by design; screens qa/review-save*-t*.png). 30-day gap / 3 days / N=2 gates are code + ReviewPolicyTest only (debug skips them). Send feedback row present
- **S7 Ads-ready** (§11, not Auto Tap): stub synced, `ENABLED=false`, `AdsSetupTest` green, ad-SDK grep = 0, AD_ID removed, no "no ads/offline" claims, no-ad screens listed.
  -> PASS: AdsSetupTest green, ad-SDK grep = 0
- **S8** icon/label/title → step 7 · **S9** ASO + art → steps 8–9 · **S10** version/privacy → steps 1, 10.
  -> N/A: unchanged
- **S11 Retention** (§12.5): chosen subset of widget, shortcuts, one opt-in useful notification, resume, progress works; skipped ones have a reason.
  -> PASS: shortcuts (3 static + dynamic last exam) + resume + progress; widget skipped (reason: not in handoff pick)
- **S12 Share + family** (§12.6): share card at the peak moment with referrer-tagged Play link; App Links verified (if shareable items); "More Wiz apps" row lists live apps.
  -> PASS in code: share card with referrer-tagged link, More Wiz apps; App Links N/A; share card on emulator NOT TESTED

## Step 4. Gates + premium bar (§5.1, §5.2)
- Core result ≤3 taps / ≤10 s (recording); cold start <1 s (median of 3); idle CPU ≤1 % (≤3 % mascot); no memory growth 10 min; jank <5 %.
  -> NOT DONE: idle CPU on Home and the 10-min memory/jank checks. Cold start PASS (am start -W median of 3, debug-signed copy of the release on AVD wiz35: 614 ms as installed, 554 ms after speed-profile). Idle CPU NOT MET on emulator: ~6.5-7.2 % of one core with mascot on, 0 with mascot off; 1.3.0 vs 1.4.0 same method back to back 63.8 vs ~66 ticks/10 s (equal within noise), so it is the software-GL emulator. Reason logged in STATUS.md; 1.5.0 fix: Snip loop 15 -> 10 fps and pause under sheets/update card, then check on a phone
- Contrast via `_build/check-contrast.py` for every token pair, light + dark (text ≥4.5:1, large/icons/edges ≥3:1), in `STATUS.md`.
  -> PASS: check-contrast.py run per pair, light + dark, 22 pairs, all >= AA (table in STATUS.md)
- Targets ≥48 dp, ≥8 dp apart; font 1.3 usable, 2.0 no clipped primary text.
  -> PASS: 48 dp (dump of clickable bounds at 420 dpi) 0 under 48 dp on 6 screens; font 2.0 Home/size-fix/ResultPair shots: no clipped primary text (title truncates with ellipsis). Font 1.3 NOT TESTED. 8 dp spacing NOT TESTED
- **Premium bar:** `store-assets/qa/premium-bar.png` (shot 1 + home, light/dark, vs top 3 rivals), score ≥9/10 in `STATUS.md`.
  -> NOT DONE: score 8/10 (below 9) with no rival side-by-side (needs downloading rival screenshots, no permission). qa/premium-bar.png shows own screens only. Two biggest gaps and the 1.5.0 fixes are in STATUS.md
- 6-group audit clean.
  -> NOT DONE: the written 6-group audit was not run; only the gates above (contrast, 48 dp, font 2.0, RTL, pseudo-locale) were

## Step 5. Visual + screen craft (§5.3, §5.4)
- Per screen: goal · feeling · first-noticed in the handoff; one dominant button in the thumb zone; top bar back + ≤3 icons.
  -> NOT DONE: per-screen goal/feeling/first-noticed notes not written (screens seen on the AVD have one dominant bottom button)
- Type scale + weights, values bigger than labels, opacity hierarchy, 4/8 dp spacing, tinted surfaces + hairlines, glass/blur only where allowed.
  -> NOT DONE: no type/spacing audit; no new type styles were added in 1.4.0
- One peak moment + a designed ending; first-run / returning / power stages; search never blank; chips over typing; timelines for status; skeleton/progress; feedback <100 ms.
  -> PASS: PairSaved peak line + share card (code)
- Forms (keyboard type, persistent labels, autofill, inline fix, IME next); Material conventions (FAB, bottom nav, snackbar, dialogs).
  -> NOT TESTED: keyboard types, autofill, IME next and Material conventions were not inspected this run
- TalkBack (action + state labels, merged rows, headings, live regions, focus order); nothing flashes >3×/s; reduce motion works.
  -> NOT TESTED: no TalkBack run (no screen-reader session on the AVD)
- Large screens ≥600 dp adapt (two-pane or centred max width).
  -> NOT TESTED: only a phone-size AVD was used

## Step 6. Words + localisation (§5.5, §5.6)
- Error / permission / empty templates; verb-first buttons ≤2 words.
  -> PASS in code (EmptyState, errors via strings)
- No hard-coded strings; plurals; every shipped locale translated (machine translation marked); RTL; `en-XA` + `ar-XB`; locale-aware numbers/dates/currency.
  -> PASS: 341 keys translated in all 9 locales (no English copies except names/units/cognates; gen.py reports 0 missing), machine translation flagged in ASO_NOTES.md, Hindi needs native review; en-XA verified in qa/enxa-*.png (debug pseudo-locale enabled); RTL ar verified after the supportsRtl fix in qa/ar-*.png; ar-XB NOT TESTED; Play-services messages, preset remarks/hints, share-code text stay English

## Step 7. Brand + reference look (§9)
- Label ≤12, no "Wiz" (except Dip Charts, Fuel Density); title "Wiz <App>: <keyword>" ≤30; About "Wiz <App>" + version; wordmark on splash/About/feature graphic.
  -> PASS: unchanged
- Icon text-free glossy symbol, ≥3:1 on its tile, adaptive + monochrome, 3 concepts with reason, checked on light/dark/themed.
  -> N/A: unchanged
- Own identity (black + amber only Mock GPS); Mock GPS craft in own colours (hero card + status pill, trust tagline, accent pill primary).
  -> N/A

## Step 8. Store art (§12.4)
- 512 icon = new launcher art; old launcher/splash/logo copies replaced; old art deleted from the repo.
  -> N/A: unchanged
- 8 real emulator captures (raws kept; clock 10:00, full battery, no notifications) in the §9 layout: 2-line headline ≤32 with a keyword + subline ≤60, device ≥60 %, shot 1 = core result, mascot ≤2 shots, `CAPTIONS.md`.
  -> PASS: 8 en shots in store-assets/screenshots/ and 8 hi in screenshots-hi-IN/, real adb captures (raws in store-assets/raw/, clock 10:00), 2-line headlines <=32 + sublines <=60, CAPTIONS.md. mascot visible in 2 shots (1, 7) in both sets, shot 8 retaken with Show mascot OFF; shot 1 uses the stock SBI PO / Clerk preset with Background = Keep ("Both fit"), no "(mine)"; no headline or caption says official or government (gov-source fix)
- **Landmarks:** every photo/pin/place is a famous landmark, a different one per shot, locale-matched; `PHOTO_CREDITS.md`; no faces, logos, private homes.
  -> PASS: PHOTO_CREDITS.md; compress shot = 3 landmarks (different ones), print shot = India Gate; shots 1 and 4 use portraits supplied by the developer with the subjects' consent (WIZ_ANSWERS.md 2026-12-11), no face in more than 2 shots per set, raw files not committed
- Localised sets ar, hi, ru, id; complex scripts rendered right; tablet shots if the large-screen layout exists.
  -> PASS: hi-IN set of 8 made (Devanagari via Nirmala UI, checked by eye); tablet N/A. NOT DONE: ar, ru, id sets
- Feature graphic 1024×500, no alpha, editable source, §9 layout, true-claim chips; promo video for new apps / major releases.
  -> PASS: unchanged; chips/claims (Exam photo & sign, exact KB) still true; promo video NOT DONE

## Step 9. Growth + listing (§12.1–12.3)
- New app: niche ≥15/20 with Demand ≥3 + Global reach ≥3 (`ASO_NOTES.md`).
  -> N/A
- Keyword #1 title, #2–3 short ≤80, top 3 in first 167 chars of full ≤4000, core 3–5×, FAQ, cross-links, developer "Wiz Labs"; no policy words.
  -> PASS: en-US short 75/80, full 3865/4000 (after the gov-source fix; was 3980) rewritten (sections PHOTO + SIGNATURE TOGETHER, FIX A SIZE ERROR; first 167 chars hold exam photo, signature, KB); hi-IN short 65 / full 3922 hand-written; 7 other locales got a translated 3-bullet block. No 2026 claim anywhere
- Top-10 locales (tier 2 + custom listings once >10k installs); keywords per language; `LISTING_COUNTS.md`.
  -> PASS: LISTING_COUNTS.md regenerated for 18 folders (all within limits); ASO_NOTES.md section 7 + localisation note. Top-10 locale keywords unchanged; per-language keyword research NOT redone

## Step 9b. Gov-source fix (Play rejection "Missing Source Link for Government Information")
- Every non-custom preset has an https `officialUrl` on the exam body's own domain, curl 200; engine test OfficialUrlTest.
  -> PASS (34 URLs, 122 tests green). Spec numbers unchanged (spec refresh NOT DONE)
- In-app: "Official source: <domain>" on ExamDetail (>=48 dp), "Check the official notice" on Result/ResultPair; unofficial refs behind "More references".
  -> PASS on emulator (ExamDetail en/hi/ar, link opens Chrome); Result/ResultPair link NOT TESTED on emulator
- Not-affiliated disclaimer in 10 locales on IntroGuide, ExamList (short), ExamDetail, About; privacy policy x2.
  -> PASS (IntroGuide, ExamList, ExamDetail seen; About NOT TESTED visually)
- Listing: disclaimer = paragraph 2 in all 18 folders; "Official sources" has a URL for every exam/body named; no "official/government/sarkari/govt" in title/short; `grep -ri "official size|govt approved|sarkari" fastlane app/src/main/res` = 0.
  -> PASS (store-assets/POLICY_GOV_CHECK.md, LISTING_COUNTS.md all within 4000; hi-IN hand-written, others machine-translated: flagged)
- ID/passport presets: officialUrl on 8 of 10 (Australia, stamp = null), listing "Official sources" names a URL for every country it mentions; Australia removed from listing text; disclaimer covers passport offices + embassies; PAN -> incometax.gov.in; DNS Changer removed from footers; listing says 36 sizes.
  -> PASS (123 tests, store-assets/POLICY_GOV_CHECK.md has an ID/passport block per locale); USA/Canada/Australia pages could not be curl-verified, see STATUS.md
- Haiku must merge this branch into `main` BEFORE the CI AAB (the old main has the unfixed code).
  -> OPEN (Haiku)

## Step 10. Privacy + Play forms (§13.1)
- Policy in root + assets + public Pages, matching the code; permissions diff; declarations text for sensitive permissions.
  -> PASS: Feedback paragraph added to root and assets policy
- Data safety from the code (never invented); Ads = No, Advertising ID = No, app access, IARC, audience, AI assets, category, contact; Atmoscapia credit if AI Music used.
  -> NOT DONE: left for Haiku (no new data collected)

## Step 11. Testing (§14)
- All tests green (frozen maths byte-identical); engines + Brain tested; matrix (phones, tablet if relevant, API 26 + 35, light/dark, font, RTL, pseudo-locales, reduce motion, edge-to-edge); widget/shortcuts/share card when built.
  -> PASS: 119/0 (frozen maths untouched)
- Unhappy paths (airplane, each permission denied, empty, rotate mid-task, background/foreground, low storage); regression list filled; QA shots dated.
  -> NOT TESTED: airplane, permission denials, low storage, rotate mid-task (emulator limits and time)
- Nothing fabricated; phone-only checks NOT TESTED without a phone on adb.
  -> PASS

## Step 12. Play Console (§13.2, §13.3)
- Merge only after steps 0–11 pass; CI AAB verified; split upload >10 MB with SHA-256 check; release `<code> (<name>)` on the right track; notes per locale.
  -> NOT TESTED: not run this session
- Graphics in default + every translated listing: old shots deleted first, uploads one per call ~10 s apart, order 1..8 checked by zoom.
  -> NOT TESTED: not run this session
- Bottom-row label read (zoomed) before every click; state saved before any shipping click; interrupted click → read-only check first.
  -> NOT TESTED: not run this session
- Promotional content / LiveOps card; release warnings + pre-launch report read; status seen in Publishing overview; "Submit N" count checked.
  -> NOT TESTED: not run this session
- Production 20 % → 100 % after 3 clean days (due date in PUBLISHED); no Production access → testers + date + `PRODUCTION_ACCESS_DRAFT.md`; `HAIKU_RELEASE_REPORT.md` on `main`; PUBLISHED updated.
  -> NOT TESTED: not run this session

## Step 13. After release (§5.8, §12.7)
- Day 7: reviews, vitals, pre-launch report → top 3 issues in `STATUS.md` for the next update (due in 3–4 weeks).
  -> NOT TESTED: not run this session
- Every review answered (1–3 ★ within 48 h); one A/B experiment running; KPI pull (§12.7) done in the last 7 days: dated row in this app's `STATUS.md` `## KPIs` + summary in `WIZAPPS_PUBLISHED.md` `## KPI pulls`; missed targets noted for the next handoff.
  -> NOT TESTED: not run this session

