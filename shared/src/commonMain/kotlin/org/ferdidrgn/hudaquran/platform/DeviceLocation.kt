package org.ferdidrgn.hudaquran.platform

import org.ferdidrgn.hudaquran.domain.model.GeoPoint

/** Requests a one-shot device position after an explicit user action; null means denied/unavailable. */
expect suspend fun requestDeviceLocation(): GeoPoint?
