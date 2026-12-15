# POLICY_GOV_CHECK 1.4.1 (6) - Play "Missing Source Link for Government Information" (2nd rejection, Dec 14 2026)

Play text (Policy status, read 2026-12-15): the app lacks "clear and accessible URL/link(s) to the original source(s) (for example .gov domains)". Fix list from Play: (1) clarify/add the information in the app, (2) **in the description** a clear, official, valid and functional source for ALL government information in the app, (3) **in the description** an easy-to-see disclaimer that the app does not represent a government entity.

## Why 1.4.0 (5) failed again (our own audit)
Homepages instead of the notice the numbers came from; several numbers did not match the current notices (NEET UG signature, UGC NET signature, MPSC, RRB, BPSC...); private/non-government bodies listed as "official"; a preset with no source (NMMS/NTSE/Olympiad) still in the app and screenshot; disclaimer was paragraph 2; screenshots showed unsourced exam data.

## What 1.4.1 (6) does
- presets.json rebuilt by tools/build_verified_presets.py: 9 exam presets (+Custom), each `officialUrl` = the specific official notice the numbers were re-read from on 2026-12-15, `sources` empty (no third-party link anywhere). Everything we could not tie to a notice that loads was removed (RRB, IBPS, SBI, RBI, NEET PG, SSC GD, BPSC, UP Police, Agniveer, PAN x2, CAT, XAT, CLAT, NIFT, NATA, CTET, ICAR, AISSEE, JNVST, BITSAT, COMEDK, MHT CET, JEE Advanced, CUET PG, NMMS generic).
- ID presets reduced to India, USA, UK, Canada (own government photo page). Schengen, UAE, China, Australia, stamp removed.
- Numbers corrected from the notices: NEET UG signature 4-30 -> 10-50 KB; UGC NET signature 10-50 -> 4-30 KB; MPSC -> 3.5x4.5 cm / 3.5x1.5 cm max 50 KB; SSC signature note; JEE Main 10-200 / 10-100.
- ExamDetail: official link + "From the <notice>... Checked 2026-12-15" right under the title; "Checked in several sources" label hidden for sourced presets; "More references" removed.
- Listing (en-US, en-IN, hi-IN only; the other 15 locales parked in fastlane/hold-locales): line 1 = "Not a government app" disclaimer, line 2 = sourcing statement, no exam names in the hook, short description has no exam name, OFFICIAL SOURCES block = exactly the 13 URLs the app links (checked: listing-not-in-app = [], app-not-in-listing = []).
- Screenshots 1 and 3 retaken (en + hi) on the emulator with the new build: NEET UG screen with source link and checked date; exam list "10 forms" with the not-a-government-app line.
- Website index.html, both privacy policies, README, intro strings (no "bank forms"/PAN) aligned.

## URL check (curl -IL with browser UA, 2026-12-15)
| Item | URL | HTTP |
|---|---|---|
| NEET UG | https://cdnbbsr.s3waas.gov.in/s37bc1ec1d9c3426357e69acd5bf320061/uploads/2025/02/2025020754.pdf | 200 |
| JEE Main | https://cdnbbsr.s3waas.gov.in/s3f8e59f4b2fe7c5705bf878bbd494ccdf/uploads/2025/11/202511021649722475.pdf | 200 |
| CUET (UG) | https://cdnbbsr.s3waas.gov.in/s3d1a21da7bca4abff8b0b61b87597de73/uploads/2026/01/202601031633478370.pdf | 200 |
| UGC NET | https://ugcnet.nta.ac.in/images/information-bulletin-for-ugc-net-june-2025-16042025.pdf | 200 |
| GATE 2026 | https://gate2026.iitg.ac.in/photograph-and-signature.html | 200 |
| UPSC online application | https://upsconline.nic.in/caf/assets/PDF/instruction-photo-signature-upload-upsc.pdf | 200 |
| SSC CGL | https://ssc.gov.in/api/attachment/uploads/masterData/NoticeBoards/Notice_of_adv_cgl_2025.pdf | 200 |
| WBJEE | https://wbjeeb.in/wp-content/uploads/2023/12/Information-Bulletin-WBJEE-2024-Final211223-7-50PM.pdf | 200 |
| MPSC (Maharashtra) | https://mpsconline.gov.in/downloads/Instructions-for-Filling-the-Application-Form.pdf | 200 |
| Passport size, India (3.5 × 4.5 cm) | https://www.passportindia.gov.in/psp/FaqApplicationForm | 200 |
| USA passport / visa (2 × 2 in) | https://travel.state.gov/content/travel/en/passports/how-apply/photos.html | 403/GET 403 |
| UK passport / visa (35 × 45 mm) | https://www.gov.uk/photos-for-passports | 200 |
| Canada passport / visa (50 × 70 mm) | https://www.canada.ca/en/immigration-refugees-citizenship/services/canadian-passports/photos.html | 000/GET 000 |

USA page: 403 to bots (Cloudflare); in Chrome it redirects to https://travel.state.gov/en/passports/apply/help/photos.html (that URL is now used in app + listing) and loads. Canada page: curl times out; loads in Chrome (title "Passport photo requirements - Canada.ca", dated 2026-11-25).

## Residual risks (honest)
- Play gives no per-item detail, so approval cannot be proven in advance. Haiku asks Play policy support before sending.
- Several sources are the previous cycle's notice (NEET UG 2025, UGC NET June 2025, WBJEE 2024, GATE 2026): labelled in the preset name/remarks.
- NTA bulletins give KB only; the px/cm shown with them are our suggestion (said in the remark).
- cdnbbsr.s3waas.gov.in is the government's own file host for NTA bulletins (shown as the link host in the app).
