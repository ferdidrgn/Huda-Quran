package org.ferdidrgn.hudaquran.domain.model

/**
 * [city] is the value actually sent to the AlAdhan API, kept ASCII so the geocoder resolves it
 * reliably; [displayCity] is what the user sees and may use native Turkish characters.
 */
data class PrayerLocation(val city: String, val country: String, val displayCity: String = city) {
    val countryDisplayName: String get() = countryDisplayNames[country] ?: country
    val displayName: String get() = "$displayCity, $countryDisplayName"
}

/** Coordinates of the supported prayer-time cities, used when a provider returns bad metadata. */
fun qiblaCoordinatesFor(city: String, country: String): GeoPoint? =
    qiblaCoordinates["${city.trim().lowercase()}|${country.trim().lowercase()}"]

private val qiblaCoordinates = buildMap<String, GeoPoint> {
    fun add(country: String, cities: String) {
        cities.lineSequence().filter(String::isNotBlank).forEach { row ->
            val (city, lat, lon) = row.split(',')
            put("${city.lowercase()}|${country.lowercase()}", GeoPoint(lat.toDouble(), lon.toDouble()))
        }
    }
    // Province-center coordinates, rounded to two decimals; accurate enough for a city-level
    // qibla fallback and independent from prayer-time API metadata.
    add("Turkey", """
        Adana,37.00,35.32
        Adiyaman,37.76,38.28
        Afyonkarahisar,38.75,30.54
        Agri,39.72,43.05
        Amasya,40.65,35.83
        Ankara,39.93,32.86
        Antalya,36.90,30.69
        Artvin,41.18,41.82
        Aydin,37.85,27.84
        Balikesir,39.65,27.89
        Bilecik,40.15,29.98
        Bingol,38.89,40.50
        Bitlis,38.40,42.11
        Bolu,40.74,31.61
        Burdur,37.72,30.29
        Bursa,40.19,29.06
        Canakkale,40.15,26.41
        Cankiri,40.60,33.62
        Corum,40.55,34.96
        Denizli,37.78,29.09
        Diyarbakir,37.91,40.24
        Edirne,41.68,26.56
        Elazig,38.67,39.22
        Erzincan,39.75,39.49
        Erzurum,39.90,41.27
        Eskisehir,39.78,30.52
        Gaziantep,37.07,37.38
        Giresun,40.91,38.39
        Gumushane,40.46,39.48
        Hakkari,37.57,43.74
        Hatay,36.20,36.16
        Isparta,37.76,30.56
        Mersin,36.81,34.63
        Istanbul,41.01,28.98
        Izmir,38.42,27.14
        Kars,40.60,43.10
        Kastamonu,41.38,33.78
        Kayseri,38.72,35.49
        Kirklareli,41.73,27.23
        Kirsehir,39.15,34.16
        Kocaeli,40.77,29.92
        Konya,37.87,32.48
        Kutahya,39.42,29.98
        Malatya,38.36,38.31
        Manisa,38.61,27.43
        Kahramanmaras,37.58,36.93
        Mardin,37.31,40.74
        Mugla,37.22,28.36
        Mus,38.73,41.49
        Nevsehir,38.62,34.71
        Nigde,37.97,34.68
        Ordu,40.98,37.88
        Rize,41.02,40.52
        Sakarya,40.69,30.40
        Samsun,41.29,36.33
        Siirt,37.93,41.94
        Sinop,42.03,35.15
        Sivas,39.75,37.02
        Tekirdag,40.98,27.51
        Tokat,40.32,36.55
        Trabzon,41.00,39.72
        Tunceli,39.11,39.55
        Sanliurfa,37.17,38.79
        Usak,38.68,29.41
        Van,38.49,43.38
        Yozgat,39.82,34.81
        Zonguldak,41.45,31.79
        Aksaray,38.37,34.03
        Bayburt,40.26,40.23
        Karaman,37.18,33.22
        Kirikkale,39.85,33.51
        Batman,37.88,41.13
        Sirnak,37.52,42.46
        Bartin,41.63,32.34
        Ardahan,41.11,42.70
        Igdir,39.92,44.05
        Yalova,40.65,29.27
        Karabuk,41.20,32.62
        Kilis,36.72,37.12
        Osmaniye,37.07,36.25
        Duzce,40.84,31.16
    """.trimIndent())
    add("Saudi Arabia", """
        Mecca,21.39,39.86
        Medina,24.47,39.61
        Riyadh,24.71,46.68
    """.trimIndent())
    add("Germany", """
        Berlin,52.52,13.40
        Cologne,50.94,6.96
        Munich,48.14,11.58
        Frankfurt,50.11,8.68
    """.trimIndent())
    add("France", """
        Paris,48.86,2.35
        Lyon,45.76,4.84
    """.trimIndent())
    add("Uzbekistan", """
        Tashkent,41.30,69.24
        Samarkand,39.65,66.96
    """.trimIndent())
    add("Kyrgyzstan", """
        Bishkek,42.87,74.59
        Osh,40.53,72.80
    """.trimIndent())
    add("Turkmenistan", """
        Ashgabat,37.96,58.33
    """.trimIndent())
    add("United Kingdom", """
        London,51.51,-0.13
    """.trimIndent())
    add("United States", """
        New York,40.71,-74.01
    """.trimIndent())
    add("Egypt", """
        Cairo,30.04,31.24
    """.trimIndent())
}

