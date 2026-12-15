package org.ferdidrgn.hudaquran.data.remote

import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.client.statement.bodyAsText
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonPrimitive

/** An optional comparison source. Its metadata does not assert rights over each translation. */
data class FawazEdition(
    val id: String,
    val author: String,
    val language: String,
    val originalSource: String,
    val direction: String,
) {
    val attribution: String get() = "$author · $language · Fawaz Quran API"
    val sourceUrl: String get() = "https://github.com/fawazahmed0/quran-api/blob/1/editions/$id.json"
}

class FawazQuranApi(private val client: HttpClient = QuranHttpClient.client) {
    companion object {
        const val CATALOG_URL = "https://cdn.jsdelivr.net/gh/fawazahmed0/quran-api@1/editions.json"
        const val REPOSITORY_URL = "https://github.com/fawazahmed0/quran-api"
        private const val BASE_URL = "https://cdn.jsdelivr.net/gh/fawazahmed0/quran-api@1/editions"
        internal val VALID_ID = Regex("^[a-z0-9]+(?:-[a-z0-9]+)*$")
    }

    suspend fun editions(): List<FawazEdition> {
        return parseFawazEditionCatalog(client.get(CATALOG_URL).bodyAsText())
    }

    /** Rejects missing or reordered verses so a comparison never appears beneath the wrong ayah. */
    suspend fun chapter(edition: FawazEdition, chapter: Int, expectedVerseCount: Int): Map<Int, String> {
        require(VALID_ID.matches(edition.id) && chapter in 1..114 && expectedVerseCount in 1..286)
        val minifiedUrl = "$BASE_URL/${edition.id}/$chapter.min.json"
        val regularUrl = "$BASE_URL/${edition.id}/$chapter.json"
        return try {
            parseFawazChapter(fetchChapter(minifiedUrl), chapter, expectedVerseCount)
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            parseFawazChapter(fetchChapter(regularUrl), chapter, expectedVerseCount)
        }
    }

    private suspend fun fetchChapter(url: String): String = client.get(url).bodyAsText()
}

internal fun parseFawazEditionCatalog(body: String): List<FawazEdition> {
    val payload = Json.parseToJsonElement(body) as? JsonObject
        ?: error("Translation catalog is not an object")
    return payload.values.mapNotNull { raw ->
        val item = raw as? JsonObject ?: return@mapNotNull null
        val id = item.string("name") ?: return@mapNotNull null
        if (!FawazQuranApi.VALID_ID.matches(id) || Regex("-la(?:d?\\d*)?$").containsMatchIn(id)) return@mapNotNull null
        val author = item.string("author") ?: return@mapNotNull null
        val language = item.string("language") ?: return@mapNotNull null
        FawazEdition(
            id = id,
            author = author,
            language = language,
            originalSource = item.string("source").orEmpty(),
            direction = if (item.string("direction") == "rtl") "rtl" else "ltr",
        )
    }.distinctBy(FawazEdition::id).sortedWith(compareBy({ it.language }, { it.author }))
}

internal fun parseFawazChapter(body: String, chapter: Int, expectedVerseCount: Int): Map<Int, String> {
    val root = Json.parseToJsonElement(body) as? JsonObject ?: error("Translation chapter is not an object")
    val rows = root["chapter"] as? JsonArray ?: error("Translation chapter is missing")
    val verses = rows.mapIndexed { index, raw ->
        val item = raw as? JsonObject ?: error("Invalid translation verse")
        val sourceChapter = item["chapter"]?.jsonPrimitive?.intOrNull
        val verse = item["verse"]?.jsonPrimitive?.intOrNull
        val text = item.string("text")
        check(sourceChapter == chapter && verse == index + 1 && text != null) {
            "Translation verse does not match chapter"
        }
        (index + 1) to text
    }.toMap()
    check(rows.size == expectedVerseCount) { "Incomplete translation chapter" }
    return verses
}

private fun JsonObject.string(key: String): String? =
    this[key]?.jsonPrimitive?.contentOrNull?.trim()?.takeIf(String::isNotBlank)
