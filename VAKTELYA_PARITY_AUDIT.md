# Vaktelya parity audit — first implementation pass

Date: 2026-11-30. Evidence is current repository source plus the prior APK/REA matrix. The original Vaktelya APK is not available in this worktree, so no new APK/runtime claims are made.

## Platform coverage snapshot

| Capability | Phone Android | Android TV | Android Auto | Automotive OS | Wear OS | iOS / Apple Watch | Web JS/Wasm |
|---|---|---|---|---|---|---|---|
| Nearby mosque lookup | OSM flow + Android one-shot location; current branch | Not exposed; TV is media-focused | Not exposed; keep interaction out of driving UI | Not exposed; media category | Not exposed | UI shared but iOS provider still returns null | Browser one-shot geolocation implemented for JS/Wasm; user action and secure context required |
| Barcode product lookup | Play services Code Scanner + OFF v3 | Scanner dependency excluded | Not exposed | Scanner dependency excluded | Not exposed | no scanner implementation | manual lookup UI; no browser scanner implementation |
| Collective Esma audio | shared screen and local recording | Common screen may be reachable, not TV player parity verified | Esma browsing not exposed | media only | watch remote control only | common screen; physical audio not verified | common screen; browser playback not verified |
| Quran lessons | six local lessons, pronunciation action | no dedicated TV learning flow | must remain out of driving UI | media only | no lesson flow | shared screen; pronunciation provider varies | shared screen; browser pronunciation varies |
| Notifications/alarms | rich prayer reminder settings/scheduler already exist | not appropriate | car notification behavior OS-controlled | media-only app | companion playback/watch surfaces; alarm parity not audited | iOS notification path exists; exact parity open | push/browser restrictions and support open |
| Share cards | ayah/hadith/dua/esma formats, themes, native share | no TV sharing flow | no car share flow | no share flow | no share flow | native share actual exists | Web Share/clipboard/download fallbacks; failure feedback needs review |

## Findings

- The previous code already included prayer notifications and multiple adhan/tone settings, a reciter catalog, Quran/Tajwid course pages, share cards for ayah/hadith/dua/Esma, TV media surfaces, Android Auto media catalog, AAOS media module and Wear playback controller. New work must improve parity without replacing those systems.
- This turn adds locally stored completion tracking and a progress indicator for the six existing Tajwid lessons. Existing course copy remains unchanged; it is practice material and recommends teacher review. No unsourced lesson corpus was added.
- Nearby mosques and barcode lookup currently form phone-oriented flows. TV/Auto/AAOS/Wear should expose only appropriate functions; a car UI must not inherit general Quran reading, camera scanning or long-form lesson controls.
- Web JS/Wasm now request one-shot browser geolocation from the user-initiated search. iOS still has no CoreLocation actual provider. Browser runtime permission and secure-context behavior have not been device-verified.
- Shared screens compiling does not prove surface availability, native permission UX, playback, sound, geolocation, scanner, accessibility or store compliance on every device.
- Diyanet API access still needs approved credentials. AlAdhan remains active. No secret, guessed private endpoint, or unauthenticated claim was added.

## Official platform references checked

- Android TV quality: https://developer.android.com/docs/quality-guidelines/tv-app-quality
- Android Auto media and car quality: https://developer.android.com/training/cars/apps/media and https://developer.android.com/docs/quality-guidelines/car-app-quality
- Wear quality and glanceable UX: https://developer.android.com/develop/adaptive-apps/quality-guidelines/wear-app-quality and https://developer.android.com/design/ui/wear/guides/get-started/design-for-wearables/principles
- Android exact alarm behavior: https://developer.android.com/develop/background-work/services/alarms
- Official Diyanet API: https://awqatsalah.diyanet.gov.tr/
- OSM copyright/policy: https://www.openstreetmap.org/copyright and https://operations.osmfoundation.org/policies/api/
- Open Food Facts v3 and API terms: https://openfoodfacts.github.io/documentation/docs/Product-Opener/v3/products/get-api-v3-product-code/ and https://openfoodfacts.github.io/openfoodfacts-server/api/
