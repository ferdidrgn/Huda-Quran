package org.ferdidrgn.hudaquran.ui.theme

import org.ferdidrgn.hudaquran.data.local.ThemeMode
import org.ferdidrgn.hudaquran.data.local.LauncherIconChoice

actual fun syncLauncherIcon(mode: ThemeMode, choice: LauncherIconChoice) {
    val iconName: String? = when (choice) {
        LauncherIconChoice.AUTO -> when (mode) {
            ThemeMode.SAKURA -> "AppIconSakura"
            ThemeMode.DARK -> "AppIconDark"
            ThemeMode.LIGHT -> "AppIconLight"
            ThemeMode.SYSTEM -> "AppIconLight"
        }
        LauncherIconChoice.SAKURA -> "AppIconSakura"
        LauncherIconChoice.LIGHT -> "AppIconLight"
        LauncherIconChoice.DARK -> "AppIconDark"
        LauncherIconChoice.GREEN -> null
    }
    // iOS alternate-icon APIs are not exposed by the Kotlin/Native UIKit bindings.
    // The selected preference remains persisted and the primary icon is Green.
}
