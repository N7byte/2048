package com.example.feedback

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.SoundPool
import android.os.Build
import android.os.SystemClock
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import com.example.R
import com.example.data.UserSettings
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import java.util.concurrent.ConcurrentHashMap

class FeedbackManager(context: Context) {
    private val appContext = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private var soundPool: SoundPool? = null
    private val soundIds = ConcurrentHashMap<SoundEffect, Int>()
    private val loadedSoundIds = ConcurrentHashMap.newKeySet<Int>()
    private val activeStreams = ConcurrentHashMap<SoundEffect, Int>()
    private val lastPlayedAtMs = ConcurrentHashMap<SoundEffect, Long>()

    private var musicPlayer: MediaPlayer? = null
    private val musicLock = Any()
    private var isForegrounded = true
    private var currentSettings = UserSettings()

    init {
        scope.launch {
            preloadSoundEffects()
        }
    }

    private fun preloadSoundEffects() {
        runCatching {
            val attributes = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()
            val pool = SoundPool.Builder()
                .setMaxStreams(4)
                .setAudioAttributes(attributes)
                .build()
            pool.setOnLoadCompleteListener { _, sampleId, status ->
                if (status == 0) {
                    loadedSoundIds.add(sampleId)
                }
            }
            soundPool = pool

            val resourceMap = mapOf(
                SoundEffect.TILE_SLIDE to R.raw.sfx_01_tile_slide,
                SoundEffect.TILE_MERGE to R.raw.sfx_02_tile_merge,
                SoundEffect.MERGE_4 to R.raw.sfx_03_merge_4,
                SoundEffect.MERGE_8 to R.raw.sfx_04_merge_8,
                SoundEffect.MERGE_16 to R.raw.sfx_05_merge_16,
                SoundEffect.MERGE_32 to R.raw.sfx_06_merge_32,
                SoundEffect.MERGE_64 to R.raw.sfx_07_merge_64,
                SoundEffect.MERGE_128 to R.raw.sfx_08_merge_128,
                SoundEffect.MERGE_256 to R.raw.sfx_09_merge_256,
                SoundEffect.MERGE_512 to R.raw.sfx_10_merge_512,
                SoundEffect.MERGE_1024 to R.raw.sfx_11_merge_1024,
                SoundEffect.VICTORY_2048 to R.raw.sfx_12_2048_victory,
                SoundEffect.NEW_GAME to R.raw.sfx_13_new_game,
                SoundEffect.BUTTON_CLICK to R.raw.sfx_14_button_click,
                SoundEffect.UNDO to R.raw.sfx_15_undo,
                SoundEffect.GAME_OVER to R.raw.sfx_16_game_over,
            )

            for ((effect, resId) in resourceMap) {
                runCatching {
                    val id = pool.load(appContext, resId, 1)
                    if (id > 0) {
                        soundIds[effect] = id
                    }
                }
            }
        }
    }

    fun updateSettings(settings: UserSettings) {
        currentSettings = settings
        syncBackgroundMusicState()
    }

    fun onForegroundChanged(foregrounded: Boolean) {
        isForegrounded = foregrounded
        syncBackgroundMusicState()
    }

    fun onUserInteraction() {
        syncBackgroundMusicState()
    }

    fun onMove(
        moved: Boolean,
        mergedValues: List<Int>,
        reached2048FirstTime: Boolean,
        gameOverJustNow: Boolean,
        settings: UserSettings,
    ) {
        currentSettings = settings
        if (!moved) return

        if (settings.hapticsEnabled) {
            if (mergedValues.size >= 3 && !reached2048FirstTime && !gameOverJustNow) {
                triggerComboHaptic()
            } else {
                triggerHaptic(
                    durationMs = when {
                        reached2048FirstTime -> 32L
                        gameOverJustNow -> 28L
                        mergedValues.isNotEmpty() -> 16L
                        else -> 8L
                    },
                    amplitude = when {
                        reached2048FirstTime -> 180
                        gameOverJustNow -> 150
                        mergedValues.isNotEmpty() -> 110
                        else -> 55
                    },
                )
            }
        }

        val effect = SoundEventResolver.resolveMoveEffect(
            moved = moved,
            mergedValues = mergedValues,
            reached2048FirstTime = reached2048FirstTime,
            gameOverJustNow = gameOverJustNow,
        )
        if (effect != null) {
            playEffect(effect, settings)
        }
        syncBackgroundMusicState()
    }

    fun playUndo(settings: UserSettings) {
        currentSettings = settings
        if (settings.hapticsEnabled) triggerHaptic(durationMs = 10L, amplitude = 65)
        playEffect(SoundEffect.UNDO, settings)
        syncBackgroundMusicState()
    }

