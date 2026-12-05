package org.ferdidrgn.hudaquran.domain.model

data class GeoPoint(val latitude: Double, val longitude: Double)

data class NearbyMosque(
    val id: String,
    val name: String,
    val point: GeoPoint,
    val distanceMeters: Int,
    val address: String?,
    val openingHours: String? = null,
    val serviceTimes: String? = null,
    val wheelchair: String? = null,
)

fun distanceMeters(from: GeoPoint, to: GeoPoint): Int {
    val earthRadiusMeters = 6_371_000.0
    val lat1 = from.latitude * kotlin.math.PI / 180.0
    val lat2 = to.latitude * kotlin.math.PI / 180.0
    val deltaLat = (to.latitude - from.latitude) * kotlin.math.PI / 180.0
    val deltaLon = (to.longitude - from.longitude) * kotlin.math.PI / 180.0
    val a = kotlin.math.sin(deltaLat / 2) * kotlin.math.sin(deltaLat / 2) +
        kotlin.math.cos(lat1) * kotlin.math.cos(lat2) *
        kotlin.math.sin(deltaLon / 2) * kotlin.math.sin(deltaLon / 2)
    return (earthRadiusMeters * 2 * kotlin.math.atan2(kotlin.math.sqrt(a), kotlin.math.sqrt(1 - a))).toInt()
}
