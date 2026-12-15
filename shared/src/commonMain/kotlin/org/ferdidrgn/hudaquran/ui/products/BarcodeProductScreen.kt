package org.ferdidrgn.hudaquran.ui.products

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.clickable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import kotlinx.coroutines.CancellationException
import org.ferdidrgn.hudaquran.data.remote.OpenFoodFactsApi
import org.ferdidrgn.hudaquran.domain.model.FoodProduct
import org.ferdidrgn.hudaquran.domain.model.hasHalalLabel
import org.ferdidrgn.hudaquran.domain.model.hasNonHalalLabel
import org.ferdidrgn.hudaquran.platform.Platform
import org.ferdidrgn.hudaquran.platform.currentPlatform
import org.ferdidrgn.hudaquran.platform.isProductBarcodeScannerAvailable
import org.ferdidrgn.hudaquran.platform.scanProductBarcode
import org.ferdidrgn.hudaquran.ui.components.GlassSurface
import org.ferdidrgn.hudaquran.ui.components.PageHeader
import org.ferdidrgn.hudaquran.ui.components.screenBackground

@Composable
fun BarcodeProductScreen(modifier: Modifier = Modifier, onBack: () -> Unit) {
    var barcode by remember { mutableStateOf("") }
    var product by remember { mutableStateOf<FoodProduct?>(null) }
    var loading by remember { mutableStateOf(false) }
    var scanning by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
    val uriHandler = LocalUriHandler.current

    fun updateBarcode(value: String) {
        barcode = value.filter { it in '0'..'9' }.take(14)
        product = null
        message = null
    }

    fun lookup() {
        if (loading || scanning) return
        loading = true
        product = null
        message = null
        scope.launch {
            try {
                val found = OpenFoodFactsApi().byBarcode(barcode)
                product = found
                if (found == null) message = "Bu barkod için ürün kaydı bulunamadı."
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                message = "Ürün bilgisi şu an alınamadı. Bağlantını kontrol edip biraz sonra yeniden dene."
            } finally {
                loading = false
            }
        }
    }

    Column(modifier = modifier.fillMaxSize().screenBackground().verticalScroll(rememberScrollState())) {
        PageHeader(title = "Barkodla Ürün Bilgisi", onBack = onBack)
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            GlassSurface(modifier = Modifier.fillMaxWidth()) {
                Text("Ürün içeriğini ve veritabanındaki etiketleri incele.", style = MaterialTheme.typography.bodyMedium)
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = barcode,
                    onValueChange = ::updateBarcode,
                    enabled = !loading && !scanning,
                    label = { Text("Barkod numarası") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                if (isProductBarcodeScannerAvailable()) OutlinedButton(
                    onClick = {
                        if (!scanning) {
                            scanning = true
                            scope.launch {
                                val scanned = try {
                                    scanProductBarcode()
                                } catch (cancelled: CancellationException) {
                                    throw cancelled
                                } catch (_: Exception) {
                                    message = "Barkod tarayıcı açılamadı. Numarayı elle girebilirsin."
                                    null
                                } finally {
                                    scanning = false
                                }
                                if (scanned != null) {
                                    updateBarcode(scanned)
                                    if (barcode.length in 8..14) lookup()
                                } else if (message == null) {
                                    message = "Tarama tamamlanmadı. Barkod numarasını elle girebilirsin."
                                }
                            }
                        }
                    },
                    enabled = !scanning && !loading,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(when {
                        scanning -> "Barkod okunuyor…"
                        currentPlatform != Platform.ANDROID -> "Fotoğraftan barkod oku"
                        else -> "Barkodu tara"
                    })
                }
                Button(
                    onClick = ::lookup,
                    enabled = !loading && !scanning && barcode.length in 8..14,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    if (loading) CircularProgressIndicator(
                        modifier = Modifier.height(20.dp).semantics { contentDescription = "Ürün bilgisi alınıyor" },
                        strokeWidth = 2.dp,
                    )
                    else Text("Ürün bilgisini getir")
                }
            }

            val statusMessage = if (scanning) "Barkod okunuyor…" else message
            statusMessage?.let {
                Text(
                    it,
                    modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (scanning) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.error,
                )
            }
            product?.let { item ->
                GlassSurface(modifier = Modifier.fillMaxWidth()) {
                    Text(item.name, style = MaterialTheme.typography.titleLarge)
                    item.brands?.let { Text(it, style = MaterialTheme.typography.bodyMedium) }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        when {
                            item.hasNonHalalLabel() ->
                                "Open Food Facts kaydında 'helal değil' yönünde bir topluluk etiketi var. Bu etiket dini hüküm ya da sertifika doğrulaması değildir; ambalajı ve belgeyi ayrıca kontrol et."
                            item.hasHalalLabel() ->
                                "Open Food Facts kaydında helal etiketi var. Bu topluluk verisi bir helal sertifikası değildir."
                            else ->
                                "Helal durumu doğrulanamadı: kayıtta helal etiketi yok. Etiketin bulunmaması ürünün haram olduğunu da kanıtlamaz."
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    item.ingredients?.let {
                        Spacer(Modifier.height(8.dp))
                        Text("İçindekiler", style = MaterialTheme.typography.titleSmall)
                        Text(it, style = MaterialTheme.typography.bodySmall)
                    }
                    Spacer(Modifier.height(8.dp))
                    Text("Etiketler: ${item.labels.ifEmpty { listOf("kayıt yok") }.joinToString()}", style = MaterialTheme.typography.bodySmall)
                    Text("Barkod: ${item.barcode}", style = MaterialTheme.typography.bodySmall)
                    OutlinedButton(onClick = { runCatching { uriHandler.openUri(item.sourceUrl) } }) { Text("Open Food Facts kaydını aç") }
                    Spacer(Modifier.height(8.dp))
                    Text("Belgeyi kontrol et", style = MaterialTheme.typography.titleSmall)
                    Text(
                        "Ambalajda belge numarası varsa, belgeyi düzenleyen kuruluştan ürün adını, kapsamı ve geçerlilik tarihini kontrol et.",
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    OutlinedButton(onClick = {
                        runCatching { uriHandler.openUri("https://www.hak.gov.tr/akredite-kuruluslar") }
                    }) { Text("HAK akredite kuruluş listesi") }
                    OutlinedButton(onClick = {
                        runCatching { uriHandler.openUri("https://basvuruportal.tse.org.tr/genel/firmaarama.aspx") }
                    }) { Text("TSE firma ve belge sorgulama") }
                }
            }
            Text(
                "Barkod numarası ve sorgu Open Food Facts'e gönderilir. Ürün verisi topluluk katkısıdır (ODbL); kayıt eksik veya eski olabilir. Bu ekran dini hüküm ya da sertifika doğrulaması vermez.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(bottom = 20.dp).clickable {
                    runCatching { uriHandler.openUri("https://world.openfoodfacts.org/terms-of-use") }
                },
            )
        }
    }
}