private fun String.toAsciiCityName(): String = this
    .replace("İ", "I").replace("ı", "i")
    .replace("Ğ", "G").replace("ğ", "g")
    .replace("Ü", "U").replace("ü", "u")
    .replace("Ş", "S").replace("ş", "s")
    .replace("Ö", "O").replace("ö", "o")
    .replace("Ç", "C").replace("ç", "c")

private val countryDisplayNames = mapOf(
    "Turkey" to "Türkiye",
    "Saudi Arabia" to "Suudi Arabistan",
    "Germany" to "Almanya",
    "France" to "Fransa",
    "Uzbekistan" to "Özbekistan",
    "Kyrgyzstan" to "Kırgızistan",
    "Turkmenistan" to "Türkmenistan",
    "United Kingdom" to "Birleşik Krallık",
    "United States" to "ABD",
    "Egypt" to "Mısır",
)

private val turkishProvinces = listOf(
    "Adana", "Adıyaman", "Afyonkarahisar", "Ağrı", "Amasya", "Ankara", "Antalya", "Artvin",
    "Aydın", "Balıkesir", "Bilecik", "Bingöl", "Bitlis", "Bolu", "Burdur", "Bursa",
    "Çanakkale", "Çankırı", "Çorum", "Denizli", "Diyarbakır", "Edirne", "Elazığ", "Erzincan",
    "Erzurum", "Eskişehir", "Gaziantep", "Giresun", "Gümüşhane", "Hakkari", "Hatay", "Isparta",
    "Mersin", "İstanbul", "İzmir", "Kars", "Kastamonu", "Kayseri", "Kırklareli", "Kırşehir",
    "Kocaeli", "Konya", "Kütahya", "Malatya", "Manisa", "Kahramanmaraş", "Mardin", "Muğla",
    "Muş", "Nevşehir", "Niğde", "Ordu", "Rize", "Sakarya", "Samsun", "Siirt",
    "Sinop", "Sivas", "Tekirdağ", "Tokat", "Trabzon", "Tunceli", "Şanlıurfa", "Uşak",
    "Van", "Yozgat", "Zonguldak", "Aksaray", "Bayburt", "Karaman", "Kırıkkale", "Batman",
    "Şırnak", "Bartın", "Ardahan", "Iğdır", "Yalova", "Karabük", "Kilis", "Osmaniye", "Düzce",
)

object PrayerLocations {
    val all: List<PrayerLocation> = buildList {
        turkishProvinces.forEach { add(PrayerLocation(city = it.toAsciiCityName(), country = "Turkey", displayCity = it)) }
        add(PrayerLocation("Mecca", "Saudi Arabia"))
        add(PrayerLocation("Medina", "Saudi Arabia"))
        add(PrayerLocation("Riyadh", "Saudi Arabia"))
        add(PrayerLocation("Berlin", "Germany"))
        add(PrayerLocation("Cologne", "Germany"))
        add(PrayerLocation("Munich", "Germany"))
        add(PrayerLocation("Frankfurt", "Germany"))
        add(PrayerLocation("Paris", "France"))
        add(PrayerLocation("Lyon", "France"))
        add(PrayerLocation("Tashkent", "Uzbekistan"))
        add(PrayerLocation("Samarkand", "Uzbekistan"))
        add(PrayerLocation("Bishkek", "Kyrgyzstan"))
        add(PrayerLocation("Osh", "Kyrgyzstan"))
        add(PrayerLocation("Ashgabat", "Turkmenistan"))
        add(PrayerLocation("London", "United Kingdom"))
        add(PrayerLocation("New York", "United States"))
        add(PrayerLocation("Cairo", "Egypt"))
    }

    val default = PrayerLocation(city = "Istanbul", country = "Turkey", displayCity = "İstanbul")
}
