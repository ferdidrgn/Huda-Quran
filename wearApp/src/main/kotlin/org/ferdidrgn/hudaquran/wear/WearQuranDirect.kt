package org.ferdidrgn.hudaquran.wear

import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.util.Locale

/** Used when the phone does not answer: the same JSON shape, read straight from alquran.cloud. */
internal object WearQuranDirect {
    private const val API = "https://api.alquran.cloud/v1"
    private const val PAGE_SIZE = 4

    private fun get(path: String): Any {
        val connection = URL(API + path).openConnection() as HttpURLConnection
        connection.connectTimeout = 10_000
        connection.readTimeout = 20_000
        return try {
            JSONObject(connection.inputStream.bufferedReader().use { it.readText() }).get("data")
        } finally {
            connection.disconnect()
        }
    }

    private fun JSONArray.objects() = (0 until length()).map { getJSONObject(it) }

    private fun ayahs(kind: String, number: Int, edition: String): List<JSONObject> {
        val data = get("/$kind/$number/$edition") as JSONObject
        return data.getJSONArray("ayahs").objects().onEach { if (!it.has("surah")) it.put("surah", data) }
    }

    fun catalog(): JSONObject {
        val surahs = JSONArray()
        (get("/surah") as JSONArray).objects().forEach {
            surahs.put(JSONObject().put("number", it.getInt("number")).put("name", it.getString("name"))
                .put("englishName", it.getString("englishName")).put("ayahCount", it.getInt("numberOfAyahs")))
        }
        val reciters = JSONArray()
        (get("/edition?format=audio&language=ar&type=versebyverse") as JSONArray).objects().forEach {
            reciters.put(JSONObject().put("id", it.getString("identifier")).put("name", it.getString("englishName")))
        }
        return JSONObject().put("ok", true).put("surahs", surahs).put("reciters", reciters)
    }

    fun page(kind: String, number: Int, offset: Int, juzTitle: String): JSONObject {
        val translation = if (Locale.getDefault().language == "tr") "tr.diyanet" else "en.sahih"
        val arabic = ayahs(kind, number, "quran-uthmani")
        val meaning = ayahs(kind, number, translation)
        val page = JSONArray()
        arabic.indices.drop(offset).take(PAGE_SIZE).forEach { index ->
            val surah = arabic[index].getJSONObject("surah")
            page.put(JSONObject().put("surah", surah.getInt("number")).put("surahName", surah.getString("englishName"))
                .put("number", arabic[index].getInt("numberInSurah")).put("arabic", arabic[index].getString("text"))
                .put("translation", meaning[index].getString("text")))
        }
        val title = if (kind == "juz") juzTitle else "$number. " + arabic.first().getJSONObject("surah").getString("englishName")
        return JSONObject().put("ok", true).put("kind", kind).put("number", number).put("title", title)
            .put("offset", offset).put("total", arabic.size).put("ayahs", page)
    }

    fun audioUrls(kind: String, number: Int, reciterId: String): ArrayList<String> =
        ArrayList(ayahs(kind, number, reciterId).map { it.getString("audio") })
}
