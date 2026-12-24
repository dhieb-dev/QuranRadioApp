package com.quranradio.app.player

import android.content.ComponentName
import android.content.Context
import androidx.core.content.ContextCompat
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.google.common.util.concurrent.ListenableFuture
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

enum class PlaybackType {
    SURAH, RADIO
}

data class NowPlayingState(
    val title: String = "",
    val subtitle: String = "",
    val url: String = "",
    val type: PlaybackType = PlaybackType.SURAH,
    val surahNumber: Int? = null,
    val isPlaying: Boolean = false,
    val isBuffering: Boolean = false,
    val positionMs: Long = 0L,
    val durationMs: Long = 0L,
    val error: String? = null
) {
    val hasActiveMedia: Boolean get() = url.isNotBlank()
}

class PlayerManager(context: Context) {
    private val appContext = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private var controllerFuture: ListenableFuture<MediaController>? = null
    private var controller: MediaController? = null
    private var progressJob: Job? = null

    private val _state = MutableStateFlow(NowPlayingState())
    val state: StateFlow<NowPlayingState> = _state.asStateFlow()

    private val playerListener = object : Player.Listener {
        override fun onIsPlayingChanged(isPlaying: Boolean) {
            _state.update { it.copy(isPlaying = isPlaying, error = if (isPlaying) null else it.error) }
            if (isPlaying) startProgressUpdates() else stopProgressUpdates()
        }

        override fun onPlaybackStateChanged(playbackState: Int) {
            val buffering = playbackState == Player.STATE_BUFFERING
            val duration = controller?.duration?.takeIf { it > 0L } ?: 0L
            _state.update { it.copy(isBuffering = buffering, durationMs = duration) }
        }

        override fun onPlayerError(error: PlaybackException) {
            _state.update {
                it.copy(
                    isPlaying = false,
                    isBuffering = false,
                    error = "تعذر تشغيل البث، يرجى المحاولة مجدداً"
                )
            }
        }
    }

    init {
        connect()
    }

    private fun connect() {
        val token = SessionToken(appContext, ComponentName(appContext, AudioPlaybackService::class.java))
        val future = MediaController.Builder(appContext, token).buildAsync()
        controllerFuture = future
        future.addListener({
            runCatching { future.get() }.onSuccess { mediaController ->
                controller = mediaController
                mediaController.addListener(playerListener)
                _state.update {
                    it.copy(
                        isPlaying = mediaController.isPlaying,
                        isBuffering = mediaController.playbackState == Player.STATE_BUFFERING,
                        positionMs = mediaController.currentPosition.coerceAtLeast(0L),
                        durationMs = mediaController.duration.takeIf { d -> d > 0L } ?: 0L
                    )
                }
                if (mediaController.isPlaying) startProgressUpdates()
            }
        }, ContextCompat.getMainExecutor(appContext))
    }

    fun playStream(
        title: String,
        subtitle: String,
        url: String,
        type: PlaybackType,
        surahNumber: Int? = null
    ) {
        _state.update {
            NowPlayingState(
                title = title,
                subtitle = subtitle,
                url = url,
                type = type,
                surahNumber = surahNumber,
                isPlaying = false,
                isBuffering = true,
                error = null
            )
        }
        val mediaItem = MediaItem.Builder()
            .setUri(url)
            .setMediaMetadata(
                MediaMetadata.Builder()
                    .setTitle(title)
                    .setArtist(subtitle)
                    .build()
            )
            .build()

        val activeController = controller
        if (activeController != null) {
            activeController.setMediaItem(mediaItem)
            activeController.prepare()
            activeController.play()
        } else {
            // Reconnect and retry once controller is ready
            connect()
            scope.launch {
                repeat(20) {
                    delay(150)
                    controller?.let { ready ->
                        ready.setMediaItem(mediaItem)
                        ready.prepare()
                        ready.play()
                        return@launch
                    }
                }
                _state.update {
                    it.copy(isBuffering = false, error = "تعذر الاتصال بمشغل الصوت")
                }
            }
        }
    }

    fun togglePlayPause() {
        val activeController = controller ?: return
        if (_state.value.error != null && _state.value.url.isNotBlank()) {
            activeController.prepare()
            activeController.play()
            _state.update { it.copy(error = null, isBuffering = true) }
            return
        }
        if (activeController.isPlaying) {
            activeController.pause()
        } else {
            activeController.play()
        }
    }

    fun seekTo(positionMs: Long) {
        if (_state.value.type == PlaybackType.RADIO) return
        controller?.seekTo(positionMs.coerceAtLeast(0L))
        _state.update { it.copy(positionMs = positionMs.coerceAtLeast(0L)) }
    }

    fun stop() {
        controller?.stop()
        controller?.clearMediaItems()
        stopProgressUpdates()
        _state.value = NowPlayingState()
    }

    private fun startProgressUpdates() {
        progressJob?.cancel()
        progressJob = scope.launch {
            while (isActive) {
                controller?.let { c ->
                    if (_state.value.type == PlaybackType.SURAH) {
                        _state.update {
                            it.copy(
                                positionMs = c.currentPosition.coerceAtLeast(0L),
                                durationMs = c.duration.takeIf { d -> d > 0L } ?: it.durationMs
                            )
                        }
                    }
                }
                delay(500)
            }
        }
    }

    private fun stopProgressUpdates() {
        progressJob?.cancel()
        progressJob = null
    }

    fun release() {
        stopProgressUpdates()
        controller?.removeListener(playerListener)
        controllerFuture?.let { MediaController.releaseFuture(it) }
        controller = null
    }
}
