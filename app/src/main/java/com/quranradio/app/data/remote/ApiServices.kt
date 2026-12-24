package com.quranradio.app.data.remote

import com.quranradio.app.data.model.AlQuranSurahResponse
import com.quranradio.app.data.model.RadiosResponse
import com.quranradio.app.data.model.RecitersResponse
import com.quranradio.app.data.model.SuwarResponse
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

interface Mp3QuranApiService {
    @GET("api/v3/radios")
    suspend fun getRadios(@Query("language") language: String = "ar"): RadiosResponse

    @GET("api/v3/reciters")
    suspend fun getReciters(@Query("language") language: String = "ar"): RecitersResponse

    @GET("api/v3/suwar")
    suspend fun getSuwar(@Query("language") language: String = "ar"): SuwarResponse
}

interface AlQuranCloudApiService {
    @GET("v1/surah/{number}/quran-uthmani")
    suspend fun getSurahText(@Path("number") surahNumber: Int): AlQuranSurahResponse
}

object NetworkModule {
    private val okHttpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(25, TimeUnit.SECONDS)
            .retryOnConnectionFailure(true)
            .build()
    }

    val mp3QuranApi: Mp3QuranApiService by lazy {
        Retrofit.Builder()
            .baseUrl("https://www.mp3quran.net/")
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(Mp3QuranApiService::class.java)
    }

    val alQuranCloudApi: AlQuranCloudApiService by lazy {
        Retrofit.Builder()
            .baseUrl("https://api.alquran.cloud/")
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(AlQuranCloudApiService::class.java)
    }
}
