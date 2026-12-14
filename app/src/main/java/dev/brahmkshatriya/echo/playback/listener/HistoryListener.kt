package dev.brahmkshatriya.echo.playback.listener

import android.os.SystemClock
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import dev.brahmkshatriya.echo.playback.HistoryManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

/**
 * Counts listens for Settings > History.
 *
 * A play is counted when the player moves to a new media item while playing,
 * or when playback starts on an item that has not been counted yet. While
 * playing, one second of elapsed realtime is accumulated every second; the
 * accumulator is flushed on pause/stop and when the service is destroyed.
 */
class HistoryListener(
    private val player: Player,
    private val scope: CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.IO),
) : Player.Listener {
    private var lastPlayedId: String? = null
    private var tickJob: Job? = null
    private var lastTick = 0L

    override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
        if (mediaItem == null) return
        if (player.isPlaying && mediaItem.mediaId != lastPlayedId) {
            lastPlayedId = mediaItem.mediaId
            HistoryManager.addPlay()
        }
    }

    override fun onPlaybackStateChanged(state: Int) {
        if (state == Player.STATE_IDLE || state == Player.STATE_ENDED) lastPlayedId = null
    }

    override fun onIsPlayingChanged(isPlaying: Boolean) {
        if (isPlaying) {
            val item = player.currentMediaItem
            if (item != null && item.mediaId != lastPlayedId) {
                lastPlayedId = item.mediaId
                HistoryManager.addPlay()
            }
            startTick()
        } else {
            stopTick()
        }
    }

    private fun startTick() {
        if (tickJob?.isActive == true) return
        lastTick = SystemClock.elapsedRealtime()
        tickJob = scope.launch {
            while (isActive) {
                delay(1000)
                val now = SystemClock.elapsedRealtime()
                val delta = (now - lastTick).coerceIn(0L, 5_000L)
                lastTick = now
                HistoryManager.addListenTime(delta)
            }
        }
    }

    private fun stopTick() {
        tickJob?.cancel()
        tickJob = null
        HistoryManager.flush()
    }

    fun close() {
        stopTick()
        scope.cancel()
    }
}