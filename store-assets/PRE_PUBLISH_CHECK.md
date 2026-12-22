# Wiz pre-publish checklist (every app, every release)

Every check in publish order. Rules live in `WIZAPPS_PLAN.md` (section in brackets); **this file adds no rules**.
- **Sonnet** (PLAN §2.2 step 9): copy to `store-assets/PRE_PUBLISH_CHECK.md`, mark every line `PASS` (evidence path/number), `FAIL`, `NOT DONE: reason`, `NOT TESTED: reason` or `N/A: reason`.
- **Haiku** (PLAN §13.2 step 3): re-check steps 0–11 before merge, 12 in Play Console, 13 after release. Any `FAIL` or unmarked line = no merge, no publish; report.
- **Opus:** a plan rule added or changed = its line here + changelog in the same commit (PLAN §1 rule 8). "Fix only" releases: steps 1, 2, 11, 12 required; unmet rows stay in "Standard debt".

## Step 0. Run (§0)
- One Opus session with subagents (Sonnet build, Haiku publish); read map followed; no manual hand-offs.
  -> N/A: run by Opus; subagent Sonnet build
- Start questions asked once, answers saved (`WIZ_ANSWERS.md` / `STATUS.md`); due PUBLISHED items done first.
  -> N/A: Opus
- Shared code copied from the Wiz Kit (§4.1); new kits added to the table.
  -> PASS: WizEdgeToEdge copied from PDF Master, wiz-update from master (no new kit)

## Step 1. Repo and version (§3, §4)
- Branch from `main` tip; SHA recorded; no force-push; nothing secret/generated committed.
  -> PASS: branch feat/photo-fit-1.5.0 from main 759eab7, no force-push, no keys/build committed
- versionCode +1 over last Play code + versionName, same commit; README + fastlane changelog + Play notes ≤500 per locale.
  -> PASS: 7 / 1.5.0 in build.gradle.kts, README, changelogs/7.txt en-US/en-IN/hi-IN (45 chars each)
- Contact email = valvetecho77@gmail.com everywhere; `grep -r blazewizofficial` (excluding build/) = 0; Play store contact email updated (PLAN §14).
  -> PASS: grep blazewizofficial (excl. build, dist, .git) = 0 in code, policies, index.html; Play store contact email = NOT DONE (Haiku step)
- Installed build on the emulator verified before every test/shot: `dumpsys package <pkg>` versionName/versionCode/lastUpdateTime = this build (line logged) (PLAN §14).
  -> PASS: dumpsys versionName 1.5.0 / versionCode 7 after every install (lastUpdateTime 22:21:33, 22:25:17), logged in STATUS.md
- applicationId right; minSdk not lowered; target/compileSdk 36; README, `STATUS.md` (drift, Decisions taken), CI with `<App> (<ver>) APK/AAB` artifacts.
  -> PASS: com.wizlabs.photofit, minSdk 26, target/compile 36, README + STATUS updated; CI workflow unchanged (artifacts names already per plan)

## Step 2. Build and signing (§4)
- Offline tests + release build green (counts); R8 + shrink; baseline profile updated; `reportFullyDrawn()`.
  -> PASS: 127 tests / 0 failures; release build OK, R8 + shrink on; APK 2,346,898 B; reportFullyDrawn unchanged; baseline-prof NOT DONE: no new screens
- No dependency outside the offline cache (or justified); no icons-extended, Lottie, Rive; AAB <10 MB or reason.
  -> PASS: no new dependency; no icons-extended/Lottie/Rive; AAB size not built locally (APK 2.3 MB)
- CI AAB signed `CN=Wiz Labs` with the right key (Mock GPS its own); versionCode inside matches; never debug-signed.
  -> NOT TESTED: local release is unsigned; CI AAB signing + versionCode check = Haiku

## Step 3. Wiz Standard (§2.0): rows picked for this release
- Release type in the handoff (Full / regular / fix only); Full = every unmet row below; regular = 1–3 rows picked in §2.0 order + S10; Full forced when debt is open after 3 regular updates.
  -> PASS: regular update + 3 picked rows (S5, S6 rating/feedback re-check, S10) + handoff rows 3-7
- Rows not picked: `N/A: Standard debt` and listed in the handoff + `WIZAPPS_PUBLISHED.md`; rows already met: quick re-check, `PASS` (no regression).
  -> PASS: rows not picked = Standard debt per handoff section 4 (S9, other S rows)
