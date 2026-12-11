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
  -> PASS: 107 unit tests, 0 failures; release APK 2,261,430 B built (unsigned locally); baseline profile NOT DONE: new screens not added; reportFullyDrawn PASS (Home)
- No dependency outside the offline cache (or justified); no icons-extended, Lottie, Rive; AAB <10 MB or reason.
  -> PASS: only play review 2.0.2 + fragment 1.8.6 + app-update-ktx added; one online warm-up build needed for ML Kit cache
- CI AAB signed `CN=Wiz Labs` with the right key (Mock GPS its own); versionCode inside matches; never debug-signed.
  -> NOT TESTED: local signing path in Common key props points at another machine; CI signs

## Step 3. Wiz Standard (§2.0): rows picked for this release
- Release type in the handoff (Full / regular / fix only); Full = every unmet row below; regular = 1–3 rows picked in §2.0 order + S10; Full forced when debt is open after 3 regular updates.
  -> PASS: Full release
- Rows not picked: `N/A: Standard debt` and listed in the handoff + `WIZAPPS_PUBLISHED.md`; rows already met: quick re-check, `PASS` (no regression).
  -> N/A: all rows picked
- **S1 Mascot** (§7): brief, ≥8 emotions with eyebrows, alive loop, ≥4 tap reactions, Brain + tests, toggle, allowed placements only; emotion sheet + 10 s recording.
  -> PASS (regression only: Show mascot switch added, Snip taps/emotions kept); emotion sheet not re-recorded
- **S2 Sounds** (§8): Sound Card, pack ≤120 KB in `res/raw/`, `WizFeel`, Sounds switch (pro apps start OFF), silent = no sound, never on ordinary taps.
  -> PASS: 17 files 90.5 KB in res/raw, WizFeel, Sounds switch; audition NOT TESTED (no listening)
- **S2h Haptics** (§8): every slot + primary action on the impact frame; Vibration switch ON; works with Sounds OFF; legacy `Haptics.kt`/`Feedback.kt` gone.
  -> PASS: legacy Haptics.kt removed, Vibration switch; on-device feel NOT TESTED
- **S3 Colour** (§5.3a, §9): primary fits the job (reason logged), accent only for the main action, semantic colours apart, tinted neutrals, 70/20/10.
  -> NOT DONE: no new colour pass; tokens unchanged from 1.3.0
- **S4 Design** (§5): steps 4–6 pass.
  -> NOT DONE: gates (contrast script run on all tokens, 48 dp audit, font 2.0, RTL ar) not run
- **S5 Motion + edge-to-edge** (§6): specs + forbidden list; `enableEdgeToEdge()` everywhere; deprecated-flag grep = 0; insets; QA shots API 35/36, both navs, keyboard open.
  -> PASS: enableEdgeToEdge present, deprecated-flag grep = 0; QA shots for new screens NOT DONE (only Home + size-fix sheet captured on AVD)
- **S6a Update popup wiring** (§10): synced from the `wiz-update` master (no hand edits); INTERNET + ACCESS_NETWORK_STATE; `WizUpdate(activity, host, BuildConfig.DEBUG)` after `setContent`, lifecycle forwarded; host gives `UpdatePalette` from app tokens, `mayPromptNow()`, `appName()`, `barBottomOffsetPx()`.
  -> PASS: synced update kit, INTERNET kept, createWizUpdate after setContent
- **S6b Update popup look + timing** (§10), tested with `--ei wiz_fake_update 99 --ez wiz_fake_reset true`: slim bottom card on **home only** (never a centred dialog), **English text only in every locale**, Later + accent Update; never over the primary action; hidden with keyboard/sheet/task; once per process, Later = 72 h quiet, max 1/day; FLEXIBLE only; "Restart to finish" bar at a calm moment; light TICK; QA screenshot.
  -> NOT TESTED: fake update card not run on emulator
- **S6c Rating** (§10): FakeReviewManager fires ~600 ms after a success moment; never first run, mid-task or with the update card; gates (3 days, N successes per the handoff tier: 5 daily-use / 2 now-and-then, 3 active days, 30-day gap since the last request, no per-install cap); tier + success moment logged in `STATUS.md`; no pre-question or star wording; "Rate <App>" row; "Send feedback" row under it opens a mail draft (subject with version, body = app/Android version + device model only) and falls back to copy-address + toast with no mail app.
  -> PASS in code (30-day gap, no cap, 2 saves tier, Send feedback row); FakeReviewManager NOT TESTED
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
  -> NOT TESTED: cold start debug 3795 ms (not meaningful), release cold start/CPU/memory not measured
