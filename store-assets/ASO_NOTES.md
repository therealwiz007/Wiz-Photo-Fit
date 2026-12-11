# Wiz Photo Fit: ASO notes for the first Production release (1.3.0 (4))

Researched 2026-12-09 with the built-in browser on play.google.com/store/search (gl=IN and gl=US, hl=en; plus native-language searches). Re-check date: **2027-01-08** (30 days, WIZAPPS_PLAN §12.7).
Method limits (be honest): volume scores are judgement from rank position, autocomplete-style repetition and the number of near-identical rival apps; Google Trends and Play autocomplete a-z were not run. About 18 en candidates and 2-3 terms per other language were checked, below the 30-50 in §12.3. Installs and rating come from the app detail pages.

## 1. Competitor table (en, gl=IN, top results for exam / KB terms)
| App (developer) | Title | Short description | Installs | Rating |
|---|---|---|---|---|
| Aarvion | Photo Resizer & Signature 20KB | Compress photo & signature to 10KB, 20KB, 50KB for SSC, UPSC, IBPS, exam forms | 10K+ | 4.2 (346) |
| Farluner | Photo & Picture Resizer | Batch photo resizer: resolution changer, file size reducer, photo size editor | 10M+ | 4.5 (271K) |
| Apptivize | Exam Photo Resizer & Editor | Resize exam photos for govt forms for JEE, NEET, SSC, UPSC, bank exams in KB | 1K+ | 4.2 |
| Ynoxa | Photo Resizer KB & Signature | Photo & signature resizer: exact KB, MB to KB, AI upscaler & background remover | 5K+ | 4.4 (108) |
| As Brothers | Signature Resize 10kb to 20kb | Resize Photo & Signature to 10KB, 20KB, 50KB for SSC, UPSC, Exam Forms | 500+ | 4.8 |
| As Brothers / Amjack | Photo Resizer: 20KB to 50KB | Resize exam photo & signature to 20KB, 50KB. Perfect for SSC, UPSC & forms | 100+ | 4.8 |
| mobifystudio | Photo Resizer: Compress KB MB | Resize photos to exact KB/MB. Compress images for forms, exams & passport photo | 50K+ | 4.7 |
| DictionaryAndTranslator | JPEG Image Compressor & Resize | Compress, resize, crop, and convert photos | 1M+ | 4.5 |
| Dhanuk | GovPhoto: Exam Photo Resizer | n/a | 100+ | 5.0 (5) |
Other top-8 names seen: One Music Player "Compress image size in kb & mb", Double Ape "Compress Image - MB to KB", CarrySo "Photo Compressor, Resizer: KB", EclixTech, Unidad Innovations, Star App Team, T.S. Studio, Bagofa, Teacher Junction, CodingMSTR, HJoon "Sarkari Photo Resizer". Passport / ID top 8 (IN and US): Andronepal, Passport Photo Online, StedyWorks, KX Camera Team, neidbau (PhotoID), Easyelife, iMediaStar, Nuts Mobile, ZW Studio (IDFrame).
Reading: head terms ("photo resize in kb", "image resizer") are held by 10K-10M installs apps with KB in 7-8 of the top 8 titles. Exam-specific apps are all small (under 10K installs). No title in the top 8 names SSC, NEET, JEE or UPSC; they only appear in short descriptions. No competitor in the top 8 combines exam sizes, ID/passport print sheet and batch compress.

