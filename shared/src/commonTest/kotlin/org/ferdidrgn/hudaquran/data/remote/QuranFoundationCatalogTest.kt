package org.ferdidrgn.hudaquran.data.remote

import io.ktor.client.HttpClient
import io.ktor.client.engine.HttpClientEngineBase
import io.ktor.client.engine.HttpClientEngineConfig
import io.ktor.client.request.HttpRequestData
import io.ktor.client.request.HttpResponseData
import io.ktor.http.HttpStatusCode
import io.ktor.http.HttpProtocolVersion
import io.ktor.utils.io.InternalAPI
import io.ktor.util.date.GMTDate
import io.ktor.utils.io.ByteReadChannel
import kotlinx.coroutines.Job
import kotlinx.coroutines.Dispatchers
import kotlin.coroutines.Continuation
import kotlin.coroutines.CoroutineContext
import kotlin.coroutines.startCoroutine
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.http.HttpHeaders
import io.ktor.http.headersOf
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.jsonArray
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull

class QuranFoundationCatalogTest {
    private val catalogue = """{"recitations":[{"id":7,"reciter_name":"Mishary Rashid Alafasy"}]}"""

    @Test fun recitationCatalogueUsesTheConfiguredProxy() = runImmediateFixture {
        withFixture({ request ->
            assertEquals("proxy.invalid", request.url.host)
            assertEquals("/api/qf/content/api/v4/resources/recitations", request.url.encodedPath)
            assertEquals("tr", request.url.parameters["language"])
            assertNull(request.headers[HttpHeaders.Authorization])
            assertNull(request.headers["x-auth-token"])
            catalogue
        }) { api ->
            assertEquals(1, api.recitations("tr")["recitations"]!!.jsonArray.size)
        }
    }

    @Test fun ayahAudioUsesRecitationIdOnVerseEndpoint() = runImmediateFixture {
        withFixture({ request ->
            assertEquals("/api/qf/content/api/v4/verses/by_chapter/1", request.url.encodedPath)
            assertEquals("7", request.url.parameters["audio"])
            assertEquals("2", request.url.parameters["page"])
            assertEquals("50", request.url.parameters["per_page"])
            """{"verses":[{"verse_key":"1:1","audio":{"url":"https://audio.example/1.mp3"}}]}"""
        }) { api ->
            assertEquals(1, api.verses(chapter = 1, page = 2, audioRecitationId = 7)["verses"]!!.jsonArray.size)
        }
    }

    @Test fun chapterReciterIdsUseASeparateCatalogueAndAudioRoute() = runImmediateFixture {
        var requests = 0
        withFixture({ request ->
            requests++
            when (requests) {
                1 -> {
                    assertEquals("/api/qf/content/api/v4/resources/chapter_reciters", request.url.encodedPath)
                    """{"reciters":[{"id":7,"name":"Chapter reciter"}]}"""
                }
                else -> {
                    assertEquals("/api/qf/content/api/v4/chapter_recitations/7/1", request.url.encodedPath)
                    assertNull(request.url.parameters["audio"])
                    """{"audio_file":{"audio_url":"https://audio.example/chapter.mp3"}}"""
                }
            }
        }) { api ->
            api.chapterReciters()
            api.chapterAudio(7, 1)
            assertEquals(2, requests)
        }
    }

    @Test fun invalidChapterIsRejectedBeforeRequest() = runImmediateFixture {
        withFixture({ error("No network request allowed") }) { api ->
            assertFailsWith<IllegalArgumentException> { api.verses(chapter = 115, audioRecitationId = 7) }
            assertFailsWith<IllegalArgumentException> { api.chapterAudio(7, 0) }
        }
    }

    private suspend fun withFixture(response: (HttpRequestData) -> String, block: suspend (QuranFoundationApi) -> Unit) {
        val client = HttpClient(FixtureEngine(response)) { install(ContentNegotiation) { json() } }
        try { block(QuranFoundationApi(QuranFoundationProxyConfig("https://proxy.invalid/api/qf"), client)) }
        finally { client.close() }
    }
}

/** Preloaded response body and Unconfined execution: no scheduler or network dependency. */
private class FixtureEngine(private val response: (HttpRequestData) -> String) : HttpClientEngineBase("catalogue-fixture") {
    override val config = HttpClientEngineConfig()
    override val dispatcher = Dispatchers.Unconfined

    @OptIn(InternalAPI::class)
    override suspend fun execute(data: HttpRequestData): HttpResponseData = HttpResponseData(
        HttpStatusCode.OK,
        GMTDate(),
        headersOf(HttpHeaders.ContentType, "application/json"),
        HttpProtocolVersion.HTTP_1_1,
        ByteReadChannel(response(data)),
        kotlin.coroutines.coroutineContext + Job(),
    )
}

/** Fail if an allegedly immediate fixture unexpectedly starts asynchronous work. */
private fun runImmediateFixture(block: suspend () -> Unit) {
    var completed = false
    var failure: Throwable? = null
    block.startCoroutine(object : Continuation<Unit> {
        override val context: CoroutineContext = Dispatchers.Unconfined
        override fun resumeWith(result: Result<Unit>) {
            failure = result.exceptionOrNull()
            completed = true
        }
    })
    check(completed) { "Fixture suspended; it must use preloaded data without asynchronous work" }
    failure?.let { throw it }
}
