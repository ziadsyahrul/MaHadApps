package com.ziadsyahrul.mahadapps.content

import android.content.Context
import android.widget.ImageView
import com.squareup.picasso.Picasso
import com.ziadsyahrul.mahadapps.R
import com.ziadsyahrul.mahadapps.activities.image.ImageArticle
import org.json.JSONException
import org.json.JSONObject
import java.io.File
import java.io.IOException
import java.io.InputStream
import java.security.MessageDigest

/** Konten yang tersimpan di HP: hasil unduhan terakhir, atau JSON bawaan jika belum ada. */
class ContentStore(private val dir: File, private val openAsset: (String) -> InputStream) {

    private val imageDir = File(dir, "images")

    fun <T> load(collection: ContentCollection<T>): List<T> {
        downloaded(collection)?.let { return it }
        val asset = collection.asset ?: return emptyList()
        return collection.parse(openAsset(asset).bufferedReader().use { it.readText() })
    }

    /** Versi hasil unduhan, atau null jika belum ada unduhan yang bisa dibaca. */
    fun version(collection: ContentCollection<*>): String? {
        if (downloaded(collection) == null) return null
        return JSONObject(file(collection).readText()).stringOrNull("version")
    }

    /**
     * Menyimpan respons API. Respons yang rusak atau kosong ditolak, supaya konten
     * yang sudah ada di HP tidak hilang.
     */
    fun save(collection: ContentCollection<*>, json: String): Boolean {
        try {
            if (collection.parse(json).isEmpty()) return false
        } catch (e: JSONException) {
            return false
        }
        write(file(collection), json.toByteArray())
        return true
    }

    fun imageUrls(): Set<String> = ContentCollection.ALL.flatMap { imageUrls(it) }.toSet()

    fun hasImage(url: String): Boolean = imageFile(url).exists()

    fun saveImage(url: String, bytes: ByteArray) = write(imageFile(url), bytes)

    fun deleteImagesExcept(urls: Set<String>) {
        val used = urls.map { imageFile(it).name }.toSet()
        imageDir.listFiles()?.filter { it.name !in used }?.forEach { it.delete() }
    }

    /** Alamat gambar di HP jika sudah diunduh, atau alamat aslinya di server. */
    fun imageUri(url: String): String =
        imageFile(url).takeIf { it.exists() }?.let { "file://${it.absolutePath}" } ?: url

    fun showImage(article: ImageArticle, view: ImageView) {
        Picasso.get().cancelRequest(view)
        when {
            article.imageUrl != null -> Picasso.get()
                .load(imageUri(article.imageUrl))
                .placeholder(R.drawable.ic_baseline_broken_image)
                .error(R.drawable.ic_baseline_broken_image)
                .fit()
                .centerCrop()
                .into(view)
            else -> view.setImageResource(article.imageSrc ?: R.drawable.ic_baseline_broken_image)
        }
    }

    private fun <T> imageUrls(collection: ContentCollection<T>): List<String> =
        collection.imageUrls(load(collection))

    private fun <T> downloaded(collection: ContentCollection<T>): List<T>? = try {
        file(collection).takeIf { it.exists() }
            ?.let { collection.parse(it.readText()) }
            ?.takeIf { it.isNotEmpty() }
    } catch (e: JSONException) {
        null
    } catch (e: IOException) {
        null
    }

    private fun file(collection: ContentCollection<*>) = File(dir, "${collection.name}.json")

    private fun imageFile(url: String): File {
        val hash = MessageDigest.getInstance("SHA-256").digest(url.toByteArray())
        return File(imageDir, hash.joinToString("") { "%02x".format(it) })
    }

    /** Ditulis ke file sementara dulu, supaya file lama tidak rusak jika aplikasi mati di tengah jalan. */
    private fun write(target: File, bytes: ByteArray) {
        target.parentFile?.mkdirs()
        val temp = File(target.parentFile, "${target.name}.tmp")
        temp.writeBytes(bytes)
        if (!temp.renameTo(target)) throw IOException("Gagal menyimpan ${target.name}")
    }

    companion object {
        fun get(context: Context): ContentStore {
            val app = context.applicationContext
            return ContentStore(File(app.filesDir, "content"), app.assets::open)
        }
    }
}
