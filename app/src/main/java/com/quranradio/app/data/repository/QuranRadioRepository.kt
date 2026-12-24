package com.quranradio.app.data.repository

import com.quranradio.app.data.model.RadioStation
import com.quranradio.app.data.model.Reciter
import com.quranradio.app.data.model.SurahMeta
import com.quranradio.app.data.model.SurahTextData
import com.quranradio.app.data.remote.NetworkModule

class QuranRadioRepository {
    private val surahCache = mutableMapOf<Int, SurahTextData>()

    suspend fun fetchSuwar(): List<SurahMeta> =
        NetworkModule.mp3QuranApi.getSuwar("ar").suwar

    suspend fun fetchReciters(): List<Reciter> =
        NetworkModule.mp3QuranApi.getReciters("ar").reciters
            .filter { it.moshaf.isNotEmpty() }

    suspend fun fetchRadios(): List<RadioStation> =
        NetworkModule.mp3QuranApi.getRadios("ar").radios

    suspend fun fetchSurahText(surahNumber: Int): SurahTextData {
        surahCache[surahNumber]?.let { return it }
        val response = NetworkModule.alQuranCloudApi.getSurahText(surahNumber)
        val data = response.data ?: error("تعذر تحميل نص السورة")
        surahCache[surahNumber] = data
        return data
    }
}
