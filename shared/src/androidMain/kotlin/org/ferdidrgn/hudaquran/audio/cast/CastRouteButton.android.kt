package org.ferdidrgn.hudaquran.audio.cast

import android.view.ContextThemeWrapper
import android.view.View
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import androidx.mediarouter.app.MediaRouteButton
import com.google.android.gms.cast.framework.CastButtonFactory

@Composable
actual fun CastRouteButton(
    streamUrl: String?,
    title: String,
    artist: String,
    positionMs: Long,
    durationMs: Long,
    isPlaying: Boolean,
    modifier: Modifier,
) {
    AndroidView(
        modifier = modifier,
        factory = { viewContext ->
            CastPlaybackController.initialize(viewContext)
            // MediaRouterThemeHelper calculates contrast against android:colorBackground when
            // opening its chooser. Theme.AppCompat can resolve that background as transparent in
            // this Compose host (#00000000), and the helper throws instead of showing the dialog.
            // The light AppCompat variant supplies an opaque background and concrete accent colors.
            val castContext = ContextThemeWrapper(
                viewContext,
                androidx.appcompat.R.style.Theme_AppCompat_Light_NoActionBar,
            )
            MediaRouteButton(castContext).also { button ->
                CastButtonFactory.setUpMediaRouteButton(castContext, button)
            }
        },
        update = { button ->
            button.visibility = if (CastPlaybackController.canCastUrl(streamUrl)) View.VISIBLE else View.GONE
            CastPlaybackController.updatePendingMedia(
                streamUrl = streamUrl,
                title = title,
                artist = artist,
                positionMs = positionMs,
                durationMs = durationMs,
                isPlaying = isPlaying,
            )
        },
    )
}
