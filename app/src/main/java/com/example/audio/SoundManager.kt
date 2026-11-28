package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import com.example.R

/**
 * Manages low-latency game sound effects via Android's [SoundPool] API.
 */
class SoundManager(context: Context) {

    private val appContext = context.applicationContext
    private val loadedSoundIds = mutableSetOf<Int>()

    @Volatile
    private var isEnabled: Boolean = true

    @Volatile
    private var isReleased: Boolean = false

    private val soundPool: SoundPool = SoundPool.Builder()
        .setMaxStreams(6)
        .setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()
        )
        .build()
        .apply {
            setOnLoadCompleteListener { _, sampleId, status ->
                if (status == 0) {
                    synchronized(loadedSoundIds) {
                        loadedSoundIds.add(sampleId)
                    }
                }
            }
        }

    private val clickSoundId: Int = soundPool.load(appContext, R.raw.sfx_ui_click, 1)
    private val diceRollSoundId: Int = soundPool.load(appContext, R.raw.sfx_dice_roll, 1)
    private val pawnHopSoundId: Int = soundPool.load(appContext, R.raw.sfx_pawn_hop, 1)
    private val captureSoundId: Int = soundPool.load(appContext, R.raw.sfx_pawn_capture, 1)
    private val homeChimeSoundId: Int = soundPool.load(appContext, R.raw.sfx_pawn_home, 1)

    fun setEnabled(enabled: Boolean) {
        isEnabled = enabled
    }

    fun playClick() {
        playInternal(clickSoundId, volume = 0.75f, rate = 1.0f)
    }

    fun playDiceRoll() {
        playInternal(diceRollSoundId, volume = 0.85f, rate = 1.0f)
    }

    fun playPawnHop(stepIndex: Int = 0) {
        val pitchRate = (1.0f + stepIndex.coerceIn(0, 6) * 0.045f).coerceAtMost(1.35f)
        playInternal(pawnHopSoundId, volume = 0.85f, rate = pitchRate)
    }

    fun playCapture() {
        playInternal(captureSoundId, volume = 0.95f, rate = 1.0f)
    }

    fun playHomeChime() {
        playInternal(homeChimeSoundId, volume = 0.95f, rate = 1.0f)
    }

    private fun playInternal(soundId: Int, volume: Float, rate: Float) {
        if (!isEnabled || isReleased || soundId == 0) return
        val loaded = synchronized(loadedSoundIds) { soundId in loadedSoundIds }
        if (!loaded) return
        soundPool.play(soundId, volume, volume, 1, 0, rate)
    }

    fun release() {
        if (isReleased) return
        isReleased = true
        synchronized(loadedSoundIds) {
            loadedSoundIds.clear()
        }
        soundPool.release()
    }
}
