package org.ferdidrgn.hudaquran.platform

/** One optional, private, device-local memorization sample. No audio is uploaded. */
expect fun isMemorizationVoiceAvailable(): Boolean
expect fun hasMemorizationVoicePermission(): Boolean
expect suspend fun requestMemorizationVoicePermission(): Boolean
expect fun startMemorizationVoice(): Boolean
expect fun stopMemorizationVoice(): Boolean
expect fun hasMemorizationVoiceSample(): Boolean
expect fun playMemorizationVoice(onComplete: () -> Unit): Boolean
expect fun stopMemorizationVoicePlayback()
expect fun deleteMemorizationVoiceSample(): Boolean
