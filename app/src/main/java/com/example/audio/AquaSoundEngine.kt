package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlin.random.Random

object AquaSoundEngine {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    @Volatile
    var isEnabled: Boolean = true

    @Volatile
    var isAmbientMusicEnabled: Boolean = true

    @Volatile
    private var isAppForeground: Boolean = false

    private var ambientJob: Job? = null
    private val ambientLock = Any()

    fun syncAudioPreferences(sfxEnabled: Boolean, musicEnabled: Boolean) {
        isEnabled = sfxEnabled
        isAmbientMusicEnabled = musicEnabled
        if (musicEnabled && isAppForeground) {
            ensureAmbientStarted()
        } else {
            stopAmbientMusic()
        }
    }

    fun onAppForegroundChanged(inForeground: Boolean) {
        isAppForeground = inForeground
        if (inForeground && isAmbientMusicEnabled) {
            ensureAmbientStarted()
        } else {
            stopAmbientMusic()
        }
    }

    fun startAmbientMusic() {
        isAppForeground = true
        if (isAmbientMusicEnabled) {
            ensureAmbientStarted()
        }
    }

    fun stopAmbientMusic() {
        synchronized(ambientLock) {
            ambientJob?.cancel()
            ambientJob = null
        }
    }

    private fun ensureAmbientStarted() {
        synchronized(ambientLock) {
            if (ambientJob?.isActive == true) return
            ambientJob = scope.launch {
                runCatching {
                    val sampleRate = 22050
                    val minBuf = AudioTrack.getMinBufferSize(
                        sampleRate,
                        AudioFormat.CHANNEL_OUT_MONO,
                        AudioFormat.ENCODING_PCM_16BIT
                    )
                    if (minBuf <= 0) return@launch

                    val bufferFrames = maxOf(minBuf / 2, 4096)
                    val track = AudioTrack.Builder()
                        .setAudioAttributes(
                            AudioAttributes.Builder()
                                .setUsage(AudioAttributes.USAGE_GAME)
                                .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                                .build()
                        )
                        .setAudioFormat(
                            AudioFormat.Builder()
                                .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                                .setSampleRate(sampleRate)
                                .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                                .build()
                        )
                        .setBufferSizeInBytes(bufferFrames * 2)
                        .setTransferMode(AudioTrack.MODE_STREAM)
                        .build()

                    val pcm = ShortArray(bufferFrames)
                    // Lush Frutiger Aero / Underwater chord progression: Cmaj9 -> Fmaj9 -> Am11 -> G6
                    val chordProgression = listOf(
                        doubleArrayOf(130.81, 196.00, 246.94, 293.66, 329.63),
                        doubleArrayOf(174.61, 220.00, 261.63, 329.63, 392.00),
                        doubleArrayOf(110.00, 196.00, 261.63, 293.66, 329.63),
                        doubleArrayOf(196.00, 246.94, 293.66, 329.63, 440.00)
                    )
                    val phases = DoubleArray(5)
                    val shimmerPhases = DoubleArray(5)

                    // Smooth filtered underwater current noise state
                    var lp1 = 0.0
                    var lp2 = 0.0
                    var sampleClock = 0L

                    // Soft random bubble / sonar droplet voice
                    var bubbleActive = false
                    var bubblePos = 0
                    var bubbleLen = 1
                    var bubbleStartHz = 520.0
                    var bubbleEndHz = 960.0
                    var bubblePhase = 0.0
                    var nextBubbleSample = sampleRate * 2L

                    track.play()
                    try {
                        while (isActive && isAmbientMusicEnabled && isAppForeground) {
                            for (i in 0 until bufferFrames) {
                                val tSec = sampleClock.toDouble() / sampleRate.toDouble()

                                // Slow tide swell modulation (0.09 Hz ~ 11s wave)
                                val tideSwell = 0.55 + 0.45 * sin(2.0 * PI * 0.09 * tSec)
                                val deepNoise = (Random.nextDouble() * 2.0 - 1.0)
                                // Cascade two gentle low-pass filters for warm submarine surf
                                lp1 += 0.022 * (deepNoise - lp1)
                                lp2 += 0.015 * (lp1 - lp2)
                                val waterCurrent = lp2 * (0.28 + 0.36 * tideSwell)

                                // Crossfaded underwater chord pad (8 seconds per chord)
                                val chordCycle = (tSec / 8.0) % chordProgression.size
                                val chordIdx = chordCycle.toInt().coerceIn(0, chordProgression.lastIndex)
                                val nextChordIdx = (chordIdx + 1) % chordProgression.size
                                val chordMix = chordCycle - chordIdx
                                // Smooth sinusoidal blend across the last 25% of each chord bar
                                val crossfade = if (chordMix > 0.75) {
                                    val x = (chordMix - 0.75) / 0.25
                                    0.5 - 0.5 * kotlin.math.cos(PI * x)
                                } else 0.0

                                var padSum = 0.0
                                val curChord = chordProgression[chordIdx]
                                val nxtChord = chordProgression[nextChordIdx]
                                for (v in 0 until 5) {
                                    val freq = curChord[v] * (1.0 - crossfade) + nxtChord[v] * crossfade
                                    // Gentle chorus detune shimmer
                                    phases[v] = (phases[v] + 2.0 * PI * freq / sampleRate) % (2.0 * PI)
                                    shimmerPhases[v] = (shimmerPhases[v] + 2.0 * PI * (freq * 1.0025) / sampleRate) % (2.0 * PI)
                                    val breathEnv = 0.65 + 0.35 * sin(2.0 * PI * (0.05 + v * 0.017) * tSec + v)
                                    val voice = (sin(phases[v]) * 0.68 + sin(shimmerPhases[v]) * 0.32) * breathEnv
                                    padSum += voice
                                }
                                val padOut = (padSum / 5.0) * 0.42

                                // Occasional soft underwater droplet / hydro-sonar sparkle
                                if (!bubbleActive && sampleClock >= nextBubbleSample) {
                                    bubbleActive = true
                                    bubblePos = 0
                                    bubbleLen = (sampleRate * (0.14 + Random.nextDouble() * 0.16)).toInt()
                                    val rootChoices = doubleArrayOf(523.25, 587.33, 659.25, 783.99, 880.0, 1046.5)
                                    bubbleStartHz = rootChoices[Random.nextInt(rootChoices.size)]
                                    bubbleEndHz = bubbleStartHz * (1.18 + Random.nextDouble() * 0.32)
                                    bubblePhase = 0.0
                                    nextBubbleSample = sampleClock + (sampleRate * (1.6 + Random.nextDouble() * 3.2)).toLong()
                                }
                                var dropletOut = 0.0
                                if (bubbleActive) {
                                    val bt = bubblePos.toDouble() / bubbleLen.toDouble()
                                    val bFreq = bubbleStartHz + (bubbleEndHz - bubbleStartHz) * bt
                                    bubblePhase += 2.0 * PI * bFreq / sampleRate
                                    val bEnv = sin(PI * bt) * exp(-2.8 * bt)
                                    dropletOut = sin(bubblePhase) * bEnv * 0.22
                                    bubblePos++
                                    if (bubblePos >= bubbleLen) bubbleActive = false
                                }

                                val mixed = (waterCurrent + padOut + dropletOut).coerceIn(-0.95, 0.95)
                                pcm[i] = (mixed * Short.MAX_VALUE * 0.16f).toInt().toShort()
                                sampleClock++
                            }
                            track.write(pcm, 0, bufferFrames)
                        }
                    } finally {
                        runCatching {
                            track.stop()
                            track.release()
                        }
                    }
                }
            }
        }
    }