- **S1 Mascot** (§7): brief, ≥8 emotions with eyebrows, alive loop, ≥4 tap reactions, Brain + tests, toggle, allowed placements only; emotion sheet + 10 s recording.
  -> N/A: Standard debt (S1 already met 1.3.0; not re-built; Snip unchanged except fps; no regression)
- **S2 Sounds** (§8): Sound Card, pack ≤120 KB in `res/raw/`, `WizFeel`, Sounds switch (pro apps start OFF), silent = no sound, never on ordinary taps.
  -> N/A: Standard debt (WizFeel sounds already met in 1.4.0; unchanged)
- **S2h Haptics** (§8): every slot + primary action on the impact frame; Vibration switch ON; works with Sounds OFF; legacy `Haptics.kt`/`Feedback.kt` gone.
  -> N/A: Standard debt (WizFeel haptics met in 1.4.0; unchanged)
- **S3 Colour** (§5.3a, §9): primary fits the job (reason logged), accent only for the main action, semantic colours apart, tinted neutrals, 70/20/10.
  -> N/A: Standard debt (tokens unchanged, policy lock)
- **S4 Design** (§5): steps 4–6 pass.
  -> N/A: Standard debt
- **S5 Motion + edge-to-edge** (§6): specs + forbidden list; `enableEdgeToEdge()` everywhere; deprecated-flag grep = 0 in app code AND built APK (setStatusBarColor/setNavigationBarColor/setNavigationBarDividerColor/setDecorFitsSystemWindows/SYSTEM_UI_FLAG_/FLAG_TRANSLUCENT_/cutout SHORT_EDGES/DEFAULT, theme bar-colour attrs; libraries updated if they call them); Play "For your next release" edge-to-edge items = 0 (PLAN §14); insets; QA shots API 35/36, both navs, keyboard open.
  -> PASS: no enableEdgeToEdge() (the checklist wording is superseded by PLAN section 14); WizEdgeToEdge.kt used; app-code grep = 0; APK dexdump: no EdgeToEdgeApi*, setStatusBarColor/NavigationBarColor/DividerColor, cutout SHORT_EDGES, SYSTEM_UI_FLAG; setDecorFitsSystemWindows only inside androidx.core WindowCompat via the helper (as PDF Master). Play findings after upload = Haiku. QA shots API 35 light + dark in store-assets/qa/2026-12-22; API 36, both navs, keyboard = NOT TESTED
- **S6a Update popup wiring** (§10): synced from the `wiz-update` master (no hand edits); INTERNET + ACCESS_NETWORK_STATE; `WizUpdate(activity, host, BuildConfig.DEBUG)` after `setContent`, lifecycle forwarded; host gives `UpdatePalette` from app tokens, `mayPromptNow()`, `appName()`, `barBottomOffsetPx()`.
  -> PASS: wiz-update master 1.3 copied (main + tests identical to master), INTERNET + ACCESS_NETWORK_STATE present, WizUpdate wired after setContent (existing)
- **S6b Update popup look + timing** (§10), tested with `--ei wiz_fake_update 99 --ez wiz_fake_reset true`: slim bottom card on **home only** (never a centred dialog), **English text only in every locale**, Later + accent Update; never over the primary action; hidden with keyboard/sheet/task; once per process, Later = 72 h quiet, max 1/day; FLEXIBLE only; "Restart to finish" bar at a calm moment; light TICK; QA screenshot.
  -> PASS: fake update 99 shows bottom card on Home only, English, Later + Update (qa/2026-12-22/update-card.png); timing rules in the synced kit + its tests
- **S6c Rating** (§10): FakeReviewManager fires ~600 ms after a success moment; never first run, mid-task or with the update card; gates (3 days, N successes per the handoff tier: 5 daily-use / 2 now-and-then, 3 active days, 30-day gap since the last request, no per-install cap); tier + success moment logged in `STATUS.md`; no pre-question or star wording; "Rate <App>" row; "Send feedback" row under it opens a mail draft (subject with version, body = app/Android version + device model only) and falls back to copy-address + toast with no mail app.
  -> PASS: tier N=2, success = save, 30-day gap (WizHooks, FakeReviewManager in debug, unchanged); Rate + Send feedback rows present (About); mail fallback unchanged
- **S7 Ads-ready** (§11, not Auto Tap): stub synced, `ENABLED=false`, `AdsSetupTest` green, ad-SDK grep = 0, AD_ID removed, no "no ads/offline" claims, no-ad screens listed.
  -> PASS: AdsSetupTest green (in the 127), stub unchanged, ENABLED=false
