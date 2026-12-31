package com.ziadsyahrul.mahadapps

import com.ziadsyahrul.mahadapps.data.ContentApi
import com.ziadsyahrul.mahadapps.data.ContentCollection
import com.ziadsyahrul.mahadapps.data.ContentJson
import com.ziadsyahrul.mahadapps.data.ContentRepository
import com.ziadsyahrul.mahadapps.data.ContentStore
import com.ziadsyahrul.mahadapps.data.Manifest
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import okhttp3.ResponseBody
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File
import java.io.IOException

class ContentRepositoryTest {
    @get:Rule
    val folder = TemporaryFolder()

    private lateinit var store: ContentStore
    private lateinit var repository: ContentRepository
    private val server = mutableMapOf<String, String>()
    private val requests = mutableListOf<String>()
    private val images = mutableListOf<String>()

    private val api = object : ContentApi {
        override suspend fun manifest(): Manifest = ContentJson.decodeFromString(fetch("manifest"))
        override suspend fun collection(name: String): ResponseBody = fetch(name).toResponseBody()

        private fun fetch(name: String): String {
            requests += name
            return server[name] ?: throw IOException("Tidak ada koneksi")
        }
    }

    @Before
    fun setUp() {
        store = ContentStore(folder.root) { File("src/main/assets/$it").inputStream() }
        repository = ContentRepository(store, api, cacheImage = { images += it })
    }

    private fun publish(name: String, version: String, vararg items: String) {
        server[name] = """{"version":"$version","data":[${items.joinToString(",")}]}"""
        server["manifest"] = """{"collections":{"$name":{"version":"$version","total":${items.size}}}}"""
    }

    private fun doa(title: String) =
        """{"id":77,"number":1,"title":"$title","arabic":"a","latin":"l","translation":"t","baru":true}"""

    private suspend fun doaTitles() = repository.observe(ContentCollection.Doa).first().map { it.title }

    @Test
    fun belumAdaUnduhan_memakaiKontenBawaan() = runTest {
        repository.sync()

        assertEquals(35, store.load(ContentCollection.Doa).size)
        assertEquals(42, store.load(ContentCollection.Hadits).size)
        assertEquals(0, store.load(ContentCollection.Banners).size)
        val articles = store.load(ContentCollection.Articles)
        assertEquals(10, articles.map { it.key }.distinct().size)
        assertTrue(articles.all { it.id == null && it.image != null && it.body.isNotBlank() })
    }

    @Test
    fun dzikirBawaan_lengkap() {
        for (collection in listOf(ContentCollection.DzikirPagi, ContentCollection.DzikirPetang)) {
            val items = store.load(collection)
            assertEquals((1..19).toList(), items.map { it.displayNumber })
            assertEquals(19, items.map { it.arabic }.distinct().size)
            items.forEach {
                val texts = listOf(it.title, it.count, it.arabic, it.latin, it.translation, it.benefit, it.source)
                assertTrue(it.title, texts.none(String::isBlank))
            }
        }
        assertTrue(store.load(ContentCollection.DzikirPagi).none { it.arabic.startsWith("أَمْسَيْنَا") })
        assertTrue(store.load(ContentCollection.DzikirPetang).none { it.arabic.startsWith("أَصْبَحْنَا") })
    }

    @Test
    fun kontenBaru_diunduhSekaliLaluDipakai() = runTest {
        publish("doa", "v1", doa("Baru"))
        repository.sync()
        assertEquals(listOf("Baru"), doaTitles())
        assertEquals(1, store.load(ContentCollection.Doa).single().displayNumber)

        requests.clear()
        repository.sync()
        assertEquals(listOf("manifest"), requests)

        publish("doa", "v2", doa("Lebih baru"))
        repository.sync()
        assertEquals(listOf("Lebih baru"), doaTitles())
    }

    @Test
    fun responsRusakAtauKosong_tidakMenghapusKonten() = runTest {
        publish("doa", "v1", doa("Baik"))
        repository.sync()

        publish("doa", "v2", """{"title":"tidak lengkap"}""")
        repository.sync()
        assertEquals(listOf("Baik"), doaTitles())

        server["doa"] = "<html>error</html>"
        repository.sync()
        assertEquals(listOf("Baik"), doaTitles())

        publish("doa", "v3")
        repository.sync()
        assertEquals(listOf("Baik"), doaTitles())

        server["manifest"] = "<html>error</html>"
        repository.sync()
        assertEquals(listOf("Baik"), doaTitles())
    }

    @Test
    fun fileUnduhanRusak_kembaliKeKontenBawaanLaluDiunduhUlang() = runTest {
        publish("doa", "v1", doa("Baru"))
        repository.sync()
        File(folder.root, "doa.json").writeText("{rusak")

        assertEquals(35, store.load(ContentCollection.Doa).size)
        assertNull(store.version(ContentCollection.Doa))
        repository.sync()
        assertEquals(listOf("Baru"), doaTitles())
    }

    @Test
    fun gambarBanner_disimpanUntukOffline() = runTest {
        publish("banners", "v1", """{"id":1,"image_url":"http://server/a.png","article_id":5}""")
        repository.sync()

        assertEquals(listOf("http://server/a.png"), images)
        assertEquals(5, store.load(ContentCollection.Banners).single().articleId)
    }

    @Test
    fun apiBelumDiisi_tidakMelakukanApaApa() = runTest {
        assertNull(ContentApi.create(""))
        ContentRepository(store, api = null, cacheImage = {}).sync()
        assertEquals(35, store.load(ContentCollection.Doa).size)
    }
}
