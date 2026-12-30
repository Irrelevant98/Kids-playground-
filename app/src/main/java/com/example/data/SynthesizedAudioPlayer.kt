package com.example.data

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.media.MediaPlayer
import android.net.Uri
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.sin

data class PlaybackState(
    val currentTrack: TrackItem? = null,
    val isPlaying: Boolean = false,
    val positionSec: Int = 0,
    val durationSec: Int = 0,
    val shuffleEnabled: Boolean = false,
    val repeatEnabled: Boolean = true,
)

/**
 * Dual-mode audio engine:
 * - Plays real locally imported audio files (content:// or file://) via Android MediaPlayer.
 * - Synthesizes pleasant upbeat original melody loops in real time via AudioTrack for demo tracks
 *   so the player works immediately with zero internet dependency.
 */
class PlaygroundAudioPlayer(
    private val context: Context,
    private val onTrackFinished: () -> Unit,
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var synthJob: Job? = null
    private var progressJob: Job? = null
    private var mediaPlayer: MediaPlayer? = null
    private var audioTrack: AudioTrack? = null

    private val _state = MutableStateFlow(PlaybackState())
    val state: StateFlow<PlaybackState> = _state.asStateFlow()

    private val sampleRate = 22050

    // Musical scales (Hz) for upbeat demo loops
    private val presets: List<Pair<List<Double>, List<Double>>> = listOf(
        // 0: Skyline Bounce (bright C major pop)
        listOf(523.25, 659.25, 783.99, 659.25, 587.33, 698.46, 880.0, 783.99) to
            listOf(130.81, 130.81, 146.83, 196.00),
        // 1: Cloud Arcade (chip arpeggio)
        listOf(659.25, 783.99, 1046.5, 783.99, 587.33, 739.99, 880.0, 739.99) to
            listOf(164.81, 146.83, 130.81, 196.00),
        // 2: Skatepark Sunset (warm F lydian)
        listOf(349.23, 440.0, 523.25, 493.88, 440.0, 392.0, 440.0, 523.25) to
            listOf(174.61, 174.61, 130.81, 146.83),
        // 3: Comet Sprint (energetic synth)
        listOf(440.0, 523.25, 659.25, 783.99, 659.25, 880.0, 783.99, 659.25) to
            listOf(110.0, 110.0, 130.81, 146.83),
        // 4: Rainy Window Sketch (gentle lo-fi)
        listOf(392.0, 440.0, 493.88, 587.33, 493.88, 440.0, 392.0, 329.63) to
            listOf(130.81, 110.0, 146.83, 196.00),
        // 5: Neon Rollercoaster (fast upbeat)
        listOf(587.33, 739.99, 880.0, 1174.66, 987.77, 880.0, 739.99, 659.25) to
            listOf(146.83, 185.00, 196.00, 220.00),
    )

    fun playTrack(track: TrackItem) {
        stopInternal()
        _state.update {
            it.copy(
                currentTrack = track,
                isPlaying = true,
                positionSec = 0,
                durationSec = track.durationSec.coerceAtLeast(5),
            )
        }
        if (!track.localUri.isNullOrBlank()) {
            startMediaPlayer(track)
        } else {
            startSynth(track, startAtSec = 0)
        }
    }

    fun togglePlayPause() {
        val current = _state.value
        val track = current.currentTrack ?: return
        if (current.isPlaying) {
            pauseInternal()
            _state.update { it.copy(isPlaying = false) }
        } else {
            _state.update { it.copy(isPlaying = true) }
            if (!track.localUri.isNullOrBlank()) {
                val mp = mediaPlayer
                if (mp != null) {
                    runCatching { mp.start() }
                    startProgressTicker()
                } else {
                    startMediaPlayer(track)
                }
            } else {
                startSynth(track, startAtSec = current.positionSec)
            }
        }
    }

    fun seekTo(seconds: Int) {
        val current = _state.value
        val track = current.currentTrack ?: return
        val clamped = seconds.coerceIn(0, current.durationSec)
        _state.update { it.copy(positionSec = clamped) }
        if (!track.localUri.isNullOrBlank()) {
            runCatching { mediaPlayer?.seekTo(clamped * 1000) }
        } else if (current.isPlaying) {
            stopSynthOnly()
            startSynth(track, startAtSec = clamped)
        }
    }

    fun toggleShuffle() {
        _state.update { it.copy(shuffleEnabled = !it.shuffleEnabled) }
    }

    fun toggleRepeat() {
        _state.update { it.copy(repeatEnabled = !it.repeatEnabled) }
    }

    fun updateCurrentTrackMetadata(track: TrackItem) {
        _state.update { curr ->
            if (curr.currentTrack?.id == track.id) curr.copy(currentTrack = track) else curr
        }
    }

    fun stop() {
        stopInternal()
        _state.update { it.copy(isPlaying = false, positionSec = 0) }
    }

    fun playToneCue(freqHz: Double, durationMs: Int = 180) {
        scope.launch {
            runCatching {
                val numSamples = (sampleRate * (durationMs / 1000.0)).toInt().coerceAtLeast(1)
                val samples = ShortArray(numSamples)
                for (i in 0 until numSamples) {
                    val env = if (i < 120) i / 120.0 else if (i > numSamples - 250) (numSamples - i) / 250.0 else 1.0
                    val value = sin(2.0 * PI * freqHz * i / sampleRate) * 0.25 * env
                    samples[i] = (value * Short.MAX_VALUE).toInt().toShort()
                }
                val track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_GAME)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build(),
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(sampleRate)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build(),
                    )
                    .setBufferSizeInBytes(samples.size * 2)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()
                track.write(samples, 0, samples.size)
                track.play()
                delay(durationMs.toLong() + 40L)
                track.release()
            }
        }
    }

    private fun startMediaPlayer(track: TrackItem) {
        scope.launch {
            val uri = runCatching { Uri.parse(track.localUri) }.getOrNull() ?: return@launch
            val mp = runCatching {
                MediaPlayer().apply {
                    setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                            .build(),
                    )
                    setDataSource(context, uri)
                    prepare()
                    setOnCompletionListener {
                        scope.launch { onTrackFinished() }
                    }
                    start()
                }
            }.getOrNull()

            if (mp != null) {
                mediaPlayer = mp
                val durSec = (mp.duration / 1000).coerceAtLeast(1)
                _state.update { it.copy(durationSec = durSec) }
                startProgressTicker()
            } else {
                // Gracefully fall back to synth loop if file URI is unavailable
                startSynth(track, 0)
            }
        }
    }

    private fun startSynth(track: TrackItem, startAtSec: Int) {
        stopSynthOnly()
        val (melody, bass) = presets[track.melodyPreset.mod(presets.size)]
        val beatMs = (60_000.0 / track.bpm.coerceIn(72, 160)).toLong()
        val noteSamples = (sampleRate * (beatMs / 1000.0 / 2.0)).toInt().coerceAtLeast(512)

        synthJob = scope.launch {
            val minBuf = AudioTrack.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT,
            ).coerceAtLeast(noteSamples * 2)

            val out = runCatching {
                AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                            .build(),
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(sampleRate)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build(),
                    )
                    .setBufferSizeInBytes(minBuf)
                    .setTransferMode(AudioTrack.MODE_STREAM)
                    .build().also { it.play() }
            }.getOrNull()
            audioTrack = out

            val buffer = ShortArray(noteSamples)
            var step = startAtSec * 4
            var phaseM = 0.0
            var phaseB = 0.0
            while (isActive && _state.value.isPlaying) {
                val freqM = melody[step % melody.size]
                val freqB = bass[(step / 4) % bass.size]
                val dM = 2.0 * PI * freqM / sampleRate
                val dB = 2.0 * PI * freqB / sampleRate

                for (i in 0 until noteSamples) {
                    val t = i.toFloat() / noteSamples
                    val env = when {
                        t < 0.08f -> t / 0.08f
                        else -> (1f - (t - 0.08f) * 0.72f).coerceAtLeast(0.1f)
                    }
                    // Soft warm blend of sine + triangle-ish harmonic
                    val lead = (sin(phaseM) + 0.25 * sin(phaseM * 2.0)) * 0.16 * env
                    val low = sin(phaseB) * 0.11
                    val mixed = (lead + low).coerceIn(-0.9, 0.9)
                    buffer[i] = (mixed * Short.MAX_VALUE).toInt().toShort()
                    phaseM += dM
                    phaseB += dB
                }
                if (out != null) {
                    runCatching { out.write(buffer, 0, buffer.size) }
                } else {
                    delay(beatMs / 2)
                }
                step++
            }
            runCatching {
                out?.stop()
                out?.release()
            }
        }
        startProgressTicker()
    }

    private fun startProgressTicker() {
        progressJob?.cancel()
        progressJob = scope.launch {
            while (isActive && _state.value.isPlaying) {
                delay(1000L)
                val curr = _state.value
                if (!curr.isPlaying) break
                val mp = mediaPlayer
                val nextPos = if (mp != null) {
                    runCatching { mp.currentPosition / 1000 }.getOrDefault(curr.positionSec + 1)
                } else {
                    curr.positionSec + 1
                }
                if (nextPos >= curr.durationSec && curr.durationSec > 0) {
                    if (curr.repeatEnabled) {
                        seekTo(0)
                    } else {
                        onTrackFinished()
                    }
                } else {
                    _state.update { it.copy(positionSec = nextPos) }
                }
            }
        }
    }

    private fun pauseInternal() {
        stopSynthOnly()
        progressJob?.cancel()
        runCatching { mediaPlayer?.pause() }
    }

    private fun stopSynthOnly() {
        synthJob?.cancel()
        synthJob = null
        runCatching {
            audioTrack?.pause()
            audioTrack?.flush()
            audioTrack?.release()
        }
        audioTrack = null
    }

    private fun stopInternal() {
        stopSynthOnly()
        progressJob?.cancel()
        progressJob = null
        runCatching {
            mediaPlayer?.stop()
            mediaPlayer?.release()
        }
        mediaPlayer = null
    }

    fun release() {
        stopInternal()
    }
}
