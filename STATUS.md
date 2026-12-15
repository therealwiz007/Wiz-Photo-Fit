## 2026-12-15 PUBLISHED TO REVIEW: Photo Fit 1.4.1 (6)
- Merged main c057f43; CI AAB signed CN=Wiz Labs, versionCode 6 / 1.4.1, uploaded as Production release 6 (1.4.1).
- Staged 23 old changes replaced: now 9 (release 6, 177 countries + rest of world, en-US short/full/screenshots, en-IN add language, hi-IN short/full). 15 extra locales removed from the listing (parked in fastlane/hold-locales).
- Government apps = No (re-verified). Sent for review once; Play runs ~13 min of automatic checks first.
- NOT done: contacting Play policy support before sending (no quick route in Console; reply takes days).
- If rejected again: STOP (3rd rejection). Read the Policy status text before changing anything.

# Wiz Photo Fit - STATUS (branch fix/photo-fit-gov-sources-1.4.1, 1.4.1 (6))

## 2nd Play rejection fix (Opus review + Sonnet build, 2026-12-15)
Play rejected submission #10 (1.4.0 (5), Dec 14) for the same reason: "Missing Source Link for Government Information". Full audit and result table: store-assets/POLICY_GOV_CHECK.md. Summary: homepages were not the original source and several numbers did not match the current notices, so presets.json is now verified-only (tools/build_verified_presets.py): 9 exam presets + Custom, each linked to the exact official notice read on 2026-12-15, no third-party sources; ID presets cut to India/USA/UK/Canada; listing reduced to en-US, en-IN, hi-IN with the disclaimer as line 1 and an OFFICIAL SOURCES block equal to the app's 13 links; shots 1 and 3 retaken (en + hi); 15 other locales parked in fastlane/hold-locales; version 1.4.1 (6).
Results: all unit tests green (OfficialUrlTest rewritten: official-host allow-list, Checked date, no sources), release APK 2.34 MB unsigned local build; emulator wiz35: exam list, NEET UG detail (en, hi) with source link + checked date. 12 of 13 URLs return 200 to curl; USA (Cloudflare) and Canada (timeout) load in Chrome.
NOT DONE: other 15 locales rewritten; Result/PairResult link and About not re-tested on emulator; px/cm for NTA presets are suggestions (KB is official); removed exams are not in the app (users use Custom size / Fix a size error); LISTING_COUNTS.md not regenerated (en-US 3650 / hi-IN 3544 chars, title 30, short 71/68).

# Wiz Photo Fit - STATUS (branch fix/photo-fit-gov-sources-1.4.0, still 1.4.0 (5))

