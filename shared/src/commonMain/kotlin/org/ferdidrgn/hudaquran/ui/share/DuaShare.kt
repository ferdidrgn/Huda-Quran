package org.ferdidrgn.hudaquran.ui.share

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import kotlinx.coroutines.launch
import org.ferdidrgn.hudaquran.domain.model.DuaContent
import org.ferdidrgn.hudaquran.util.encodePng
import org.ferdidrgn.hudaquran.util.shareImage
import org.ferdidrgn.hudaquran.util.shareText
import org.ferdidrgn.hudaquran.ui.theme.LocalArabicFontFamily

data class DuaShareData(val content: DuaContent) {
    val link: String get() = "https://$SHARE_SITE_HOST/dua?dua=${content.dua.id}&src=dua_card"
    val appLink: String get() = "hudaquran:/dua?dua=${content.dua.id}&src=dua_card"
}

fun duaShareMessage(data: DuaShareData): String = buildString {
    append(data.content.dua.title)
    append("\n\n")
    append(data.content.dua.arabic)
    append("\n\n")
    append(data.content.dua.transliteration)
    append("\n\n")
    append(data.content.dua.meaning)
    append("\n\nKaynak: ")
    append(data.content.source)
    append("\n\nWeb bağlantısı:\n")
    append(data.link)
    append("\nUygulamada aç:\n")
    append(data.appLink)
}

