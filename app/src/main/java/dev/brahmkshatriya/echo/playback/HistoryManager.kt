package dev.brahmkshatriya.echo.playback

import android.content.Context
import android.content.SharedPreferences
import android.os.SystemClock

/**
 * Local listening history: total songs played and total seconds listened.
 *
 * Counters are kept in memory for fast reads (the UI updates once a second)
 * and persisted to a small private file. Play counts are written immediately;
 * listen time is flushed periodically and on pause/stop so a process kill
 * never loses more than a few seconds.
 */
object HistoryManager {
    private const val PREFS = "history"
    private const val PLAYS = "plays"
    private const val LISTEN_MS = "listen_ms"
    private const val SAVE_INTERVAL_MS = 5_000L

    private var prefs: SharedPreferences? = null
    private var initialized = false
    @Volatile private var plays = 0
    @Volatile private var listenMs = 0L
    private var lastSave = 0L

    @Synchronized
    fun init(context: Context) {
        if (initialized) return
        val p = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        prefs = p
        plays = p.getInt(PLAYS, 0)
        listenMs = p.getLong(LISTEN_MS, 0)
        initialized = true
        lastSave = SystemClock.elapsedRealtime()
    }

    fun plays(): Int {
        loadLocked()
        return plays
    }

    fun listenMs(): Long {
        loadLocked()
        return listenMs
    }

    @Synchronized
    fun addPlay() {
        loadLocked()
        plays += 1
        save()
    }

    @Synchronized
    fun addListenTime(ms: Long) {
        if (ms <= 0) return
        loadLocked()
        listenMs += ms
        val now = SystemClock.elapsedRealtime()
        if (now - lastSave >= SAVE_INTERVAL_MS) save()
    }

    @Synchronized
    fun flush() {
        loadLocked()
        save()
    }

    @Synchronized
    fun reset() {
        loadLocked()
        plays = 0
        listenMs = 0
        save()
    }

    @Synchronized
    private fun loadLocked() {
        if (initialized) return
        val p = prefs ?: return
        plays = p.getInt(PLAYS, 0)
        listenMs = p.getLong(LISTEN_MS, 0)
        initialized = true
        lastSave = SystemClock.elapsedRealtime()
    }

    @Synchronized
    private fun save() {
        val p = prefs ?: return
        p.edit()
            .putInt(PLAYS, plays)
            .putLong(LISTEN_MS, listenMs)
            .apply()
        lastSave = SystemClock.elapsedRealtime()
    }
}