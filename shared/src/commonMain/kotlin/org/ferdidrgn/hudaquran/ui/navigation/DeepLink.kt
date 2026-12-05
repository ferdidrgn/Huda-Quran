package org.ferdidrgn.hudaquran.ui.navigation

import org.ferdidrgn.hudaquran.domain.model.SectionKind

/**
 * Maps between app URLs (custom scheme `hudaquran:`, https App Links, or a bare path such as
 * the one the web build reads from `window.location.pathname`) and [Screen] destinations.
 *
 * Anything that builds a shareable `hudaquran:` link (a future share button, a QR code, ...)
 * MUST go through [buildLink] rather than hand-concatenating `"hudaquran://" + path`: the
 * double-slash form treats the first path segment as a host per RFC 3986 and silently swallows
 * it (`hudaquran://surah/2` would parse "surah" as the host, leaving only "/2"). [buildLink]
 * uses the single-slash, no-authority form (`hudaquran:/surah/2`) to sidestep that entirely.
 */
object DeepLink {
    const val SCHEME = "hudaquran"

    /** The one correct way to build a shareable app link — see the class doc for why. */
    fun buildLink(screen: Screen): String = "$SCHEME:${toPath(screen)}"

    fun parse(rawUrl: String): Screen? {
        val path = extractPath(rawUrl) ?: return null
        val segments = path.trim('/').split("/").filter { it.isNotEmpty() }
        if (segments.isEmpty()) return Screen.Home

        val sectionKind = SectionKind.entries.firstOrNull { it.apiPath == segments[0] }
        if (sectionKind != null) {
            val number = segments.getOrNull(1)?.toIntOrNull()
            return when {
                number == null -> Screen.SectionList(sectionKind)
                // A single page opens in the book reader, matching in-app taps (old /page/N links too).
                sectionKind == SectionKind.PAGE -> Screen.MushafPage(number)
                else -> Screen.SectionDetail(sectionKind, number)
            }
        }

        return when (segments[0]) {
            "surah" -> {
                // Bare "/surah" is the Surah list's own address (see toPath), so it must parse back.
                if (segments.size == 1) return Screen.SurahList
                val number = segments[1].toIntOrNull() ?: return null
                val ayah = segments.getOrNull(2)?.toIntOrNull()
                Screen.SurahDetail(number, ayah)
            }
            "favorites" -> Screen.Favorites
            "search" -> Screen.Search
            "games", "oyunlar" -> Screen.Games
            "settings" -> Screen.Settings
            "reciters" -> Screen.ReciterPicker
            "sajda" -> Screen.SajdaAyahs
            "lessons" -> {
                val lessonId = segments.getOrNull(1)
                if (lessonId != null) Screen.TajwidLessonDetail(lessonId) else Screen.TajwidLessonList
            }
            "mushaf" -> Screen.MushafPage(segments.getOrNull(1)?.toIntOrNull() ?: 1)
            "qibla" -> Screen.Qibla
            "mosques", "camiler" -> Screen.NearbyMosques
            "barcode", "barkod", "helal" -> Screen.BarcodeProductLookup
            "esma-ul-husna" -> {
                val index = segments.getOrNull(1)?.toIntOrNull()
                if (index != null) Screen.EsmaulHusnaDetail(index) else Screen.EsmaulHusnaList
            }
            "zakat" -> Screen.ZakatCalculator
            "dua", "duas" -> Screen.DuaList
            // Public web content pages use these aliases when an older hash link is opened.
            // They intentionally land on the nearest useful in-app surface instead of Home.
            "tafsir" -> Screen.Settings
            "prayer" -> Screen.Home
            "about" -> Screen.Home
            // Kept in sync with the Android dhikr widget's hudaquran:/dhikr target.
            "dhikr", "zikr", "tesbih" -> Screen.PostPrayerDhikr
            "hadith" -> {
                val id = segments.getOrNull(1)
                if (id.isNullOrBlank()) Screen.HadithList else Screen.HadithDetail(id)
            }
            "islamic-calendar" -> Screen.IslamicCalendar
            "tracker", "worship" -> Screen.WorshipTracker
            "khatm" -> Screen.KhatmJourney
            "memorization", "ezber" -> Screen.Memorization
            "student" -> Screen.StudentMode
            "offline" -> Screen.OfflineContent
            "additives", "food-additives" -> Screen.AdditiveGuide
            "travel", "seferi" -> Screen.TravelMode
            else -> null
        }
    }

