package com.ziadsyahrul.mahadapps

import android.app.Application
import coil3.ImageLoader
import coil3.PlatformContext
import coil3.SingletonImageLoader
import coil3.disk.DiskCache
import coil3.request.CachePolicy
import coil3.request.ImageRequest
import com.ziadsyahrul.mahadapps.data.ContentApi
import com.ziadsyahrul.mahadapps.data.ContentRepository
import com.ziadsyahrul.mahadapps.data.ContentStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import okio.Path.Companion.toOkioPath
import java.io.File

class MahadApplication : Application(), SingletonImageLoader.Factory {

    private val scope = CoroutineScope(SupervisorJob())

    val repository: ContentRepository by lazy {
        ContentRepository(
            store = ContentStore(File(filesDir, "content"), assets::open),
            api = ContentApi.create(BuildConfig.API_URL),
            cacheImage = ::cacheImage
        )
    }

    private var syncJob: Job? = null

    /** Dipanggil setiap aplikasi dibuka. Diabaikan jika sinkronisasi sebelumnya belum selesai. */
    fun syncContent() {
        if (syncJob?.isActive == true) return
        syncJob = scope.launch { repository.sync() }
    }

    /** Disimpan di filesDir, bukan cacheDir, supaya gambar tetap ada saat offline. */
    override fun newImageLoader(context: PlatformContext): ImageLoader =
        ImageLoader.Builder(context)
            .diskCache {
                DiskCache.Builder()
                    .directory(File(filesDir, "images").toOkioPath())
                    .maxSizeBytes(100L * 1024 * 1024)
                    .build()
            }
            .build()

    private suspend fun cacheImage(url: String) {
        val loader = SingletonImageLoader.get(this)
        if (loader.diskCache?.openSnapshot(url)?.use { true } == true) return
        loader.execute(
            ImageRequest.Builder(this)
                .data(url)
                .diskCacheKey(url)
                .memoryCachePolicy(CachePolicy.DISABLED)
                .size(1)
                .build()
        )
    }
}
