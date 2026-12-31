package com.ziadsyahrul.mahadapps.data

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** Bentuk `{"version": ..., "data": [...]}` dari API. JSON bawaan aplikasi tidak punya `version`. */
@Serializable
data class ContentResponse<T>(val version: String? = null, val data: List<T>)

@Serializable
data class Manifest(val collections: Map<String, Info>) {
    @Serializable
    data class Info(val version: String, val total: Int)
}

@Serializable
data class Doa(
    val id: Int,
    private val number: Int? = null,
    val title: String,
    val arabic: String,
    val latin: String,
    val translation: String
) {
    /** Nomor urut untuk ditampilkan. Di JSON bawaan, `id` adalah nomor urut. */
    val displayNumber: Int get() = number ?: id
}

@Serializable
data class Hadits(
    val id: Int,
    private val number: Int? = null,
    val title: String,
    val arabic: String,
    val translation: String
) {
    val displayNumber: Int get() = number ?: id
}

@Serializable
data class Dzikir(
    val id: Int,
    private val number: Int? = null,
    val title: String,
    val count: String,
    val arabic: String,
    val latin: String,
    val translation: String,
    val benefit: String,
    val source: String
) {
    val displayNumber: Int get() = number ?: id
}

@Serializable
data class Article(
    /** null untuk artikel bawaan aplikasi, karena belum punya identitas di server. */
    val id: Int? = null,
    val title: String,
    val body: String,
    /** Nama gambar bawaan aplikasi, misalnya `img_article1`. */
    val image: String? = null,
    @SerialName("image_url") val imageUrl: String? = null,
    @SerialName("source_name") val sourceName: String? = null,
    @SerialName("source_url") val sourceUrl: String? = null
) {
    val key: String get() = id?.toString() ?: "bawaan-$title"
}

@Serializable
data class Banner(
    val id: Int,
    @SerialName("image_url") val imageUrl: String,
    @SerialName("article_id") val articleId: Int? = null
)
