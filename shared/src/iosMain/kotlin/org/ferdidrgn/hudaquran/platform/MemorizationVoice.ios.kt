package org.ferdidrgn.hudaquran.platform

actual fun isMemorizationVoiceAvailable(): Boolean = false
actual fun hasMemorizationVoicePermission(): Boolean = false
actual suspend fun requestMemorizationVoicePermission(): Boolean = false
actual fun startMemorizationVoice(): Boolean = false
actual fun stopMemorizationVoice(): Boolean = false
actual fun hasMemorizationVoiceSample(): Boolean = false
actual fun playMemorizationVoice(onComplete: () -> Unit): Boolean = false
actual fun stopMemorizationVoicePlayback() = Unit
actual fun deleteMemorizationVoiceSample(): Boolean = false