## 2. Keyword scores (Intent 1-5 x Volume 1-5 / (1 + top-10 titles containing it))
| # | Keyword (en) | Intent | Vol | Rival titles | Score | Placed in |
|---|---|---|---|---|---|---|
| 1 | ssc photo resize / ssc photo size | 5 | 3 | 0 | 15.0 | short, first 167, full 5x |
| 2 | neet / jee / upsc photo size | 5 | 3 | 0 | 15.0 | short, full |
| 3 | ibps / sbi / bank form photo size | 5 | 2 | 0 | 10.0 | short ("bank"), full |
| 4 | railway / rrb photo size | 5 | 2 | 0 | 10.0 | full |
| 5 | reduce photo size in kb | 4 | 4 | 2 | 5.3 | full headings |
| 6 | exam photo (resizer) | 5 | 4 | 3 | 5.0 | title, first 167, full |
| 7 | photo and signature resize 20kb | 5 | 4 | 4 | 4.0 | short, full |
| 8 | compress photo to 50 kb | 4 | 4 | 3 | 4.0 | first 167, full |
| 9 | signature resize 20kb | 5 | 3 | 4 | 3.0 | full FAQ, short |
| 10 | passport size photo (print sheet) | 4 | 5 | 8 | 2.2 | full, ID section |
| 11 | photo resize in kb | 5 | 5 | 8 | 2.8 | title ("KB"), short |
| 12 | image resizer | 3 | 5 | 5 | 2.1 | full (light) |
| 13 | id photo maker | 3 | 4 | 8 | 1.3 | full (light) |
Decisions: title kept at `Wiz Photo Fit: Exam Photo&Sign` (30; exam + photo + sign, already indexed, no churn). KB and SSC/UPSC/NEET/JEE go in the short description. Experiment candidate for a Play listing A/B test (one at a time, section 12.7): title `Wiz Photo Fit: SSC Photo & Sign` (30) against the current one.
Hindi (hi-IN) wording seen in rival titles: "फोटो का आकार कम करें", "फोटो साइज कम करें - MB से KB", "फोटो और सिग्नेचर रिसाइज़र KB", "फोटो व साइन रिसाइज़र: 20KB", "पासपोर्ट साइज़ फोटो मेकर". hi-IN uses रिसाइज़ / सिग्नेचर / पासपोर्ट साइज़ फोटो and keeps exam names in Latin script (SSC, NEET).

## 3. Per-locale research (native-language search, top results)
| Locale | Terms searched | Pattern in rival titles | Chosen title keyword |
|---|---|---|---|
| es-419 | reducir tamaño foto kb; foto pasaporte; redimensionar imagen | "Foto carnet", "Creador de Fotos de Pasaporte", "Reducir Tamaño de Fotos", "Comprimir Imagen - MB a KB" | Foto Pasaporte |
| pt-BR | reduzir foto kb; foto 3x4; foto para documento | "Foto 3x4 Para Documentos", "Foto para documentos", "Comprimir Imagem - MB para KB" | Foto Documento |
| id | kecilkan foto kb; pas foto; ubah ukuran foto | "Pas Foto 3x4 4x6: Ganti Latar", "Kompres Foto - MB ke KB" | Pas Foto & KB |
| ar | تصغير حجم الصورة; صورة جواز سفر | "صانع صور جواز السفر والهوية", "ضغط الصور - تصغير حجم الصور" | صورة جواز السفر |
| ru-RU | фото на документы; сжать фото кб | "Фото на документы", "Сжать фото: размер в КБ" | Фото на паспорт |
| tr-TR | vesikalık fotoğraf; fotoğraf boyutu küçültme kb | "Biyometrik Vesikalık Fotoğraf", "Fotoğraf Sıkıştırma - MB KB" | Vesikalık & KB |
| vi | ảnh thẻ; giảm dung lượng ảnh | "Ảnh Thẻ 3x4 4x6: Hộ Chiếu Visa", "Nén ảnh giảm dung lượng" | Ảnh thẻ & KB |
| fr-FR | photo d'identité; réduire taille photo ko | "Appli photo d'identité", "Réduire taille photo", "Compresser image - Mo en Ko" | Photo identité |
No localised exam apps were seen in these markets; passport/ID is the strong intent there, KB reduction second. Exam sizes are India-specific and kept as a supporting line.

## 4. Gap table (true claims rivals did not make in the top 8; checked against code/strings)
| Claim | Evidence in the app | Used in listing |
|---|---|---|
| Exam names in the text (SSC, NEET, JEE, UPSC, RRB, IBPS, PAN ...) | `assets/presets.json`: 36 entries = 35 exams/documents + "Custom" | yes, "Exams supported" section |
| Pass/fail check for size, KB, format, DPI, background | compliance card (README 1.1.0, ResultScreen) | yes |
| Before/after slider | 1.1.0 changelog | yes |
| Custom size builder + share code | `ShareCode.kt`, `PresetBuilderScreen.kt` | yes |
| Photo + signature + passport/ID print sheet + batch compress in one app | features F1-F13 in RESEARCH.md | yes |
| Thumb impression / declaration / parent signature sizes | presets.json: thumb 7, declaration 3, parentSignature 2 | yes (EN, HI) |
| Passport sizes for 9 countries + stamp, 4x6 / A4 sheet | `IdPresets.kt` (10 sizes) | yes |
Not claimed: no "no ads", "100% offline", "no internet", "0 permissions", "best", "official", "guaranteed accepted". The app declares INTERNET (Play updates; ads OFF). Privacy line = "processed on your phone, not uploaded by the app". No Brazil or Indonesia 3x4 / 4x6 cm preset exists, so pt/id texts say "create 3x4 cm in the size builder", not "3x4 preset".

