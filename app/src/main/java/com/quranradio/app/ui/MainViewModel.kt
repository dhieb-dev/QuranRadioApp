package com.quranradio.app.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.quranradio.app.data.local.FavoritesStore
import com.quranradio.app.data.model.Moshaf
import com.quranradio.app.data.model.RadioStation
import com.quranradio.app.data.model.Reciter
import com.quranradio.app.data.model.SurahMeta
import com.quranradio.app.data.model.SurahTextData
import com.quranradio.app.data.repository.QuranRadioRepository
import com.quranradio.app.player.NowPlayingState
import com.quranradio.app.player.PlaybackType
import com.quranradio.app.player.PlayerManager
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class MainUiState(
    val isLoading: Boolean = true,
    val error: String? = null,
    val suwar: List<SurahMeta> = emptyList(),
    val reciters: List<Reciter> = emptyList(),
    val radios: List<RadioStation> = emptyList(),
    val favoriteRadioIds: Set<Int> = emptySet(),
    val showFavoritesOnly: Boolean = false,
    val selectedReciter: Reciter? = null,
    val selectedMoshaf: Moshaf? = null,
    val readerSurah: SurahTextData? = null,
    val isReaderLoading: Boolean = false,
    val readerError: String? = null,
    val readerFontSizeSp: Float = 24f,
    val activePlaylistReciter: Reciter? = null,
    val activePlaylistMoshaf: Moshaf? = null
)

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = QuranRadioRepository()
    private val favoritesStore = FavoritesStore(application)
    val playerManager = PlayerManager(application)

    val playbackState: StateFlow<NowPlayingState> = playerManager.state

    private val _uiState = MutableStateFlow(
        MainUiState(favoriteRadioIds = favoritesStore.getFavoriteRadioIds())
    )
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

    init {
        loadAllData()
    }

    fun loadAllData() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            try {
                val suwarDeferred = async { repository.fetchSuwar() }
                val recitersDeferred = async { repository.fetchReciters() }
                val radiosDeferred = async { repository.fetchRadios() }

                val suwar = suwarDeferred.await()
                val reciters = recitersDeferred.await()
                val radios = radiosDeferred.await()

                val defaultReciter = reciters.firstOrNull { it.name.contains("مشاري") }
                    ?: reciters.firstOrNull { it.name.contains("الحصري") }
                    ?: reciters.firstOrNull()

                _uiState.update {
                    it.copy(
                        isLoading = false,
                        suwar = suwar,
                        reciters = reciters,
                        radios = radios,
                        selectedReciter = it.selectedReciter ?: defaultReciter,
                        selectedMoshaf = it.selectedMoshaf ?: defaultReciter?.moshaf?.firstOrNull()
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        error = "تعذر تحميل البيانات من الخادم. تأكد من اتصال الإنترنت وحاول مجدداً."
                    )
                }
            }
        }
    }

    fun selectReciter(reciter: Reciter) {
        _uiState.update {
            it.copy(
                selectedReciter = reciter,
                selectedMoshaf = reciter.moshaf.firstOrNull()
            )
        }
    }

    fun selectMoshaf(moshaf: Moshaf) {
        _uiState.update { it.copy(selectedMoshaf = moshaf) }
    }

    fun playSurah(surahNumber: Int, reciter: Reciter? = null, moshaf: Moshaf? = null) {
        val state = _uiState.value
        val activeReciter = reciter ?: state.selectedReciter ?: state.reciters.firstOrNull() ?: return
        val activeMoshaf = moshaf ?: state.selectedMoshaf ?: activeReciter.moshaf.firstOrNull() ?: return
        val surahName = state.suwar.firstOrNull { it.id == surahNumber }?.name ?: "سورة رقم $surahNumber"

        _uiState.update {
            it.copy(
                activePlaylistReciter = activeReciter,
                activePlaylistMoshaf = activeMoshaf
            )
        }

        playerManager.playStream(
            title = "سورة $surahName",
            subtitle = "${activeReciter.name} • ${activeMoshaf.name}",
            url = activeMoshaf.audioUrlForSurah(surahNumber),
            type = PlaybackType.SURAH,
            surahNumber = surahNumber
        )
    }

    fun playNextSurah() {
        val current = playbackState.value
        val moshaf = _uiState.value.activePlaylistMoshaf ?: return
        val available = moshaf.availableSurahNumbers()
        val idx = available.indexOf(current.surahNumber ?: return)
        if (idx in 0 until available.lastIndex) {
            playSurah(
                available[idx + 1],
                _uiState.value.activePlaylistReciter,
                moshaf
            )
        }
    }

    fun playPreviousSurah() {
        val current = playbackState.value
        val moshaf = _uiState.value.activePlaylistMoshaf ?: return
        val available = moshaf.availableSurahNumbers()
        val idx = available.indexOf(current.surahNumber ?: return)
        if (idx > 0) {
            playSurah(
                available[idx - 1],
                _uiState.value.activePlaylistReciter,
                moshaf
            )
        }
    }

    fun playRadio(station: RadioStation) {
        playerManager.playStream(
            title = station.name,
            subtitle = "بث إذاعي مباشر",
            url = station.url,
            type = PlaybackType.RADIO
        )
    }

    fun toggleFavoriteRadio(id: Int) {
        val updated = favoritesStore.toggleFavoriteRadio(id)
        _uiState.update { it.copy(favoriteRadioIds = updated) }
    }

    fun toggleFavoritesFilter() {
        _uiState.update { it.copy(showFavoritesOnly = !it.showFavoritesOnly) }
    }

    fun openSurahReader(surahNumber: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isReaderLoading = true, readerError = null) }
            try {
                val data = repository.fetchSurahText(surahNumber)
                _uiState.update { it.copy(isReaderLoading = false, readerSurah = data) }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isReaderLoading = false,
                        readerError = "تعذر تحميل نص السورة. تأكد من اتصال الإنترنت."
                    )
                }
            }
        }
    }

    fun closeSurahReader() {
        _uiState.update { it.copy(readerSurah = null, readerError = null, isReaderLoading = false) }
    }

    fun adjustReaderFontSize(delta: Float) {
        _uiState.update {
            it.copy(readerFontSizeSp = (it.readerFontSizeSp + delta).coerceIn(18f, 38f))
        }
    }

    override fun onCleared() {
        playerManager.release()
        super.onCleared()
    }
}