    fun playNewGame(settings: UserSettings) {
        currentSettings = settings
        if (settings.hapticsEnabled) triggerHaptic(durationMs = 12L, amplitude = 75)
        playEffect(SoundEffect.NEW_GAME, settings)
        syncBackgroundMusicState()
    }

    fun playButtonClick(settings: UserSettings) {
        currentSettings = settings
        if (settings.hapticsEnabled) triggerHaptic(durationMs = 8L, amplitude = 50)
        playEffect(SoundEffect.BUTTON_CLICK, settings)
        syncBackgroundMusicState()
    }

    private fun playEffect(effect: SoundEffect, settings: UserSettings) {
        val volume = settings.effectiveSfxVolume
        if (volume <= 0f) return

        val pool = soundPool ?: return
        val soundId = soundIds[effect] ?: return
        if (!loadedSoundIds.contains(soundId)) return

        val now = SystemClock.elapsedRealtime()
        val cooldownMs = when (effect) {
            SoundEffect.TILE_SLIDE, SoundEffect.BUTTON_CLICK -> 40L
            SoundEffect.VICTORY_2048, SoundEffect.GAME_OVER, SoundEffect.NEW_GAME, SoundEffect.UNDO -> 80L
            else -> 45L
        }
        val last = lastPlayedAtMs[effect] ?: 0L
        if (now - last < cooldownMs) return
        lastPlayedAtMs[effect] = now

        runCatching {
            // Stop previous stream of the same effect to avoid overlap
            activeStreams[effect]?.let { prevStream ->
                pool.stop(prevStream)
            }
            // Silence active slide/merge chatter when victory or game over plays
            if (effect == SoundEffect.VICTORY_2048 || effect == SoundEffect.GAME_OVER) {
                activeStreams.values.forEach { pool.stop(it) }
                activeStreams.clear()
            }
            val priority = if (effect == SoundEffect.VICTORY_2048 || effect == SoundEffect.GAME_OVER) 2 else 1
            val streamId = pool.play(soundId, volume, volume, priority, 0, 1f)
            if (streamId != 0) {
                activeStreams[effect] = streamId
            }
        }
    }

    private fun syncBackgroundMusicState() {
        val volume = currentSettings.effectiveMusicVolume
        val shouldPlay = isForegrounded && volume > 0f

        synchronized(musicLock) {
            runCatching {
                if (!shouldPlay) {
                    musicPlayer?.let { player ->
                        if (player.isPlaying) {
                            player.pause()
                        }
                    }
                    return
                }

                val player = musicPlayer ?: createMusicPlayer()?.also { musicPlayer = it } ?: return
                player.setVolume(volume, volume)
                if (!player.isPlaying) {
                    player.start()
                }
            }
        }
    }

    private fun createMusicPlayer(): MediaPlayer? {
        var player: MediaPlayer? = null
        return try {
            val mp = MediaPlayer()
            player = mp
            mp.setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_GAME)
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                    .build(),
            )
            appContext.resources.openRawResourceFd(R.raw.bgm_17_calm_background_loop).use { afd ->
                mp.setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
            }
            mp.isLooping = true
            mp.setOnErrorListener { failedPlayer, _, _ ->
                runCatching { failedPlayer.release() }
                synchronized(musicLock) {
                    if (musicPlayer === failedPlayer) musicPlayer = null
                }
                true
            }
            mp.prepare()
            mp
        } catch (_: Throwable) {
            runCatching { player?.release() }
            null
        }
    }

    private fun triggerHaptic(durationMs: Long, amplitude: Int) {
        runCatching {
            val vibrator = resolveVibrator() ?: return
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator.vibrate(VibrationEffect.createOneShot(durationMs, amplitude.coerceIn(1, 255)))
            } else {
                @Suppress("DEPRECATION")
                vibrator.vibrate(durationMs)
            }
        }
    }

    private fun triggerComboHaptic() {
        runCatching {
            val vibrator = resolveVibrator() ?: return
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val timings = longArrayOf(0L, 20L, 45L, 32L)
                val amplitudes = intArrayOf(0, 170, 0, 240)
                vibrator.vibrate(VibrationEffect.createWaveform(timings, amplitudes, -1))
            } else {
                @Suppress("DEPRECATION")
                vibrator.vibrate(longArrayOf(0L, 20L, 45L, 32L), -1)
            }
        }
    }

    private fun resolveVibrator(): Vibrator? {
        val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val manager = appContext.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
            manager?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            appContext.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
        return if (vibrator != null && vibrator.hasVibrator()) vibrator else null
    }

    fun release() {
        scope.cancel()
        runCatching {
            soundPool?.release()
            soundPool = null
        }
        synchronized(musicLock) {
            runCatching {
                musicPlayer?.stop()
                musicPlayer?.release()
                musicPlayer = null
            }
        }
    }
}