    // ============================================================
    // RICH MULTI-HARMONIC SOUND EFFECTS
    // ============================================================

    fun playTapBubble() = playRichBubble(startHz = 480.0, endHz = 1040.0, durationMs = 95, harmonicWeight = 0.35, volume = 0.25f)

    fun playPetHappy() = playRichChordArpeggio(
        notes = listOf(659.25 to 70, 880.0 to 75, 1046.5 to 95, 1318.5 to 135),
        harmonicMix = 0.32,
        volume = 0.24f
    )

    fun playFeedChime() = playRichChordArpeggio(
        notes = listOf(523.25 to 65, 659.25 to 65, 783.99 to 75, 1046.5 to 120),
        harmonicMix = 0.28,
        volume = 0.24f
    )

    fun playSplashWash() = playHydroSplash(durationMs = 210, baseHz = 460.0, volume = 0.24f)

    fun playToothbrushScrub() = playRichChordArpeggio(
        notes = listOf(920.0 to 45, 1180.0 to 45, 960.0 to 45, 1320.0 to 60),
        harmonicMix = 0.25,
        volume = 0.2f
    )

    fun playSchoolBell() = playRichChordArpeggio(
        notes = listOf(784.0 to 95, 987.77 to 95, 1174.66 to 110, 1567.98 to 190),
        harmonicMix = 0.40,
        volume = 0.26f
    )

