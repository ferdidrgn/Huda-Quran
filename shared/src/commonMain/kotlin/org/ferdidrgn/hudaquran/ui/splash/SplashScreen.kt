package org.ferdidrgn.hudaquran.ui.splash

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import org.ferdidrgn.hudaquran.data.local.LauncherIconChoice
import org.ferdidrgn.hudaquran.data.local.ThemeMode
import org.ferdidrgn.hudaquran.di.AppContainer
import org.ferdidrgn.hudaquran.ui.components.IslamicMotifBackground
import org.ferdidrgn.hudaquran.ui.localization.LocalStrings
import org.ferdidrgn.hudaquran.ui.theme.SakuraBlossom
import org.ferdidrgn.hudaquran.ui.theme.SakuraInk
import org.ferdidrgn.hudaquran.ui.theme.SakuraWine
import hudaquran.shared.generated.resources.Res
import hudaquran.shared.generated.resources.logo_dark
import hudaquran.shared.generated.resources.logo_green
import hudaquran.shared.generated.resources.logo_light
import hudaquran.shared.generated.resources.logo_sakura
import org.jetbrains.compose.resources.painterResource

@Composable
fun SplashScreen(onFinished: () -> Unit) {
    val preferences = AppContainer.preferences
    val selectedLauncherIcon by preferences.launcherIconChoice.collectAsState()
    val theme by preferences.themeMode.collectAsState()
    val strings = LocalStrings.current
    val scale = remember { Animatable(0.92f) }
    val alpha = remember { Animatable(0f) }
    val logo = when (selectedLauncherIcon) {
        LauncherIconChoice.SAKURA -> Res.drawable.logo_sakura
        LauncherIconChoice.LIGHT -> Res.drawable.logo_light
        LauncherIconChoice.DARK -> Res.drawable.logo_dark
        LauncherIconChoice.GREEN -> Res.drawable.logo_green
        LauncherIconChoice.AUTO -> when (theme) {
            ThemeMode.SAKURA -> Res.drawable.logo_sakura
            ThemeMode.DARK -> Res.drawable.logo_dark
            ThemeMode.LIGHT, ThemeMode.SYSTEM -> Res.drawable.logo_light
        }
    }

    LaunchedEffect(Unit) {
        scale.animateTo(1f, tween(durationMillis = 650))
    }
    LaunchedEffect(Unit) {
        alpha.animateTo(1f, tween(durationMillis = 800))
        delay(900)
        onFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(SakuraWine, SakuraInk))),
        contentAlignment = Alignment.Center,
    ) {
        IslamicMotifBackground(
            modifier = Modifier.fillMaxSize(),
            tint = SakuraBlossom,
            alpha = 0.06f,
        )
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Image(
                painter = painterResource(logo),
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .size(164.dp)
                    .graphicsLayer { scaleX = scale.value; scaleY = scale.value; this.alpha = alpha.value },
            )
            Spacer(modifier = Modifier.height(20.dp))
            Text(
                text = "Huda Qur'an",
                color = SakuraBlossom,
                style = MaterialTheme.typography.headlineLarge,
                modifier = Modifier.graphicsLayer { this.alpha = alpha.value },
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = strings.appTagline,
                color = SakuraBlossom.copy(alpha = 0.7f),
                fontSize = 14.sp,
                modifier = Modifier.graphicsLayer { this.alpha = alpha.value },
            )
        }
    }
}
