package com.quranradio.app.data.model

import com.google.gson.annotations.SerializedName

// --- MP3Quran API v3 ---

data class RadiosResponse(
    @SerializedName("radios") val radios: List<RadioStation> = emptyList()
)

data class RadioStation(
    @SerializedName("id") val id: Int,
    @SerializedName("name") val name: String,
    @SerializedName("url") val url: String,
    @SerializedName("recent_date") val recentDate: String? = null
)

data class RecitersResponse(
    @SerializedName("reciters") val reciters: List<Reciter> = emptyList()
)

data class Reciter(
    @SerializedName("id") val id: Int,
    @SerializedName("name") val name: String,
    @SerializedName("letter") val letter: String? = null,
    @SerializedName("moshaf") val moshaf: List<Moshaf> = emptyList()
)

data class Moshaf(
    @SerializedName("id") val id: Int,
    @SerializedName("name") val name: String,
    @SerializedName("rewaya_id") val rewayaId: Int = 0,
    @SerializedName("server") val server: String,
    @SerializedName("surah_total") val surahTotal: Int = 0,
    @SerializedName("surah_list") val surahList: String = ""
) {
    fun availableSurahNumbers(): List<Int> =
        surahList.split(",")
            .mapNotNull { it.trim().toIntOrNull() }

    fun audioUrlForSurah(surahNumber: Int): String {
        val base = if (server.endsWith("/")) server else "$server/"
        return "${base}${surahNumber.toString().padStart(3, '0')}.mp3"
    }
}

data class SuwarResponse(
    @SerializedName("suwar") val suwar: List<SurahMeta> = emptyList()
)

data class SurahMeta(
    @SerializedName("id") val id: Int,
    @SerializedName("name") val name: String,
    @SerializedName("start_page") val startPage: Int = 1,
    @SerializedName("end_page") val endPage: Int = 1,
    @SerializedName("makkia") val makkia: Int = 0,
    @SerializedName("type") val type: Int = 0
) {
    val isMakki: Boolean get() = makkia == 1
    val revelationLabel: String get() = if (isMakki) "مكية" else "مدنية"
}

// --- AlQuran Cloud API v1 ---

data class AlQuranSurahResponse(
    @SerializedName("code") val code: Int = 0,
    @SerializedName("status") val status: String = "",
    @SerializedName("data") val data: SurahTextData? = null
)

data class SurahTextData(
    @SerializedName("number") val number: Int,
    @SerializedName("name") val name: String,
    @SerializedName("englishName") val englishName: String = "",
    @SerializedName("revelationType") val revelationType: String = "",
    @SerializedName("numberOfAyahs") val numberOfAyahs: Int = 0,
    @SerializedName("ayahs") val ayahs: List<AyahItem> = emptyList()
)

data class AyahItem(
    @SerializedName("number") val number: Int,
    @SerializedName("text") val text: String,
    @SerializedName("numberInSurah") val numberInSurah: Int,
    @SerializedName("juz") val juz: Int = 1,
    @SerializedName("page") val page: Int = 1
) {
    val cleanText: String get() = text.trimStart('\uFEFF').trim()
}