    fun playSignPen() = playRichBubble(startHz = 1150.0, endHz = 1720.0, durationMs = 45, harmonicWeight = 0.22, volume = 0.14f)

    fun playFriendPing() = playRichChordArpeggio(
        notes = listOf(587.33 to 70, 880.0 to 75, 1174.66 to 95, 1480.0 to 150),
        harmonicMix = 0.35,
        volume = 0.25f
    )

    fun playShopBuy() = playRichChordArpeggio(
        notes = listOf(659.25 to 55, 987.77 to 60, 1318.5 to 75, 1567.98 to 130),
        harmonicMix = 0.36,
        volume = 0.24f
    )

    fun playElectronicBeep() = playRichChordArpeggio(
        notes = listOf(1046.5 to 50, 1396.9 to 55, 1760.0 to 85),
        harmonicMix = 0.42,
        volume = 0.20f
    )

    fun playGrumpyBuzz() = playRichBubble(startHz = 240.0, endHz = 135.0, durationMs = 180, harmonicWeight = 0.55, volume = 0.26f)

    fun playEvolveFanfare() = playRichChordArpeggio(
        notes = listOf(523.25 to 80, 659.25 to 80, 783.99 to 80, 1046.5 to 105, 1318.5 to 220),
        harmonicMix = 0.42,
        volume = 0.28f
    )

    // New complex SFX for boredom, poop, rebellion, contamination & death
    fun playBoredSigh() = playRichBubble(startHz = 430.0, endHz = 230.0, durationMs = 260, harmonicWeight = 0.25, volume = 0.20f)

    fun playPoopPlop() = playRichChordArpeggio(
        notes = listOf(290.0 to 55, 155.0 to 65, 340.0 to 70),
        harmonicMix = 0.30,
        volume = 0.26f
    )

    fun playCleanSparkle() = playRichChordArpeggio(
        notes = listOf(784.0 to 45, 1046.5 to 45, 1318.5 to 55, 1567.98 to 110),
        harmonicMix = 0.38,
        volume = 0.24f
    )

    fun playRebelliousGrowl() = playRichChordArpeggio(
        notes = listOf(196.0 to 80, 164.81 to 85, 138.59 to 130),
        harmonicMix = 0.65,
        volume = 0.26f
    )

    fun playContaminatedMutate() = playRichChordArpeggio(
        notes = listOf(220.0 to 95, 207.65 to 95, 155.56 to 120, 110.0 to 200),
        harmonicMix = 0.68,
        volume = 0.27f
    )

    fun playDeathToll() = playRichChordArpeggio(
        notes = listOf(329.63 to 180, 261.63 to 180, 196.0 to 210, 146.83 to 340),
        harmonicMix = 0.45,
        volume = 0.28f
    )

    fun playReviveSplash() {
        playHydroSplash(durationMs = 190, baseHz = 560.0, volume = 0.20f)
        playRichChordArpeggio(
            notes = listOf(523.25 to 70, 659.25 to 70, 783.99 to 80, 1046.5 to 160),
            harmonicMix = 0.35,
            volume = 0.24f
        )
    }

