package org.ferdidrgn.hudaquran.data.remote

import io.ktor.utils.io.errors.IOException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.SerializationException
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertSame
import kotlin.test.assertTrue

class NetworkRetryTest {
    @Test fun transientFailureRetriesOnceAndReturnsTheResult() = runBlocking {
        var calls = 0
        val pauses = mutableListOf<Long>()
        val result = retryOnceWithDelay(pause = { pauses += it }) {
            calls++
            if (calls == 1) throw IOException("Disconnected")
            "loaded"
        }
        assertEquals("loaded", result)
        assertEquals(2, calls)
        assertEquals(listOf(600L), pauses)
    }

    @Test fun permanentFailuresAreNotRetried() = runBlocking {
        for (failure in listOf(IllegalArgumentException("Invalid chapter"), SerializationException("Invalid JSON"))) {
            var calls = 0
            val actual = assertFailsWith<Exception> {
                retryOnceWithDelay(pause = { error("Unexpected retry") }) { calls++; throw failure }
            }
            assertSame(failure, actual)
            assertEquals(1, calls)
            assertNull(retryDelayMillis(failure))
        }
    }

    @Test fun cancellationDoesNotRetry() = runBlocking {
        var calls = 0
        val cancellation = CancellationException("Screen closed")
        val actual = assertFailsWith<CancellationException> {
            retryOnceWithDelay(pause = { error("Unexpected pause") }) { calls++; throw cancellation }
        }
        assertSame(cancellation, actual)
        assertEquals(1, calls)
    }

    @Test fun cancellationDuringBackoffDoesNotStartSecondRequest() = runBlocking {
        var calls = 0
        assertFailsWith<CancellationException> {
            retryOnceWithDelay(pause = { throw CancellationException("Screen closed") }) {
                calls++; throw IOException("Disconnected")
            }
        }
        assertEquals(1, calls)
    }

    @Test fun secondFailurePropagatesWithoutAThirdRequest() = runBlocking {
        var calls = 0
        val failure = IOException("Still offline")
        val actual = assertFailsWith<IOException> {
            retryOnceWithDelay(pause = {}) { calls++; throw failure }
        }
        assertSame(failure, actual)
        assertEquals(2, calls)
    }

    @Test fun serverRequestedBackoffIsRespectedOrDeferredToUserRetry() {
        assertEquals(600L, retryAfterDelayMillis(null))
        assertEquals(600L, retryAfterDelayMillis("0"))
        assertEquals(5_000L, retryAfterDelayMillis("5"))
        assertEquals(30_000L, retryAfterDelayMillis("30"))
        assertNull(retryAfterDelayMillis("31"))
        assertNull(retryAfterDelayMillis("-1"))
        assertNull(retryAfterDelayMillis("Wed, 09 Dec 2026 12:00:00 GMT"))
        assertNull(retryAfterDelayMillis("99999999999999999999"))
    }

    @Test fun httpStatusPolicyExcludesAuthenticationAndMissingResources() {
        listOf(408, 429, 500, 502, 503, 504).forEach { assertTrue(isRetryableHttpStatus(it)) }
        listOf(200, 301, 400, 401, 403, 404, 422).forEach { assertFalse(isRetryableHttpStatus(it)) }
    }
}
