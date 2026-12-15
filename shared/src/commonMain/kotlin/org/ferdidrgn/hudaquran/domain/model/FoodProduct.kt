package org.ferdidrgn.hudaquran.domain.model

data class FoodProduct(
    val barcode: String,
    val name: String,
    val brands: String?,
    val ingredients: String?,
    val labels: List<String>,
    val sourceUrl: String,
)

fun FoodProduct.hasNonHalalLabel(): Boolean {
    val normalized = labels.map { it.lowercase().substringAfter(':') }
    return normalized.any { it.contains("non-halal") || it.contains("not-halal") || it.contains("haram") }
}

fun FoodProduct.hasHalalLabel(): Boolean {
    val normalized = labels.map { it.lowercase().substringAfter(':') }
    if (hasNonHalalLabel()) return false
    return normalized.any { it == "halal" || it.startsWith("halal-") || it == "helal" || it.startsWith("helal-") }
}
