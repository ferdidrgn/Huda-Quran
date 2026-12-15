package org.ferdidrgn.hudaquran.automotive

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.ScrollView
import android.widget.TextView
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import org.ferdidrgn.hudaquran.audio.offline.deleteOfflineRecitation
import org.ferdidrgn.hudaquran.audio.offline.downloadOfflineRecitation
import org.ferdidrgn.hudaquran.audio.offline.listOfflineRecitations
import org.ferdidrgn.hudaquran.di.AppContainer

/**
 * Android Automotive OS launches this preferences activity only while parked.
 * The driving media screen remains dedicated to audio controls.
 */
class AutomotiveAudioSettingsActivity : Activity() {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private lateinit var status: TextView
    private lateinit var download: Button
    private lateinit var delete: Button
    private lateinit var progress: ProgressBar
    private var busy = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val pad = (24 * resources.displayMetrics.density).toInt()
        val gap = (12 * resources.displayMetrics.density).toInt()
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(pad, pad, pad, pad)
            gravity = Gravity.CENTER_HORIZONTAL
        }
        Button(this).apply {
            text = getString(R.string.offline_audio_back)
            setOnClickListener { finish() }
            layout.addView(this)
        }
        fun label(text: String, title: Boolean = false): TextView = TextView(this).apply {
            this.text = text
            textSize = if (title) 24f else 18f
            setPadding(0, 0, 0, gap)
            layout.addView(this)
        }
        label(getString(R.string.offline_audio_settings_title), title = true).apply {
            isAccessibilityHeading = true
        }
        label(getString(R.string.offline_audio_settings_intro))
        label(getString(R.string.offline_audio_source))
        status = label("").apply {
            accessibilityLiveRegion = View.ACCESSIBILITY_LIVE_REGION_POLITE
        }
        progress = ProgressBar(this).apply {
            visibility = View.GONE
            isIndeterminate = true
            contentDescription = getString(R.string.offline_audio_downloading)
            layout.addView(this)
        }
        download = Button(this).apply {
            text = getString(R.string.offline_audio_download)
            setOnClickListener { downloadFile() }
            layout.addView(this)
        }
        delete = Button(this).apply {
            text = getString(R.string.offline_audio_delete)
            setOnClickListener {
                val file = listOfflineRecitations().firstOrNull { it.id == FATIHA_ID }
                if (file != null && AppContainer.audioPlayer.state.value.currentUrl == file.playbackUri) {
                    AppContainer.playbackManager.stop()
                }
                val removed = deleteOfflineRecitation(FATIHA_ID)
                updateState(if (removed) R.string.offline_audio_deleted else R.string.offline_audio_delete_error)
            }
            layout.addView(this)
        }
        Button(this).apply {
            text = getString(R.string.offline_audio_source_terms)
            setOnClickListener {
                startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://alquran.cloud/terms-and-conditions")))
            }
            layout.addView(this)
        }
        setContentView(ScrollView(this).apply { addView(layout) })
        updateState()
    }

    private fun downloadFile() {
        if (busy) return
        busy = true
        updateState(R.string.offline_audio_downloading)
        scope.launch {
            try {
                downloadOfflineRecitation(
                    FATIHA_ID,
                    "Fâtiha sûresi",
                    "Mişari Raşid el-Afasi",
                    FATIHA_URL,
                )
                updateState()
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                updateState(R.string.offline_audio_error)
            } finally {
                busy = false
                updateControls()
            }
        }
    }

    private fun updateState(message: Int? = null) {
        val file = listOfflineRecitations().firstOrNull { it.id == FATIHA_ID }
        status.text = message?.let { getString(it) } ?: file?.let {
            getString(R.string.offline_audio_ready, (it.sizeBytes / 1024L).toInt())
        } ?: getString(R.string.offline_audio_missing)
        updateControls()
    }

    private fun updateControls() {
        val available = listOfflineRecitations().any { it.id == FATIHA_ID }
        progress.visibility = if (busy) View.VISIBLE else View.GONE
        download.isEnabled = !busy && !available
        delete.isEnabled = !busy && available
    }

    override fun onDestroy() {
        scope.cancel()
        super.onDestroy()
    }

    private companion object {
        const val FATIHA_ID = "fatiha-alafasy"
        const val FATIHA_URL = "https://cdn.islamic.network/quran/audio-surah/128/ar.alafasy/1.mp3"
    }
}