## Gov-source fix (Sonnet, 2026-12-11) - Play rejection "Misleading Claims: Missing Source Link for Government Information"
Built (handoff PhotoFit_FIX_HANDOFF.md items 1-6 + coordinator extras): `officialUrl` (https, official body domain) on 34 stock presets (Custom + generic = null), every URL curl-checked 200; ExamDetail shows a tappable "Official source: <domain>" (>=48 dp, above the part cards and again in the footer) and ResultScreen / ResultPair show "Check the official notice"; the old third-party `sources` are folded behind a small "More references" expander, never called official; not-affiliated disclaimer in 10 locales on IntroGuide, ExamList header (short form), ExamDetail footer and About; both privacy policies carry the same sentence; listing: disclaimer is the 2nd paragraph in all 18 folders, "Official sources" section with an official URL for every exam/body named (en/hi list all 27 entries incl. the old exam list; other locales list 10 bodies), NMMS/NTSE/Olympiad and TET removed from listing text, no "official/government" in any title/short. Report: store-assets/POLICY_GOV_CHECK.md (per locale) and LISTING_COUNTS.md (tools/listing_check.py regenerates both).
Results: 122 unit tests / 0 failures (3 new in OfficialUrlTest); release APK 2,347,830 B (unsigned local build); AVD wiz35: IntroGuide, ExamList, ExamDetail (en, hi, ar) show disclaimer + link, link opens Chrome, "More references" expander works (store-assets/qa/gov-fix/). NOT TESTED on emulator: About screen, Result / ResultPair "Check the official notice" link (compile-only; same composable as ExamDetail's), ar ExamList header.
Play Help check: answer 9888077 only forbids false affiliation claims / unauthorised government services and "official" claims; it asks for nothing beyond the handoff list. The coordinator also cited answer/9514050 (source links); both satisfied.
NOT DONE: spec refresh (numbers unchanged); screenshots not regenerated (no headline/caption says official/government; shot 3 predates the new ExamList disclaimer line, still truthful); non-en/hi changelogs not extended (en-* and hi-IN got one line).
Round 2 (Opus review): ID/passport presets now carry officialUrl (India passport + "Passport size, India" = passportindia.gov.in, USA = usa.gov/passport, UK = gov.uk/photos-for-passports, Canada = canada.ca passport photos page, Schengen = home-affairs.ec.europa.eu/policies/schengen_en, UAE = icp.gov.ae, China = cs.mfa.gov.cn; Australia + stamp size = null). Listing: all these URLs added to "Official sources" in all 18 folders (OCI = ociservices.gov.in listed in en/hi + every locale), Australia removed from listing text, disclaimer extended to passport offices and embassies (listing + in-app), PAN now https://www.incometax.gov.in (listing + NSDL preset), "Wiz DNS Changer" removed from all footers (in-app More Wiz apps never had it), "35" exam sizes -> "36" to match ExamList and screenshot 3. 123 tests green; emulator: USA preset in en + ar shows "Official source: usa.gov" + new disclaimer (store-assets/qa/gov-fix/id-*). Unverified: travel.state.gov (403 to bots), passports.gov.au / dfat.gov.au (403 or timeout), canada.ca photos page (loads via a browser fetch, curl times out here).
Round 3: honesty fix. We never refreshed the numbers, so no text says sizes come from official notices any more: listing paragraph 2 (18 folders), in-app disclaimer + intro (10 locales) and both privacy policies now say "always check the official notice; each exam links to its official website"; label "Official source" -> "Official website", listing heading -> OFFICIAL WEBSITES.
Official URLs not verifiable by curl (not used anywhere): icar.nta.nic.in, aissee.nta.nic.in, bpsc.bih.nic.in, onlineservices.nsdl.com, tin.tin.nsdl.com (no response); natboard.edu.in (403 to curl, replaced by nbe.edu.in); sbi.co.in/web/careers (404, homepage sbi.co.in used); utiitsl.com root path variants (404, www.pan.utiitsl.com used). RRB has regional sites; indianrailways.gov.in (Railway Ministry) is used for RRB.
Decisions: NTA exams in the listing share https://nta.ac.in; in-app ICAR/AISSEE use https://exams.nta.ac.in/; PAN NSDL = Protean's tinpan.proteantech.in; Agniveer = joinindianarmy.nic.in (Army portal) only.

# Wiz Photo Fit - STATUS (branch feat/photo-fit-1.4.0, 1.4.0 (5))

## 1.4.0 (5) summary (Sonnet, 2026-12-11, after review round 1)
Built: Make both (pair flow, ResultPair, share/save both), Fix a size error sheet, Resume last job, Share card, More Wiz apps, Settings (Sounds / Vibration / Show mascot, Rate, Send feedback, Privacy), WizFeel sound pack (17 files, 90.5 KB), Wiz Update + review kit (30-day gap, no ask cap), shortcuts (3 static + last exam), name/date strip memory, Compress rows now show a 48 dp thumbnail, all UI strings in strings.xml, 10 locales fully translated (341 keys x 9, machine translation).
Fixed in review round: `android:supportsRtl="true"` was missing (ar rendered LTR); `print_note` had an unescaped percent that would have crashed when formatted; debug build now has pseudo-locales (en-XA, ar-XB) for QA.
Results: 119 unit tests / 0 failures; release APK 2,342,906 B (unsigned locally, limit 3.5 MB); AVD wiz35 QA (font 2.0, ar RTL, en-XA, fake update card, FakeReviewManager) in store-assets/qa/. Store art: 8 en + 8 hi shots, CAPTIONS.md, PHOTO_CREDITS.md, listing rewritten, LISTING_COUNTS.md.
NOT DONE: spec refresh (accepted by Opus; no "Updated for 2026" claim anywhere); name/date flags on presets; item 5 flagged presets; ar/ru/id screenshot sets; rival side-by-side for the premium bar; TalkBack, tablet, API 26/36 runtime, airplane/low-storage paths; ar-XB shots; phone check of idle CPU.

## Gates (2026-12-11)
- Contrast (check-contrast.py, tokens in ui/components/Theme.kt, unchanged since 1.3.0; new screens use only these): light text 12142A/F7F8FC 17.07, /FFFFFF 18.12; Muted 5A5F7D on F7F8FC 5.88, on FFFFFF 6.24, on EEF0F9 5.48; Accent 4338CA on F7F8FC 7.45, FFFFFF 7.90, OnAccent FFFFFF on 4338CA 7.90; Good 15803D 5.02, Warn C2410C 5.18, Bad DC2626 4.83 (on FFFFFF). Dark: text EEF0FF 16.65 / 15.15; Muted 9DA3C4 7.61 / 6.92 / 6.14; Accent 8B8CFF 6.55 / 5.96, OnAccent 0E1020 on 8B8CFF 6.55; Good 34D399 8.93, Warn FB923C 7.58, Bad F87171 6.20 (on 171A2E). All 22 pairs >= 4.5:1 (AA).
- 48 dp (clickable bounds dump, 420 dpi): 0 targets under 48 dp on Home (12), Settings (9), size-fix sheet (20), Compress (2), Exam list (15), ResultPair (4).
- Font 2.0 / ar / en-XA: store-assets/qa/{font2,ar,enxa}-{home,settings,sizefix,resultpair}.png. Font 2.0: nothing clipped except the long preset title (ellipsis). ar: mirrored after the supportsRtl fix; big values fixed in round 2 with LRI/PDI isolates (reads "24 KB", qa/ar-resultpair.png); other mixed lines still open (see premium bar gaps). en-XA: all strings pseudo-localised, no truncation of buttons.
- Premium bar gaps (8/10): (1) no side-by-side against the top 3 rivals, so the score is self-assessed; fix in 1.5.0: capture rival shots from the Play pages with permission and score each row. (2) RTL/bidi polish: mixed Arabic+Latin status lines still read oddly (value fixed to "24 KB" in round 2, but the "Fits: 200x230 px, 24 KB" line and "Needed: ..." lines are not isolated); fix in 1.5.0: wrap every number+unit in a bidi isolate through one helper.
- Premium bar: qa/premium-bar.png (own screens only; no rival download permission). Score 8/10: -1 for the RTL value order and the idle CPU number, -1 for no rival side-by-side.
- Round 2 CPU comparison, SAME method (/proc/pid/stat ticks per 10 s on Home after intro, fresh install, same AVD, back to back, debug-signed release builds): 1.3.0 (22ba021) 63/63/62 then 65/66/64 (mean 63.8); 1.4.0 66/65/65 then 68/?/66 (mean ~66). Difference ~3 %, within run-to-run noise (1.3.0 itself moved 63 -> 65 between runs). Both are ~6.5 % of a core on this software-GL emulator, so the 7.2 % earlier is the emulator, not a 1.4.0 regression; no recomposition loop found (mascot off = 0 ticks). Verdict: NOT MET on emulator, check on phone. Fix plan if a phone also reads >3 %: drop the Snip alive loop from 15 to 10 fps and pause it when Home is covered by a sheet or the update card.
- Release timing (debug-signed copy of the release build, AVD wiz35 API 35, software GL): cold start `am start -W` median of 3 = 614 ms as installed (664/614/527), 554 ms after compile speed-profile (680/554/539). Idle CPU on Home 7.2 % of one core with the mascot on (73/74/72 ticks per 10 s from /proc/pid/stat), 0 ticks with mascot off, RSS 133 MB / PSS 29 MB. Budget with mascot is 3 %: NOT MET on this emulator; 1.3.0 was reported 2.7 % by a different method (dumpsys cpuinfo), so check on a phone before promoting.
- Update card: qa/update-card-home.png. Rating: FakeReviewManager fired after each of 2 saves (wiz_review.xml events=2 asks=2); shows no UI by design.

## Decisions taken (1.4.0)
- Round 2: mascot visible in only 2 of 8 shots (1 and 7); shot 8 retaken with Show mascot OFF, en and hi. Round 3: NASA portrait replaced by consented portraits (en shot 1 white-background portrait, hi shot 1 another white-background portrait, shot 4 wall portrait in both sets). Shot 1 now uses the STOCK SBI PO / Clerk preset with Background = Keep and passes ("Both fit"), so "(mine)" is gone. SSC/UPSC are live-capture and have no Make both.
- Size-fix sheet has NO Snip (PLAN section 7: never on input forms; overrides handoff 6b).
- ResultPair gets a zero-height ad slot; size-fix sheet, pair step, share card and More apps are no-ad screens (AdsSetupTest updated, noAd count 11 -> 15).
- Name/date strip date format dd/MM/yyyy.
- Offline Gradle failed on uncached ML Kit artifacts: one online warm-up build was run; later builds are offline.
- Local release signing: Common key props hold another machine's storeFile path, so build.gradle.kts leaves release unsigned locally when that file does not exist (CI signs). For timing only, a copy was signed with the public Android debug key and installed on the AVD.
- Sounds: audition not possible (no listening); seed photofit-1.4.0 kept.
- Shot 1 uses the app's own "Copy and edit" copy of SBI PO / Clerk with Background = Keep, because the emulator has no Play-services background model and a stock light-background preset would show "Needs a fix". The "(mine)" suffix is visible. Shot 3 headline "36 exams. / Ready to go." (no 2026 claim, spec refresh NOT DONE).
- Added supportsRtl and debug pseudo-locales (see above); Compress list rows show a thumbnail (decoded off the main thread at 160 px).
- Shared kit edits: ReviewPolicy 30-day gap / no cap; sound-kit presets/photofit.json committed to wiz-labs-handoff main as 178e4bb; recipes.py edits NOT committed (list in SONNET_TO_HAIKU.md); PLAN rows committed 4599112.

# Wiz Photo Fit - STATUS (branch feat/photo-fit-ad-slots-1.3.0, 1.3.0 (4))

Earlier releases: 1.0.0 (1) live; 1.1.0 (2) redesign; 1.2.0 (3) INTERNET for Play in-app updates (published on Closed testing - Alpha per user, 2026-11-28).

## What this release does (handoff SONNET_FOLLOWUP_PHOTO_FIT_ADS.md, items 1-12 + 13A)
- wiz-ads 0.3 SDK-free copy (`com.wizlabs.ads`, `WIZ_ADS_SDK_LINKED=false`), `AdsSetup.kt` with 5 slots, ENABLED=false, `result_exit` hook, debug guard, `AdsSetupTest`. No AdMob/UMP dependency, no AD_ID, no app-ID meta-data.
- Launcher label "Photo Fit" (`app_name`); "Wiz Photo Fit" = `app_full_name` (About, update prompt).
- Studio Indigo theme (tokens in `ui/components/Theme.kt`), new tape-card icon, indigo splash, privacy-policy colours, website colours. Yellow grep (FFC400/FFD54D/8F6A00) = 0 in app code.
- Snip: 11 looks (10 emotions + neutral) with eyebrows, ~200 ms morph, always-alive 15 fps loop, 72 dp on Home, one-shot reactions, 4 tap reactions + haptic tick.
- Edge-to-edge: `enableEdgeToEdge()` in the only activity, deprecated-API grep = 0, insets per screen, cutout-safe landscape.
- Claims cleaned (README, fastlane en-US + hi-IN, policy x2, strings). Policy: "No ads are shown in this version. Ads by Google AdMob may come in a later version".
- Store art: all new (see SONNET_TO_HAIKU.md "New assets"). Screens are real `adb screencap` captures.

## Decisions taken (logged, not asked)
- Icon: 3 concepts in `store-assets/icon-concepts/`. Picked C "tape card" (white photo card + portrait, sky crop marks, sky tape measure). Reason: reads at 48 px (3 shapes), and the tape-measure strip is unique (rivals use a plain crop frame or camera glyph); B read cleanest but is the generic crop-bracket look.
- Splash: Android 12+ system splash can show only the icon, so the "Wiz Photo Fit" wordmark is on Home, not on the splash. AVD splash animation not authored.
- Mascot tech: Compose Canvas, code-drawn (no Lottie/Rive). Idle clock is Snip's own (`rememberAliveClock`, 15 fps, never self-settles); the app-wide 9 s idle settle is NOT used for Snip (contract overrides it). Still frame only for reduce-motion / Battery Saver / unfocused.
- `SnipExpression.SEARCHING` removed (replaced by CURIOUS/THINKING). ChecksFail is now WORRIED (kind line "...Easy to sort.").
- Editor crop brackets use fixed light indigo `#8B8CFF` and the head oval sky `#38BDF8` so they read on the dark editor canvas in both themes.
- Local release signing: `app/build.gradle.kts` reads the common key props by absolute path (`/Users/aashish/Desktop/Personal FIles/Wiz Labs/KEYS/keystore.properties`) when `KEYSTORE_FILE` is unset; CI still uses the `KEYSTORE_*` secrets. Local release APK verified signer CN=Wiz Labs. NOTE: Photo Fit 1.0.0 was originally signed with `photo fit.jks`; if Play rejects a Common-key upload (key mismatch), STOP and report, do not switch keys.
- Screenshot 8 = dark Home ("Light and dark themes") because the app ships English only (no Hindi UI). No hi-IN image folder exists, so none was made.
- Result screenshot (1) uses the Signature slot of SSC (passes all 4 checks). The Photo slot needs a white background, and the emulator has no Play-services ML modules (background tool "not ready"), so a Photo result would show a failing background check; that is real app behaviour, not hidden.
- Photo input (1.3.0 history) = NASA public-domain portrait; signature input generated for this release (store-assets/inputs/SOURCES.md). No private person used.
- Emulator GNSS icon sits in the status bar of screenshot 2 (demo mode cannot hide it). Left unedited.
- Removed old 1.1.0 art sources: `tools/store-art/feature.html`, `sample-*.html`, old `raw/*`, old `screenshots/*`, old HTML-based icon. New pipeline: `tools/store-art/make_shots.py` (frame + headline only), `snip_svg.py`.

## Results (real)
- `gradle --offline --no-daemon :app:testDebugUnitTest :app:assembleRelease`: PASS. Unit tests 76 PASS / 0 FAIL / 0 errors.
- Release APK (signed, CN=Wiz Labs): 1,921,057 bytes (1.83 MB, limit 3.2 MB). Label "Photo Fit", versionCode 4, versionName 1.3.0, targetSdk 36.
- Merged permissions: INTERNET, ACCESS_NETWORK_STATE, DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION (AndroidX signature permission). No AD_ID.
- `grep -rE "com\.google\.android\.(libraries\.ads|ump)" app/src` = 0; releaseRuntimeClasspath has no ads-mobile-sdk / user-messaging-platform / play-services-ads.
- Edge-to-edge grep (statusBarColor ... FLAG_TRANSLUCENT) = 0 lines in app/src.
- Emulator wiz35 (API 35, 1080x2400), one at a time, release APK: Home, search, exam detail, picker, editor (photo + signature + ID), result + checks + compare slider, print sheet, builder, dark theme, About, Exam list: PASS. Ad slots take 0 height (About end, Result, Exam list show no gap).
- Snip budget on Home idle (release): CPU samples 4.0 / 0.0 / 4.0 % (mean 2.7 %, limit 3 %); 150 frames in 10 s = 15 fps; gfxinfo legacy janky 0.00 %, p50/p90/p99 = 17/17/20 ms (emulator frames sit at the vsync deadline, so the new "janky" metric reads 100 %: not claimed as PASS). No allocation in the draw path by construction (reused Paths/FloatArrays), not profiled.
- QA captures in `store-assets/qa/`: launcher icon on home, About end (gesture, 3-button, landscape+3-button), Exam list, emotion sheet, `home-idle-10s.mp4` (true 10 s screenrecord), `snip-emotions-10s.mp4`.

## NOT DONE / NOT TESTED
- `snip-emotions-10s.mp4` is a 36-frame screencap sequence at 4 fps (9 s), NOT a screenrecord: `screenrecord` captured only 1-3 frames while the search keyboard/taps ran. It shows blink, glance, wink and the curious/thinking change but is coarse.
- Face auto-fit and background swap on a device with Play-services ML modules; TalkBack; 200 % font scale; reduce-motion; RTL; tablet; API 26/29/36 runtime; keyboard-open forms in 3-button mode; every screen in landscape (only About checked); Hindi.
- Cold start timing, 12/48 MP timing (unchanged code).
- Play "deprecated APIs" scan: no AAB scanned. LIBRARY-INTERNAL classes (androidx.activity EdgeToEdge*, material) may still be listed by Play; unverified.
- Splash wordmark and AVD splash animation (system splash limits). Tablet screenshots (none exist).
- Gradle `-q` runs: lint not run.

## ASO (added after review)
- Earlier "hi-IN over the limit" claim was WRONG: `wc -m` counted bytes in the C locale. Real character counts: hi-IN title 30 / short 70 / full 1930, en-US 30 / 75 / 3104. All inside Play limits (30 / 80 / 4000). hi-IN left unchanged.
- en-US full description refreshed: opening line ("photo and signature resizer for online forms"), Snip and indigo themes bullets, compressor heading "(reduce photo size)". No banned words (best, free, #1, top).
