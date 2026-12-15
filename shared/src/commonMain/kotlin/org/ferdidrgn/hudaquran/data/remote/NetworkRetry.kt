package org.ferdidrgn.hudaquran.data.remote

import io.ktor.client.plugins.HttpRequestTimeoutException
import io.ktor.client.plugins.ResponseException
import io.ktor.http.HttpHeaders
import io.ktor.utils.io.errors.IOException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay

/** Retry one transient read failure; configuration, credentials and malformed payloads fail once. */
suspend fun <T> retryOnce(block: suspend () -> T): T =
    retryOnceWithDelay(pause = { delay(it) }, block = block)

internal fun isRetryableHttpStatus(status: Int): Boolean =
    status == 408 || status == 429 || status in 500..599

/** Null means retrying cannot help, or the server asks us to wait beyond this foreground budget. */
internal fun retryDelayMillis(error: Exception): Long? = when (error) {
    is CancellationException -> null
    is ResponseException -> {
        if (!isRetryableHttpStatus(error.response.status.value)) null
        else {
            retryAfterDelayMillis(error.response.headers[HttpHeaders.RetryAfter])
        }
    }
    is HttpRequestTimeoutException, is IOException -> 600L
    else -> null
}

/** HTTP-date values are left to explicit user retry rather than ignoring the server's requested wait. */
internal fun retryAfterDelayMillis(value: String?): Long? =
    if (value == null) 600L
    else value.toLongOrNull()?.takeIf { it in 0L..30L }?.let { maxOf(600L, it * 1_000L) }

internal suspend fun <T> retryOnceWithDelay(
    pause: suspend (Long) -> Unit,
    block: suspend () -> T,
): T = try {
    block()
} catch (cancelled: CancellationException) {
    throw cancelled
} catch (error: Exception) {
    val waitMillis = retryDelayMillis(error) ?: throw error
    pause(waitMillis)
    block() // Deliberately outside the catch: a second failure propagates unchanged.
}
