package com.ziadsyahrul.mahadapps.data

import android.util.Log
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerializationException
import retrofit2.HttpException
import java.io.IOException

class ContentRepository(
    private val store: ContentStore,
    private val api: ContentApi?,
    private val cacheImage: suspend (String) -> Unit,
    private val dispatcher: CoroutineDispatcher = Dispatchers.IO
) {
    /** Bertambah setiap ada koleksi baru tersimpan, supaya layar yang terbuka ikut diperbarui. */
    private val revision = MutableStateFlow(0)

    fun <T> observe(collection: ContentCollection<T>): Flow<List<T>> =
        revision.map { store.load(collection) }.distinctUntilChanged().flowOn(dispatcher)

    /** Mengunduh koleksi yang versinya berubah. Jika gagal, konten yang ada di HP tetap dipakai. */
    suspend fun sync() = withContext(dispatcher) {
        if (api == null) return@withContext
        try {
            val remote = api.manifest().collections
            for (collection in ContentCollection.All) {
                val info = remote[collection.name] ?: continue
                if (info.total == 0 || info.version == store.version(collection)) continue
                if (store.save(collection, api.collection(collection.name).string())) {
                    revision.update { it + 1 }
                }
            }
            for (collection in ContentCollection.All) {
                imageUrls(collection).forEach { cacheImage(it) }
            }
        } catch (e: IOException) {
            Log.w(TAG, "Sinkronisasi gagal", e)
        } catch (e: HttpException) {
            Log.w(TAG, "Server menolak permintaan", e)
        } catch (e: SerializationException) {
            Log.w(TAG, "Respons API tidak dikenali", e)
        }
    }

    private fun <T> imageUrls(collection: ContentCollection<T>): List<String> =
        store.load(collection).mapNotNull(collection.imageUrl)

    private companion object {
        const val TAG = "ContentRepository"
    }
}