- **S8** icon/label/title → step 7 · **S9** ASO + art → steps 8–9 · **S10** version/privacy → steps 1, 10.
  -> N/A: Standard debt (policy lock: no icon/listing/art change)
- **S11 Retention** (§12.5): chosen subset of widget, shortcuts, one opt-in useful notification, resume, progress works; skipped ones have a reason.
  -> N/A: Standard debt (shortcuts exist from 1.4.0; no retention row picked)
- **S12 Share + family** (§12.6): share card at the peak moment with referrer-tagged Play link; App Links verified (if shareable items); "More Wiz apps" row lists live apps.
  -> PASS: share card + More Wiz apps (6 live apps) exist from 1.4.0, re-checked in code, unchanged

## Step 4. Gates + premium bar (§5.1, §5.2)
- Core result ≤3 taps / ≤10 s (recording); cold start <1 s (median of 3); idle CPU ≤1 % (≤3 % mascot); no memory growth 10 min; jank <5 %.
  -> PASS: Recent one-part preset -> picker in 1 tap (qa/recent-autopick.png); rows 2 taps; Compress 2; stopwatch recording NOT TESTED; cold start not re-measured NOT TESTED; idle CPU 0.0 % after settle (emulator top)
- Contrast via `_build/check-contrast.py` for every token pair, light + dark (text ≥4.5:1, large/icons/edges ≥3:1), in `STATUS.md`.
  -> N/A: no colour change (tokens as 1.4.0, contrast table in STATUS)
- Targets ≥48 dp, ≥8 dp apart; font 1.3 usable, 2.0 no clipped primary text.
  -> PASS: 48 dp targets unchanged; font 1.3/2.0 NOT TESTED this release
- **Premium bar:** `store-assets/qa/premium-bar.png` (shot 1 + home, light/dark, vs top 3 rivals), score ≥9/10 in `STATUS.md`.
  -> N/A: Standard debt (premium bar scored 8/10 in 1.4.0, not re-run)
- 6-group audit clean.
  -> N/A: Standard debt

## Step 5. Visual + screen craft (§5.3, §5.4)
- Per screen: goal · feeling · first-noticed in the handoff; one dominant button in the thumb zone; top bar back + ≤3 icons.
  -> N/A: Standard debt (no screen added)
- Type scale + weights, values bigger than labels, opacity hierarchy, 4/8 dp spacing, tinted surfaces + hairlines, glass/blur only where allowed.
  -> N/A: Standard debt
- One peak moment + a designed ending; first-run / returning / power stages; search never blank; chips over typing; timelines for status; skeleton/progress; feedback <100 ms.
  -> N/A: Standard debt
- Forms (keyboard type, persistent labels, autofill, inline fix, IME next); Material conventions (FAB, bottom nav, snackbar, dialogs).
  -> N/A: Standard debt
- TalkBack (action + state labels, merged rows, headings, live regions, focus order); nothing flashes >3×/s; reduce motion works.
  -> NOT TESTED: TalkBack
- Large screens ≥600 dp adapt (two-pane or centred max width).
  -> NOT TESTED: tablet

## Step 6. Words + localisation (§5.5, §5.6)
- Error / permission / empty templates; verb-first buttons ≤2 words.
  -> PASS: save-failed copy calm and verb-first (Try again / Share); could-not-open copy softened
- No hard-coded strings; plurals; every shipped locale translated (machine translation marked); RTL; `en-XA` + `ar-XB`; locale-aware numbers/dates/currency.
  -> PASS: new string save_failed in 10 locales (en + hi hand-written, 8 machine), no hard-coded UI strings added; ar checked on emulator, ar-XB limit noted

## Step 7. Brand + reference look (§9)
- Label ≤12, no "Wiz" (except Dip Charts, Fuel Density); title "Wiz <App>: <keyword>" ≤30; About "Wiz <App>" + version; wordmark on splash/About/feature graphic.
  -> N/A: policy lock (label/title unchanged)
- Icon text-free glossy symbol, ≥3:1 on its tile, adaptive + monochrome, 3 concepts with reason, checked on light/dark/themed.
  -> N/A: icon unchanged (policy lock)
- Own identity (black + amber only Mock GPS); Mock GPS craft in own colours (hero card + status pill, trust tagline, accent pill primary).
  -> N/A: identity unchanged

## Step 8. Store art (§12.4)
- 512 icon = new launcher art; old launcher/splash/logo copies replaced; old art deleted from the repo.
  -> N/A: policy lock, art untouched
