# Play Console listing steps (for Haiku): Wiz Photo Fit, first Production release 1.3.0 (4)

Branch `aso/photofit-production-1.3.0`. Source of every text: `fastlane/metadata/android/<locale>/`. Rules: Chrome only, paste exact file contents (UTF-8, no edits), do not change the build, versionCode or any other setting. Do not add store art in this pass.

## A. Listing text (Grow users > Store presence > Main store listing, then Translations)
For each locale below open that language's listing (add the language first via Manage translations if it is missing; pick the Play language named in the table), then:
| Play field | File |
|---|---|
| App name | `<locale>/title.txt` |
| Short description | `<locale>/short_description.txt` |
| Full description | `<locale>/full_description.txt` |
Locales and Play language names:
| Folder | Play language | Note |
|---|---|---|
| en-US | English (United States) en-US (default listing) | |
| en-IN | English (India) | same text as en-US |
| en-GB | English (United Kingdom) | same text |
| en-AU | English (Australia) | same text |
| en-CA | English (Canada) | same text |
| hi-IN | Hindi hi-IN | hand-written |
| es-419 | Spanish (Latin America) | machine-translated |
| es-ES | Spanish (Spain) | copy of es-419 |
| es-US | Spanish (United States) | copy of es-419 |
| pt-BR | Portuguese (Brazil) | machine-translated |
| pt-PT | Portuguese (Portugal) | copy of pt-BR |
| id | Indonesian | machine-translated |
| ar | Arabic | machine-translated, RTL |
| ru-RU | Russian | machine-translated |
| tr-TR | Turkish | machine-translated |
| vi | Vietnamese | machine-translated |
| fr-FR | French (France) | machine-translated |
| fr-CA | French (Canada) | copy of fr-FR |
Leave graphics fields as they are. Save after each language, then Publish changes (or send for review) once all are saved. Counts are in `store-assets/LISTING_COUNTS.md`; the Console counter must show title <= 30, short <= 80.

## B. Production release notes (Release > Production > Create new release, upload the existing 1.3.0 (4) AAB, no change)
Release notes use `<lang>` tags. Paste each file `fastlane/metadata/android/<locale>/changelogs/4.txt` into the matching language box (Play uses the same languages as above; es-ES, es-US, pt-PT, fr-CA, en-IN/GB/AU/CA take the file of their own folder). Each note is <= 500 characters. Release name: `1.3.0 (4)`.
Paths: `<locale>/changelogs/4.txt` for locale in en-US, en-IN, en-GB, en-AU, en-CA, hi-IN, es-419, es-ES, es-US, pt-BR, pt-PT, id, ar, ru-RU, tr-TR, vi, fr-FR, fr-CA.

## C. Do not do
Do not change versionCode, the AAB, countries, pricing, data safety or content rating. Do not post screenshots from this branch. Report any field the Console rejects (character counter, policy warning) with the locale and field name, and stop on that locale.