    private fun playRichBubble(
        startHz: Double,
        endHz: Double,
        durationMs: Int,
        harmonicWeight: Double,
        volume: Float
    ) {
        if (!isEnabled) return
        scope.launch {
            runCatching {
                val sampleRate = 22050
                val count = (sampleRate * durationMs / 1000).coerceAtLeast(64)
                val samples = ShortArray(count)
                var phase = 0.0
                for (i in 0 until count) {
                    val t = i.toDouble() / count.toDouble()
                    val freq = startHz + (endHz - startHz) * t
                    val env = sin(PI * t) * exp(-1.35 * t)
                    phase += 2.0 * PI * freq / sampleRate
                    val wave = sin(phase) +
                        harmonicWeight * 0.55 * sin(phase * 2.0) +
                        harmonicWeight * 0.25 * sin(phase * 3.0)
                    val norm = wave / (1.0 + harmonicWeight * 0.8)
                    samples[i] = (norm * env * Short.MAX_VALUE * volume).toInt().toShort()
                }
                emitPcm(samples, sampleRate)
            }
        }
    }

    private fun playRichChordArpeggio(
        notes: List<Pair<Double, Int>>,
        harmonicMix: Double,
        volume: Float
    ) {
        if (!isEnabled) return
        scope.launch {
            runCatching {
                val sampleRate = 22050
                val totalCount = notes.sumOf { sampleRate * it.second / 1000 }.coerceAtLeast(64)
                val samples = ShortArray(totalCount)
                var offset = 0
                for ((freq, ms) in notes) {
                    val count = (sampleRate * ms / 1000).coerceAtLeast(16)
                    for (i in 0 until count) {
                        if (offset + i >= totalCount) break
                        val t = i.toDouble() / count.toDouble()
                        val env = sin(PI * t) * exp(-1.9 * t)
                        val p = 2.0 * PI * freq * i / sampleRate
                        val wave = sin(p) +
                            harmonicMix * 0.5 * sin(p * 2.0) +
                            harmonicMix * 0.25 * sin(p * 3.0)
                        val norm = wave / (1.0 + harmonicMix * 0.75)
                        samples[offset + i] = (norm * env * Short.MAX_VALUE * volume).toInt().toShort()
                    }
                    offset += count
                }
                emitPcm(samples, sampleRate)
            }
        }
    }

    private fun playHydroSplash(durationMs: Int, baseHz: Double, volume: Float) {
        if (!isEnabled) return
        scope.launch {
            runCatching {
                val sampleRate = 22050
                val count = (sampleRate * durationMs / 1000).coerceAtLeast(64)
                val samples = ShortArray(count)
                var lp = 0.0
                for (i in 0 until count) {
                    val t = i.toDouble() / count.toDouble()
                    val env = sin(PI * t) * exp(-1.1 * t)
                    val wobble = sin(2.0 * PI * (baseHz + sin(t * 28.0) * 210.0) * i / sampleRate)
                    val froth = (Random.nextDouble() * 2.0 - 1.0)
                    lp += 0.14 * (froth - lp)
                    val combined = wobble * 0.65 + lp * 0.35
                    samples[i] = (combined * env * Short.MAX_VALUE * volume).toInt().toShort()
                }
                emitPcm(samples, sampleRate)
            }
        }
    }

    private fun emitPcm(samples: ShortArray, sampleRate: Int) {
        val byteLen = samples.size * 2
        val minBuf = AudioTrack.getMinBufferSize(
            sampleRate,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_16BIT
        )
        if (minBuf <= 0) return

        val track = AudioTrack.Builder()
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_GAME)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build()
            )
            .setAudioFormat(
                AudioFormat.Builder()
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .setSampleRate(sampleRate)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                    .build()
            )
            .setBufferSizeInBytes(maxOf(byteLen, minBuf))
            .setTransferMode(AudioTrack.MODE_STATIC)
            .build()

        track.write(samples, 0, samples.size)
        track.play()
        val sleepMs = (samples.size * 1000L / sampleRate) + 45L
        Thread.sleep(sleepMs)
        track.stop()
        track.release()
    }
}