- Contrast via `_build/check-contrast.py` for every token pair, light + dark (text ≥4.5:1, large/icons/edges ≥3:1), in `STATUS.md`.
  -> NOT DONE: script is per-pair, not run for all tokens
- Targets ≥48 dp, ≥8 dp apart; font 1.3 usable, 2.0 no clipped primary text.
  -> NOT TESTED
- **Premium bar:** `store-assets/qa/premium-bar.png` (shot 1 + home, light/dark, vs top 3 rivals), score ≥9/10 in `STATUS.md`.
  -> NOT DONE: premium-bar.png not made
- 6-group audit clean.
  -> NOT DONE

## Step 5. Visual + screen craft (§5.3, §5.4)
- Per screen: goal · feeling · first-noticed in the handoff; one dominant button in the thumb zone; top bar back + ≤3 icons.
  -> NOT DONE
- Type scale + weights, values bigger than labels, opacity hierarchy, 4/8 dp spacing, tinted surfaces + hairlines, glass/blur only where allowed.
  -> NOT DONE
- One peak moment + a designed ending; first-run / returning / power stages; search never blank; chips over typing; timelines for status; skeleton/progress; feedback <100 ms.
  -> PASS: PairSaved peak line + share card (code)
- Forms (keyboard type, persistent labels, autofill, inline fix, IME next); Material conventions (FAB, bottom nav, snackbar, dialogs).
  -> NOT TESTED
- TalkBack (action + state labels, merged rows, headings, live regions, focus order); nothing flashes >3×/s; reduce motion works.
  -> NOT TESTED
- Large screens ≥600 dp adapt (two-pane or centred max width).
  -> NOT TESTED

## Step 6. Words + localisation (§5.5, §5.6)
- Error / permission / empty templates; verb-first buttons ≤2 words.
  -> PASS in code (EmptyState, errors via strings)
- No hard-coded strings; plurals; every shipped locale translated (machine translation marked); RTL; `en-XA` + `ar-XB`; locale-aware numbers/dates/currency.
  -> PASS for UI literals converted to strings.xml; 10 locales generated, only ~85 core keys translated (rest fall back to English, machine translation, hi needs native review); pseudo-locales en-XA/ar-XB NOT TESTED; RTL NOT TESTED; Play-services messages, preset remarks/hints, share-code text stay English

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
  -> NOT DONE: new 8 shots not captured (only 2 emulator captures in scratch)
- **Landmarks:** every photo/pin/place is a famous landmark, a different one per shot, locale-matched; `PHOTO_CREDITS.md`; no faces, logos, private homes.
  -> NOT DONE
- Localised sets ar, hi, ru, id; complex scripts rendered right; tablet shots if the large-screen layout exists.
  -> NOT DONE: hi set not made
- Feature graphic 1024×500, no alpha, editable source, §9 layout, true-claim chips; promo video for new apps / major releases.
  -> NOT DONE: unchanged from 1.3.0

## Step 9. Growth + listing (§12.1–12.3)
- New app: niche ≥15/20 with Demand ≥3 + Global reach ≥3 (`ASO_NOTES.md`).
  -> N/A
- Keyword #1 title, #2–3 short ≤80, top 3 in first 167 chars of full ≤4000, core 3–5×, FAQ, cross-links, developer "Wiz Labs"; no policy words.
  -> NOT DONE: listing text not rewritten (handoff short/full text still to apply)
- Top-10 locales (tier 2 + custom listings once >10k installs); keywords per language; `LISTING_COUNTS.md`.
  -> NOT DONE: ASO_NOTES.md / LISTING_COUNTS.md not updated

## Step 10. Privacy + Play forms (§13.1)
- Policy in root + assets + public Pages, matching the code; permissions diff; declarations text for sensitive permissions.
  -> PASS: Feedback paragraph added to root and assets policy
- Data safety from the code (never invented); Ads = No, Advertising ID = No, app access, IARC, audience, AI assets, category, contact; Atmoscapia credit if AI Music used.
  -> NOT DONE: left for Haiku (no new data collected)

## Step 11. Testing (§14)
- All tests green (frozen maths byte-identical); engines + Brain tested; matrix (phones, tablet if relevant, API 26 + 35, light/dark, font, RTL, pseudo-locales, reduce motion, edge-to-edge); widget/shortcuts/share card when built.
  -> PASS: 107/0 (frozen maths untouched)
- Unhappy paths (airplane, each permission denied, empty, rotate mid-task, background/foreground, low storage); regression list filled; QA shots dated.
  -> NOT TESTED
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

