# Vaktelya parity plan — prioritized backlog

## P0 — must be reliable before calling parity complete

| Work | Acceptance criteria | Gate |
|---|---|---|
| Phone nearby mosques and barcode | Permission/denial/offline/empty/result states work; no location retained; external attribution and data limits are visible; halal status stays evidence-based | Android device checks; OSM/OFF live request/privacy review |
| Learn progress | Completion persists locally; resume/progress is visible; content limitations and teacher review are clear | Android + web compilation; UI review and storage behavior |
| iOS/Web location | User gesture initiates location; secure context/permission/denial/timeout are handled; city fallback is explicit | iOS/JS/Wasm build and actual browser/device validation |
| Alarms and sound | Prayer-specific scheduling, channel settings, test feedback, time-zone/reboot resilience and OS permission education | Phone OS versions; iOS; browser support matrix |
| Quran audio/reciters | Correct sources/riwaya, stable resume/queue, background controls, offline behavior and error recovery | Android, Auto, AAOS, Wear, iOS and web matrix |
| Content provenance | All lessons/audio/translations/hadith/duas expose source, license/version and unresolved editorial checks | License review; scholar/editor review for religious instruction |
| All platform entry points | Every shared feature has an explicit per-platform availability decision and no empty/broken menu entry | TV D-pad, Auto DHU, AAOS emulator, paired Wear, iOS and web |

## P1 — learning and daily-use depth

- Expand the six existing Tajwid lesson examples only after qualified editorial review; add quiz/practice and offline assets without claiming automated recitation correctness.
- Add complete reciter browse/filter/download management on platforms that can legally store and play the content.
- Add Ramadan/occasion reminders and prayer commute/departure planning where time/location sources support it.
- Add share formats and per-element controls (Arabic, transliteration, translation, source), web failure feedback, accessible alt text, native share and downloadable image fallback.
- Strengthen tablet/foldable adaptive layouts; add TV-first learning/playback focus flows; keep Auto/AAOS media-only and Wear glanceable.

## P2 — quality and growth

- Refactor verified repeated data/state/network/UI logic into maintainable shared components, with regression checks.
- Audit motion, localization, RTL, reduced motion, accessibility semantics, performance, cache and battery usage across all screens.
- Improve web SEO/content pages and install/offline behavior only where browser APIs truly support it.
- Add opt-in sync/account only after a privacy model and backend are approved.

## External gates

- Diyanet service: approved application, account/client credentials, quotas, and a protected backend proxy.
- Mosque data: coverage/attribution/rate-limit and privacy review for selected source.
- Product barcode data: OFF license obligations, label-vs-certification wording and current dataset limitations.
- Lesson expansion: qualified Quran/Tajwid editorial review and rights-cleared audio/content.
- Release completion: physical devices/emulators, paired Wear, DHU/AAOS, browser and iOS; store category/quality review.
