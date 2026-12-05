package org.ferdidrgn.hudaquran.data.remote

import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.parameter
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import org.ferdidrgn.hudaquran.domain.model.FoodProduct

class OpenFoodFactsApi(private val client: io.ktor.client.HttpClient = QuranHttpClient.client) {
    suspend fun byBarcode(barcode: String): FoodProduct? {
        val normalized = barcode.filter(Char::isDigit)
        require(normalized.length in 8..14) { "Barkod 8–14 rakam olmalı." }
        val response: OpenFoodFactsResponse = client.get("https://world.openfoodfacts.org/api/v3/product/$normalized") {
            header("User-Agent", "HudaQuran/1.0 (+https://hudaquran.web.app)")
            parameter("fields", "code,product_name,brands,ingredients_text,labels_tags")
            parameter("lc", "tr")
            parameter("cc", "tr")
        }.body()
        val item = response.product ?: return null
        return FoodProduct(
            barcode = item.code ?: normalized,
            name = item.name?.takeIf(String::isNotBlank) ?: "Ürün adı belirtilmemiş",
            brands = item.brands?.takeIf(String::isNotBlank),
            ingredients = item.ingredients?.takeIf(String::isNotBlank),
            labels = item.labels.orEmpty(),
            sourceUrl = "https://world.openfoodfacts.org/product/$normalized",
        )
    }
}

@Serializable
private data class OpenFoodFactsResponse(val product: OpenFoodFactsProduct? = null)

@Serializable
private data class OpenFoodFactsProduct(
    val code: String? = null,
    @SerialName("product_name") val name: String? = null,
    val brands: String? = null,
    @SerialName("ingredients_text") val ingredients: String? = null,
    @SerialName("labels_tags") val labels: List<String>? = null,
)
