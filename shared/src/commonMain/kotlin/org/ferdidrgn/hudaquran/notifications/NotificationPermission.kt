package org.ferdidrgn.hudaquran.notifications

import androidx.compose.runtime.Composable

/**
 * Returns an action for an explicit notification opt-in. Creating this action never prompts.
 * The result reflects platform permission; callers enable reminder preferences only on success.
 */
@Composable
expect fun rememberNotificationPermissionRequest(): (onResult: (Boolean) -> Unit) -> Unit

/** Real system authorization, refreshed when the settings screen resumes. Never prompts. */
@Composable
expect fun notificationPermissionGranted(): Boolean
