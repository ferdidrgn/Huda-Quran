package org.ferdidrgn.hudaquran.ui.theme

import org.ferdidrgn.hudaquran.data.local.LauncherIconChoice
import org.ferdidrgn.hudaquran.data.local.ThemeMode

/** Applies a fixed icon choice or resolves the icon from the active theme. Android queues swaps
 * until the next cold start; iOS changes the alternate icon immediately and web updates its favicon. */
expect fun syncLauncherIcon(mode: ThemeMode, choice: LauncherIconChoice)
