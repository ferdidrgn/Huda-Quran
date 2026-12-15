package org.ferdidrgn.hudaquran.data.remote

import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.parameter
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.Serializable
import kotlinx.datetime.Clock
import org.ferdidrgn.hudaquran.domain.model.GeoPoint
import org.ferdidrgn.hudaquran.domain.model.NearbyMosque
import org.ferdidrgn.hudaquran.domain.model.distanceMeters

class OpenStreetMapMosqueApi(private val client: io.ktor.client.HttpClient = QuranHttpClient.client) {
    companion object {
        private var cachePoint: GeoPoint? = null
        private var cacheRadiusMeters: Int = 0
        private var cacheUntilMillis: Long = 0L
        private var cachedMosques: List<NearbyMosque> = emptyList()
        private var lastRequestAtMillis: Long = 0L
        private val requestMutex = Mutex()
        private const val CACHE_TTL_MILLIS = 5 * 60 * 1_000L
        private const val MIN_REQUEST_INTERVAL_MILLIS = 2 * 1_000L
        private const val MAX_RESULTS = 100
        // Public Overpass servers can be busy or temporarily unavailable. Keep a second
        // global instance available so a transient outage does not make mosque search unusable.
        private val ENDPOINTS = listOf(
            "https://overpass-api.de/api/interpreter",
            "https://overpass.private.coffee/api/interpreter",
        )
    }

    suspend fun nearby(point: GeoPoint, radiusMeters: Int = 5_000): List<NearbyMosque> {
        require(point.latitude in -90.0..90.0 && point.longitude in -180.0..180.0)
        require(radiusMeters in 500..10_000)
        return requestMutex.withLock {
            var now = Clock.System.now().toEpochMilliseconds()
            if (point == cachePoint && radiusMeters == cacheRadiusMeters && now < cacheUntilMillis) {
                return@withLock cachedMosques
            }
            val waitMillis = MIN_REQUEST_INTERVAL_MILLIS - (now - lastRequestAtMillis)
            if (lastRequestAtMillis > 0L && waitMillis > 0L) kotlinx.coroutines.delay(waitMillis)
            now = Clock.System.now().toEpochMilliseconds()
            val q = """[out:json][timeout:20];
                (node["amenity"="mosque"](around:$radiusMeters,${point.latitude},${point.longitude});
                 way["amenity"="mosque"](around:$radiusMeters,${point.latitude},${point.longitude});
                 relation["amenity"="mosque"](around:$radiusMeters,${point.latitude},${point.longitude});
                 node["amenity"="place_of_worship"]["religion"="muslim"](around:$radiusMeters,${point.latitude},${point.longitude});
                 way["amenity"="place_of_worship"]["religion"="muslim"](around:$radiusMeters,${point.latitude},${point.longitude});
                 relation["amenity"="place_of_worship"]["religion"="muslim"](around:$radiusMeters,${point.latitude},${point.longitude});
                );
                out center tags;""".trimIndent()
            lastRequestAtMillis = now
            var response: OverpassResponse? = null
            var lastFailure: Exception? = null
            for (endpoint in ENDPOINTS) {
                try {
                    val candidate: OverpassResponse = client.get(endpoint) {
                        header("User-Agent", "HudaQuran/1.0 (+https://hudaquran.web.app)")
                        parameter("data", q)
                    }.body()
                    if (!candidate.remark.isNullOrBlank()) {
                        lastFailure = IllegalStateException(candidate.remark)
                        continue
                    }
                    response = candidate
                    break
                } catch (cancelled: CancellationException) {
                    throw cancelled
                } catch (failure: Exception) {
                    lastFailure = failure
                }
            }
            val result = response ?: throw IllegalStateException(
                "OpenStreetMap cami sorgusu tamamlanamadı.",
                lastFailure,
            )
            val mosques = result.elements.mapNotNull { item ->
                val lat = item.lat ?: item.center?.lat ?: return@mapNotNull null
                val lon = item.lon ?: item.center?.lon ?: return@mapNotNull null
                if (lat !in -90.0..90.0 || lon !in -180.0..180.0) return@mapNotNull null
                val destination = GeoPoint(lat, lon)
                val distance = distanceMeters(point, destination)
                if (distance > radiusMeters) return@mapNotNull null
                val tags = item.tags.orEmpty()
                val name = tags["name:tr"]?.takeIf { it.isNotBlank() }
                    ?: tags["name"]?.takeIf { it.isNotBlank() }
                    ?: "İsimsiz cami"
                val address = listOfNotNull(tags["addr:street"], tags["addr:housenumber"], tags["addr:city"])
                    .joinToString(" ").takeIf { it.isNotBlank() }
                NearbyMosque(
                    id = "${item.type}/${item.id}",
                    name = name,
                    point = destination,
                    distanceMeters = distance,
                    address = address,
                    openingHours = tags["opening_hours"]?.takeIf(String::isNotBlank),
                    serviceTimes = tags["service_times"]?.takeIf(String::isNotBlank),
                    wheelchair = tags["wheelchair"]?.takeIf { it in setOf("yes", "no", "limited") },
                )
            }.distinctBy { it.id }.sortedBy { it.distanceMeters }.take(MAX_RESULTS)
            cachePoint = point
            cacheRadiusMeters = radiusMeters
            cachedMosques = mosques
            cacheUntilMillis = now + CACHE_TTL_MILLIS
            mosques
        }
    }

}

@Serializable
private data class OverpassResponse(
    val elements: List<OverpassElement> = emptyList(),
    val remark: String? = null,
)

@Serializable
private data class OverpassElement(
    val type: String,
    val id: Long,
    val lat: Double? = null,
    val lon: Double? = null,
    val center: OverpassCenter? = null,
    val tags: Map<String, String>? = null,
)

@Serializable
private data class OverpassCenter(val lat: Double, val lon: Double)
