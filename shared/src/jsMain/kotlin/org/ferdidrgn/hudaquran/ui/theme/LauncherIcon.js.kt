package org.ferdidrgn.hudaquran.ui.theme

import org.ferdidrgn.hudaquran.data.local.ThemeMode
import org.ferdidrgn.hudaquran.data.local.LauncherIconChoice
import kotlinx.browser.document
import kotlinx.browser.window

actual fun syncLauncherIcon(mode: ThemeMode, choice: LauncherIconChoice) {
    val variant = when (choice) {
        LauncherIconChoice.SAKURA -> "sakura"
        LauncherIconChoice.LIGHT -> "light"
        LauncherIconChoice.DARK -> "dark"
        LauncherIconChoice.GREEN -> "green"
        LauncherIconChoice.AUTO -> when (mode) {
            ThemeMode.SAKURA -> "sakura"
            ThemeMode.DARK -> "dark"
            ThemeMode.LIGHT -> "light"
            ThemeMode.SYSTEM -> if (window.matchMedia("(prefers-color-scheme: dark)").matches) "dark" else "light"
        }
    }
    val iconPath = "/app-icon-$variant.png"
    document.querySelector("link[rel='icon']")?.setAttribute("href", iconPath)
    document.querySelector("link[rel='manifest']")?.setAttribute("href", "/site-$variant.webmanifest")
    val icons = document.querySelectorAll(".theme-app-icon")
    for (index in 0 until icons.length) {
        icons.item(index)?.let { node ->
            (node as? org.w3c.dom.Element)?.setAttribute("src", iconPath)
        }
    }
}