@Suppress("DEPRECATION")
@Composable
fun DuaShareSheet(data: DuaShareData, onDismiss: () -> Unit) {
    val layer = rememberGraphicsLayer()
    val scope = rememberCoroutineScope()
    val clipboard = LocalClipboardManager.current
    val strings = org.ferdidrgn.hudaquran.ui.localization.LocalStrings.current
    val message = remember(data) { duaShareMessage(data) }
    var busy by remember { mutableStateOf(false) }
    var status by remember { mutableStateOf<String?>(null) }
    var options by remember { mutableStateOf(ShareCardOptions()) }

    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(
            modifier = Modifier.padding(16.dp).fillMaxWidth(),
            shape = MaterialTheme.shapes.extraLarge,
            color = MaterialTheme.colorScheme.surface,
        ) {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text("Dua paylaş", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                ShareCardOptionsPicker(options = options, onChange = { options = it })
                DuaPostcard(data, layer, options, Modifier.fillMaxWidth())
                Button(
                    onClick = {
                        if (!busy) {
                            busy = true
                            scope.launch {
                                val png = runCatching { layer.toImageBitmap().encodePng() }.getOrNull()
                                busy = false
                                if (png == null || png.isEmpty()) status = strings.shareImageFailed
                                else shareImage(
                                    png,
                                    message,
                                    shareCardFileName("huda-dua", data.content.dua.id, options.format),
                                )
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                ) {
                    if (busy) CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp, color = MaterialTheme.colorScheme.onPrimary)
                    else Icon(Icons.Outlined.Image, null, Modifier.size(18.dp))
                    Spacer(Modifier.size(8.dp)); Text("Görsel olarak paylaş")
                }
                OutlinedButton(onClick = { shareText(message) }, Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
                    Icon(Icons.Outlined.Share, null, Modifier.size(18.dp)); Spacer(Modifier.size(6.dp)); Text("Metin ve bağlantı olarak paylaş")
                }
                OutlinedButton(onClick = { clipboard.setText(AnnotatedString(data.link)); status = strings.shareLinkCopied }, Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
                    Icon(Icons.Outlined.ContentCopy, null, Modifier.size(18.dp)); Spacer(Modifier.size(6.dp)); Text("Bağlantıyı kopyala")
                }
                Text(shareCardLinkForDisplay(data.link), style = MaterialTheme.typography.labelSmall.copy(textDirection = TextDirection.Ltr), color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center, maxLines = 2, overflow = TextOverflow.Ellipsis, modifier = Modifier.fillMaxWidth())
                status?.let { Text(it, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth().semantics { liveRegion = LiveRegionMode.Polite }) }
                OutlinedButton(onClick = onDismiss, Modifier.fillMaxWidth().heightIn(min = 44.dp)) { Text(strings.cdClose) }
            }
        }
    }
}

@Composable
private fun DuaPostcard(data: DuaShareData, layer: GraphicsLayer, options: ShareCardOptions, modifier: Modifier) {
    ShareCardPreviewFrame(captureLayer = layer, options = options, modifier = modifier) {
        val colors = shareCardColors(options.theme)
        val layout = shareCardLayoutSpec(options.format)
        val dua = data.content.dua
        Box(Modifier.fillMaxSize().background(colors.background).padding(horizontal = layout.horizontalPaddingDp.dp, vertical = layout.verticalPaddingDp.dp)) {
            Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceBetween, horizontalAlignment = Alignment.CenterHorizontally) {
                if (options.showBrand) Text("HUDA QURAN · DUA", style = MaterialTheme.typography.labelLarge, color = colors.accent, fontWeight = FontWeight.Bold)
                BoxWithConstraints(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                    val fit = rememberDuaCardFit(
                        title = dua.title,
                        arabic = if (options.showArabic) dua.arabic else "",
                        transliteration = if (options.showTranslation) dua.transliteration else "",
                        meaning = if (options.showTranslation) dua.meaning else "",
                        widthDp = maxWidth.value,
                        heightDp = maxHeight.value,
                        fontScale = options.fontScale,
                    )
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                        Text(dua.title, style = fit.title.copy(color = colors.accent), fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                        if (fit.fits) {
                            if (options.showArabic && dua.arabic.isNotBlank()) {
                                Spacer(Modifier.size(12.dp))
                                Text(dua.arabic, style = fit.arabic.copy(color = colors.text), textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                            }
                            if (options.showTranslation) {
                                Spacer(Modifier.size(10.dp))
                                Text(dua.transliteration, style = fit.translation.copy(color = colors.secondaryText), textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                                Spacer(Modifier.size(8.dp))
                                Text(dua.meaning, style = fit.translation.copy(color = colors.text), textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                            }
                        } else {
                            Spacer(Modifier.size(12.dp))
                            Text(
                                "Duanın tam metni bu görsele sığmıyor. Arapça metin ve anlamı metin paylaşımında veya bağlantıda okuyabilirsin.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.secondaryText,
                                textAlign = TextAlign.Center,
                            )
                        }
                    }
                }
                if (options.showSource) Text("Kaynak: ${data.content.source}", style = MaterialTheme.typography.labelSmall, color = colors.secondaryText, textAlign = TextAlign.Center, maxLines = 2, overflow = TextOverflow.Ellipsis)
                if (options.showLink) ShareCardLinkBlock("Web bağlantısı", data.link, colors, modifier = Modifier.padding(top = layout.footerGapDp.dp), maxLines = layout.linkMaxLines)
            }
        }
    }
}

private data class DuaCardFit(
    val title: TextStyle,
    val arabic: TextStyle,
    val translation: TextStyle,
    val fits: Boolean,
)

@Composable
private fun rememberDuaCardFit(
    title: String,
    arabic: String,
    transliteration: String,
    meaning: String,
    widthDp: Float,
    heightDp: Float,
    fontScale: Float,
): DuaCardFit {
    val measurer = rememberTextMeasurer()
    val density = LocalDensity.current
    val arabicFont = LocalArabicFontFamily.current
    val constraints = Constraints(maxWidth = (widthDp * density.density).toInt().coerceAtLeast(1))
    val budgetPx = heightDp * density.density * 0.94f
    val candidates = listOf(1f, 0.9f, 0.8f, 0.7f, 0.6f, 0.5f)
    for (scale in candidates) {
        val titleSize = 20f * fontScale * scale
        val arabicSize = 25f * fontScale * scale
        val translationSize = 16f * fontScale * scale
        val titleStyle = TextStyle(fontSize = titleSize.sp, lineHeight = (titleSize * 1.25f).sp)
        val arabicStyle = TextStyle(
            fontFamily = arabicFont,
            fontSize = arabicSize.sp,
            lineHeight = (arabicSize * 1.6f).sp,
            textDirection = TextDirection.Rtl,
        )
        val translationStyle = TextStyle(
            fontSize = translationSize.sp,
            lineHeight = (translationSize * 1.35f).sp,
            textDirection = TextDirection.ContentOrLtr,
        )
        val texts = listOf(
            title to titleStyle,
            arabic to arabicStyle,
            transliteration to translationStyle,
            meaning to translationStyle,
        ).filter { it.first.isNotBlank() }
        val textHeight = texts.sumOf { (value, style) ->
            measurer.measure(value, style = style, constraints = constraints).size.height
        }
        val gapHeight = (texts.size - 1).coerceAtLeast(0) * 12f * density.density
        if (textHeight + gapHeight <= budgetPx) {
            return DuaCardFit(titleStyle, arabicStyle, translationStyle, true)
        }
    }
    val fallbackTitle = TextStyle(fontSize = 18.sp, lineHeight = 23.sp)
    return DuaCardFit(fallbackTitle, TextStyle.Default, TextStyle.Default, false)
}
