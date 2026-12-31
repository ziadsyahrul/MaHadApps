package com.ziadsyahrul.mahadapps.content

import android.content.Context
import android.util.Log
import com.ziadsyahrul.mahadapps.BuildConfig
import org.json.JSONException
import org.json.JSONObject
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.Executors

/** Memperbarui [store] dari API. Hanya koleksi yang versinya berubah yang diunduh. */
class ContentSync(
    private val apiUrl: String,
    private val store: ContentStore,
    private val download: (String) -> ByteArray = ::httpGet
) {
    @Throws(IOException::class, JSONException::class)
    fun run() {
        val remote = JSONObject(download("$apiUrl/manifest").decodeToString()).getJSONObject("collections")

        for (collection in ContentCollection.ALL) {
            val info = remote.optJSONObject(collection.name) ?: continue
            if (info.getInt("total") == 0 || info.getString("version") == store.version(collection)) continue
            store.save(collection, download("$apiUrl/${collection.name}").decodeToString())
        }

        val images = store.imageUrls()
        for (url in images.filterNot(store::hasImage)) {
            try {
                store.saveImage(url, download(url))
            } catch (e: IOException) {
                Log.w(TAG, "Gambar gagal diunduh, dicoba lagi nanti: $url", e)
            }
        }
        store.deleteImagesExcept(images)
    }

    companion object {
        private const val TAG = "ContentSync"
        private const val TIMEOUT_MS = 10_000
        private val executor = Executors.newSingleThreadExecutor()

        /** Berjalan di latar belakang. Jika gagal, aplikasi tetap memakai konten yang ada di HP. */
        fun start(context: Context) {
            val apiUrl = BuildConfig.API_URL.trimEnd('/')
            if (apiUrl.isEmpty()) return

            val sync = ContentSync(apiUrl, ContentStore.get(context))
            executor.execute {
                try {
                    sync.run()
                } catch (e: IOException) {
                    Log.w(TAG, "Sinkronisasi gagal", e)
                } catch (e: JSONException) {
                    Log.w(TAG, "Respons API tidak dikenali", e)
                }
            }
        }

        private fun httpGet(url: String): ByteArray {
            val connection = URL(url).openConnection() as HttpURLConnection
            try {
                connection.connectTimeout = TIMEOUT_MS
                connection.readTimeout = TIMEOUT_MS
                connection.setRequestProperty("Accept", "application/json, image/*")
                if (connection.responseCode != HttpURLConnection.HTTP_OK) {
                    throw IOException("HTTP ${connection.responseCode}: $url")
                }
                return connection.inputStream.use { it.readBytes() }
            } finally {
                connection.disconnect()
            }
        }
    }
}
