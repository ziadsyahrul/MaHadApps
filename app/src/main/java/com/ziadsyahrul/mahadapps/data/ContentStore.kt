package com.ziadsyahrul.mahadapps.data

import kotlinx.serialization.SerializationException
import java.io.File
import java.io.IOException
import java.io.InputStream

/** Konten yang tersimpan di HP: hasil unduhan terakhir, atau JSON bawaan jika belum ada. */
class ContentStore(private val dir: File, private val openAsset: (String) -> InputStream) {

    fun <T> load(collection: ContentCollection<T>): List<T> {
        downloaded(collection)?.let { return it.data }
        val asset = collection.asset ?: return emptyList()
        return collection.parse(openAsset(asset).bufferedReader().use { it.readText() }).data
    }

    /** Versi hasil unduhan, atau null jika belum ada unduhan yang bisa dibaca. */
    fun version(collection: ContentCollection<*>): String? = downloaded(collection)?.version

    /**
     * Menyimpan respons API. Respons yang rusak atau kosong ditolak, supaya konten
     * yang sudah ada di HP tidak hilang.
     */
    @Throws(IOException::class)
    fun save(collection: ContentCollection<*>, json: String): Boolean {
        if (parseOrNull(collection, json) == null) return false

        // Ditulis ke file sementara dulu, supaya file lama tidak rusak jika aplikasi mati di tengah jalan.
        dir.mkdirs()
        val target = file(collection)
        val temp = File(dir, "${target.name}.tmp")
        temp.writeText(json)
        if (!temp.renameTo(target)) throw IOException("Gagal menyimpan ${target.name}")
        return true
    }

    private fun <T> downloaded(collection: ContentCollection<T>): ContentResponse<T>? = try {
        file(collection).takeIf { it.exists() }?.let { parseOrNull(collection, it.readText()) }
    } catch (e: IOException) {
        null
    }

    private fun <T> parseOrNull(collection: ContentCollection<T>, json: String): ContentResponse<T>? = try {
        collection.parse(json).takeIf { it.data.isNotEmpty() }
    } catch (e: SerializationException) {
        null
    }

    private fun file(collection: ContentCollection<*>) = File(dir, "${collection.name}.json")
}
