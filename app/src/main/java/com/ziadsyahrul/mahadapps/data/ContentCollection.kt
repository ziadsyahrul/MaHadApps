package com.ziadsyahrul.mahadapps.data

import kotlinx.serialization.KSerializer
import kotlinx.serialization.json.Json

val ContentJson = Json { ignoreUnknownKeys = true }

/**
 * @property name nama koleksi di API
 * @property asset file JSON bawaan yang dipakai sebelum ada unduhan
 */
class ContentCollection<T> private constructor(
    val name: String,
    val asset: String?,
    itemSerializer: KSerializer<T>,
    val imageUrl: (T) -> String? = { null }
) {
    private val serializer = ContentResponse.serializer(itemSerializer)

    fun parse(json: String): ContentResponse<T> = ContentJson.decodeFromString(serializer, json)

    companion object {
        val Doa = ContentCollection("doa", "doaharian.json", com.ziadsyahrul.mahadapps.data.Doa.serializer())
        val Hadits = ContentCollection("hadits", "datahadits.json", com.ziadsyahrul.mahadapps.data.Hadits.serializer())
        val DzikirPagi = ContentCollection("dzikir-pagi", "dzikirpagi.json", Dzikir.serializer())
        val DzikirPetang = ContentCollection("dzikir-petang", "dzikirpetang.json", Dzikir.serializer())
        val Articles = ContentCollection("articles", "articles.json", Article.serializer()) { it.imageUrl }
        val Banners = ContentCollection("banners", null, Banner.serializer()) { it.imageUrl }

        val All = listOf(Doa, Hadits, DzikirPagi, DzikirPetang, Articles, Banners)
    }
}