    /** Extracts a bare `/path` from a custom-scheme URL, an https URL, or a path already. */
    private fun extractPath(rawUrl: String): String? {
        val trimmed = rawUrl.trim()
        if (trimmed.isEmpty()) return null

        // hudaquran://host/path — double-slash authority form. Only tolerated for links this
        // app didn't itself generate; [buildLink] never produces this form (see class doc).
        val authorityPrefix = "$SCHEME://"
        if (trimmed.startsWith(authorityPrefix)) {
            val afterScheme = trimmed.removePrefix(authorityPrefix)
            val hostAndPath = afterScheme.substringBefore('?').substringBefore('#')
            val slashIndex = hostAndPath.indexOf('/')
            return if (slashIndex >= 0) hostAndPath.substring(slashIndex) else "/"
        }

        // hudaquran:/path — the form [buildLink] actually produces: no authority, so the very
        // next character is the path, with nothing to mistake for a host.
        val opaquePrefix = "$SCHEME:"
        if (trimmed.startsWith(opaquePrefix)) {
            val pathAndQuery = trimmed.removePrefix(opaquePrefix).substringBefore('?').substringBefore('#')
            return if (pathAndQuery.startsWith("/")) pathAndQuery else "/$pathAndQuery"
        }

        if (trimmed.startsWith("http://") || trimmed.startsWith("https://")) {
            val afterScheme = trimmed.substringAfter("://")
            val slashIndex = afterScheme.indexOf('/')
            val pathAndQuery = if (slashIndex >= 0) afterScheme.substring(slashIndex) else "/"
            return pathAndQuery.substringBefore('?').substringBefore('#')
        }

        if (trimmed.startsWith("/")) return trimmed.substringBefore('?').substringBefore('#')

        return null
    }

    /** Reverse mapping used to keep the browser address bar in sync as the user navigates. */
    fun toPath(screen: Screen): String = when (screen) {
        is Screen.Splash -> "/"
        is Screen.Onboarding -> "/"
        is Screen.Home -> "/"
        is Screen.Games -> "/games"
        is Screen.SurahList -> "/surah"
        is Screen.SurahDetail -> if (screen.scrollToAyah != null) {
            "/surah/${screen.surahNumber}/${screen.scrollToAyah}"
        } else {
            "/surah/${screen.surahNumber}"
        }
        is Screen.Favorites -> "/favorites"
        is Screen.Settings -> "/settings"
        is Screen.ReciterPicker -> "/reciters"
        is Screen.TranslationPicker -> "/settings"
        is Screen.TafsirPicker -> "/settings"
        is Screen.AyahTafsir -> "/tafsir/${screen.globalAyahNumber}"
        is Screen.PrayerLocationPicker -> "/settings"
        is Screen.LanguagePicker -> "/settings"
        is Screen.TajwidLessonList -> "/lessons"
        is Screen.TajwidLessonDetail -> "/lessons/${screen.lessonId}"
        is Screen.Search -> "/search"
        is Screen.SectionList -> "/${screen.kind.apiPath}"
        is Screen.SectionDetail -> "/${screen.kind.apiPath}/${screen.number}"
        is Screen.SajdaAyahs -> "/sajda"
        is Screen.MushafPage -> "/mushaf/${screen.pageNumber}"
        is Screen.Qibla -> "/qibla"
        is Screen.NearbyMosques -> "/mosques"
        is Screen.BarcodeProductLookup -> "/barcode"
        is Screen.EsmaulHusnaList -> "/esma-ul-husna"
        is Screen.EsmaulHusnaDetail -> "/esma-ul-husna/${screen.index}"
        is Screen.ZakatCalculator -> "/zakat"
        is Screen.DuaList -> "/dua"
        is Screen.PostPrayerDhikr -> "/dhikr"
        is Screen.HadithList -> "/hadith"
        is Screen.HadithDetail -> "/hadith/${screen.id}"
        is Screen.IslamicCalendar -> "/islamic-calendar"
        is Screen.WorshipTracker -> "/tracker"
        is Screen.KhatmJourney -> "/khatm"
        is Screen.Memorization -> "/memorization"
        is Screen.StudentMode -> "/student"
        is Screen.OfflineContent -> "/offline"
        is Screen.TravelMode -> "/travel"
        is Screen.AdditiveGuide -> "/additives"
    }
}
