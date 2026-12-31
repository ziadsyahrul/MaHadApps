package com.ziadsyahrul.mahadapps.data

import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path

interface ContentApi {
    @GET("manifest")
    suspend fun manifest(): Manifest

    /** JSON mentah, karena disimpan apa adanya di HP. */
    @GET("{collection}")
    suspend fun collection(@Path("collection") name: String): ResponseBody

    companion object {
        /** null jika alamat API belum diisi. */
        fun create(url: String): ContentApi? {
            if (url.isBlank()) return null
            return Retrofit.Builder()
                .baseUrl(url.trimEnd('/') + "/")
                .addConverterFactory(ContentJson.asConverterFactory("application/json".toMediaType()))
                .build()
                .create(ContentApi::class.java)
        }
    }
}