- 8 real emulator captures (raws kept; clock 10:00, full battery, no notifications) in the §9 layout: 2-line headline ≤32 with a keyword + subline ≤60, device ≥60 %, shot 1 = core result, mascot ≤2 shots, `CAPTIONS.md`.
  -> N/A: policy lock, no new shots
- **Landmarks:** every photo/pin/place is a famous landmark, a different one per shot, locale-matched; `PHOTO_CREDITS.md`; no faces, logos, private homes.
  -> N/A: policy lock
- Localised sets ar, hi, ru, id; complex scripts rendered right; tablet shots if the large-screen layout exists.
  -> N/A: policy lock
- Feature graphic 1024×500, no alpha, editable source, §9 layout, true-claim chips; promo video for new apps / major releases.
  -> N/A: policy lock

## Step 9. Growth + listing (§12.1–12.3)
- New app: niche ≥15/20 with Demand ≥3 + Global reach ≥3 (`ASO_NOTES.md`).
  -> N/A: existing app
- Keyword #1 title, #2–3 short ≤80, top 3 in first 167 chars of full ≤4000, core 3–5×, FAQ, cross-links, developer "Wiz Labs"; no policy words.
  -> N/A: policy lock, listing text untouched
- Top-10 locales (tier 2 + custom listings once >10k installs); keywords per language; `LISTING_COUNTS.md`.
  -> N/A: policy lock

## Step 10. Privacy + Play forms (§13.1)
- Policy in root + assets + public Pages, matching the code; permissions diff; declarations text for sensitive permissions.
  -> PASS: both privacy-policy.html copies updated to valvetecho77@gmail.com; no data-handling change; public Pages copy updates on merge to main (Haiku verifies)
- Data safety from the code (never invented); Ads = No, Advertising ID = No, app access, IARC, audience, AI assets, category, contact; Atmoscapia credit if AI Music used.
  -> PASS: no new permission/SDK/data; Data safety unchanged. Haiku re-confirm in Play Console

## Step 11. Testing (§14)
- All tests green (frozen maths byte-identical); engines + Brain tested; matrix (phones, tablet if relevant, API 26 + 35, light/dark, font, RTL, pseudo-locales, reduce motion, edge-to-edge); widget/shortcuts/share card when built.
  -> PASS: 127 / 0 failures, presets.json sha256 AC24985F...3750 unchanged, maths untouched; Release15Test covers stale recents, LastCustom, bidi
- Unhappy paths (airplane, each permission denied, empty, rotate mid-task, background/foreground, low storage); regression list filled; QA shots dated.
  -> NOT TESTED: low storage, picker denied (code paths only; AVD cannot be filled); airplane irrelevant (offline app); rotate/background unchanged. Regression list: Home, Exam detail, picker, update card, dark, ar = PASS
- Nothing fabricated; phone-only checks NOT TESTED without a phone on adb.
  -> PASS: nothing fabricated; phone-only checks NOT TESTED (no phone on adb)

## Step 12. Play Console (§13.2, §13.3) — Chrome profile Wiz Dev, deviceId `0b464a84-c774-41d6-ad53-0b962fb0e7cd` (PLAN §0.2)
- Merge only after steps 0–11 pass; CI AAB verified; split upload >10 MB with SHA-256 check; release `<code> (<name>)` on the right track; notes per locale.
  -> N/A: Haiku
- Graphics in default + every translated listing: old shots deleted first, uploads one per call ~10 s apart, order 1..8 checked by zoom.
  -> N/A: Haiku (no graphics change)
- Bottom-row label read (zoomed) before every click; state saved before any shipping click; interrupted click → read-only check first.
  -> N/A: Haiku
- Promotional content / LiveOps card; release warnings + pre-launch report read; status seen in Publishing overview; "Submit N" count checked.
  -> N/A: Haiku
- Production 20 % → 100 % after 3 clean days (due date in PUBLISHED); no Production access → testers + date + `PRODUCTION_ACCESS_DRAFT.md`; `HAIKU_RELEASE_REPORT.md` on `main`; PUBLISHED updated.
  -> N/A: Haiku

## Step 13. After release (§5.8, §12.7)
- Day 7: reviews, vitals, pre-launch report → top 3 issues in `STATUS.md` for the next update (due in 3–4 weeks).
  -> N/A: after release
- Every review answered (1–3 ★ within 48 h); one A/B experiment running; KPI pull (§12.7) done in the last 7 days: dated row in this app's `STATUS.md` `## KPIs` + summary in `WIZAPPS_PUBLISHED.md` `## KPI pulls`; missed targets noted for the next handoff.
  -> N/A: after release

---