## 5. Flags
- **Machine-translated (not native-reviewed):** es-419, pt-BR, id, ar, ru-RU, tr-TR, vi, fr-FR (and their copies es-ES, es-US, pt-PT, fr-CA). hi-IN is hand-written. Keywords for these were chosen from native-language Play search results, not translated from English.
- **The app UI is English only.** Each non-English full description says so in one line. §12.3 asks for in-app strings in the same languages: NOT DONE (needs a code release; out of scope for this no-code Production release).
- en-GB / en-AU / en-CA are copies of the en-US text (instruction). They would convert better with a passport-photo lead; consider a custom store listing for UK, Australia and Canada.
- Count: text says "35 ready exam sizes"; README and the old listing said 36 (the 36th is the Custom entry).
- Short descriptions contain no banned words (best, top, free, new, #1, no ads, rival names). Full text checked for the same.
- Release notes (changelogs/4.txt) describe user value; the build is unchanged from 1.3.0 (4).

## 6. Store art check against §12.4 (gaps only, no art was rebuilt)
Present and ok: icon-512.png (512x512 RGBA), feature-graphic-1024x500.png (RGB, text "Exam photo & sign, exact KB", Snip), 8 screenshots 1080x1920 from real emulator captures (raws in store-assets/raw/, demo clock 10:00), headline + subline, Snip on shot 1.
Gaps:
1. **Landmark demo-content rule not met.** Demo portrait is an astronaut portrait (NASA PD, `inputs/portrait_1200.jpg`, a recognisable face) and the signature is a made-up name. The rule needs a famous landmark per shot (hi: Taj Mahal, India Gate, Gateway of India ...; others matched to locale) and no recognisable faces. For ID/passport shots a face is needed: use a free-licence landmark in the frame or an illustrated placeholder, to be decided by the owner.
2. `store-assets/PHOTO_CREDITS.md` missing (only inputs/SOURCES.md).
3. `store-assets/CAPTIONS.md` missing.
4. No localised screenshot sets (hi, ar, ru, id).
5. Feature graphic shows only the exam pitch; passport/print sheet and compress are not mentioned. Mascot-count per shot (max 2) not verified.
6. No promo video (15-30 s) and no tablet screenshots.
7. In-app strings are not localised (see flags).


## 1.4.0 localisation (machine translation, flagged)
All 341 UI string keys are now translated in the 9 locales (hi, es, pt-BR, id, ar, ru, tr, vi, fr) by machine translation (tools/i18n/tr_*.py); no English copies remain in values-xx except exam names, units and true cognates. **Every one of these is machine-translated and unreviewed by a native speaker.** Hindi is written as plain student Hindi (exam names stay official); it needs native review before promoting hi-IN. The 7 other listings (es, pt, id, ar, ru, tr, vi, fr) got a 3-bullet "photo + signature together / fix a size error / name strip" block, also machine-translated; their short descriptions are unchanged. Dynamic Play-services model messages, preset remarks/hints and share-code text stay English.

## 7. 1.4.0 listing and art update (2026-12-11)
- No "Updated for 2026" claim anywhere: spec refresh stays NOT DONE, screenshot 3 reads "36 exams. / Ready to go."
- en-US short: "Exam photo & signature resizer: exact KB and size for UPSC, SSC, NEET forms" (75). First 167 chars of the full text hold exam photo, signature, KB. New sections PHOTO + SIGNATURE TOGETHER and FIX A SIZE ERROR replace HOW IT WORKS. FAQ long-tails unchanged (only true ones).
- hi-IN short and full rewritten by hand (not a translation of the en text); needs native review.
- 8 en shots in store-assets/screenshots/ and 8 hi shots in store-assets/screenshots-hi-IN/, all real adb captures (raws in store-assets/raw/), landmark photos in compress and print shots (PHOTO_CREDITS.md). Shots 1 and 4 show the public-domain NASA portrait (a real face, PD) because a portrait is the product input; shot 1 uses the app's own "Copy and edit" copy of SBI PO / Clerk with Background = Keep because the emulator has no Play-services background model (a stock preset needing a light background would fail the check). The "(mine)" suffix is visible in shots 1 and 4. Shot 8 is the light theme with the mascot switched off (so the mascot shows in only 2 shots).
- Feature graphic unchanged: chips and claims ("Exam photo & sign, exact KB") are still true.
- Still open: promo video, tablet screenshots, localised sets beyond hi-IN (ar, ru, id), A/B test of the title.
