package com.ziadsyahrul.mahadapps

import com.ziadsyahrul.mahadapps.content.ContentCollection
import com.ziadsyahrul.mahadapps.content.ContentStore
import com.ziadsyahrul.mahadapps.content.ContentSync
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File
import java.io.IOException

class ContentSyncTest {
    @get:Rule
    val folder = TemporaryFolder()

    private lateinit var store: ContentStore
    private val server = mutableMapOf<String, String>()
    private val requests = mutableListOf<String>()

    @Before
    fun setUp() {
        store = ContentStore(folder.root) { File("src/main/assets/$it").inputStream() }
    }

    private fun sync() {
        requests.clear()
        ContentSync(API, store) { url ->
            requests += url
            server[url]?.toByteArray() ?: throw IOException("404 $url")
        }.run()
    }

    private fun publish(name: String, version: String, vararg items: String) {
        server["$API/$name"] = """{"version":"$version","data":[${items.joinToString(",")}]}"""
        server["$API/manifest"] =
            """{"collections":{"$name":{"version":"$version","total":${items.size}}}}"""
    }

    private fun doa(title: String) =
        """{"id":77,"number":1,"title":"$title","arabic":"a","latin":"l","translation":"t"}"""

    private fun doaTitles() = store.load(ContentCollection.DOA).map { it.strTitle }

    @Test
    fun belumAdaUnduhan_memakaiKontenBawaan() {
        assertEquals(35, store.load(ContentCollection.DOA).size)
        assertEquals(42, store.load(ContentCollection.HADITS).size)
        assertEquals(0, store.load(ContentCollection.BANNERS).size)
        val articles = store.load(ContentCollection.ARTICLES)
        assertEquals(10, articles.size)
        assertTrue(articles.all { it.id == null && it.imageSrc != null && it.imageDesc.isNotBlank() })
    }

    @Test
    fun kontenBaru_diunduhSekaliLaluDipakai() {
        publish("doa", "v1", doa("Baru"))
        sync()
        assertEquals(listOf("Baru"), doaTitles())
        assertEquals("1", store.load(ContentCollection.DOA).single().strId)

        sync()
        assertEquals(listOf("$API/manifest"), requests)

        publish("doa", "v2", doa("Lebih baru"))
        sync()
        assertEquals(listOf("Lebih baru"), doaTitles())
    }

    @Test
    fun responsRusakAtauKosong_tidakMenghapusKonten() {
        publish("doa", "v1", doa("Baik"))
        sync()

        publish("doa", "v2", """{"title":"tidak lengkap"}""")
        sync()
        assertEquals(listOf("Baik"), doaTitles())

        server["$API/doa"] = "<html>error</html>"
        sync()
        assertEquals(listOf("Baik"), doaTitles())

        publish("doa", "v3")
        sync()
        assertEquals(listOf("Baik"), doaTitles())
    }

    @Test
    fun fileUnduhanRusak_kembaliKeKontenBawaanLaluDiunduhUlang() {
        publish("doa", "v1", doa("Baru"))
        sync()
        File(folder.root, "doa.json").writeText("{rusak")

        assertEquals(35, doaTitles().size)
        assertNull(store.version(ContentCollection.DOA))
        sync()
        assertEquals(listOf("Baru"), doaTitles())
    }

    @Test
    fun gambar_disimpanDanDibersihkan() {
        val old = "http://server/lama.png"
        val new = "http://server/baru.png"
        server[old] = "png"
        publish("banners", "v1", """{"id":1,"image_url":"$old","article_id":null}""")
        sync()
        assertTrue(store.imageUri(old).startsWith("file://"))

        publish("banners", "v2", """{"id":2,"image_url":"$new","article_id":5}""")
        sync()
        assertEquals(new, store.imageUri(new))
        assertFalse(store.hasImage(old))

        server[new] = "png"
        sync()
        assertTrue(store.imageUri(new).startsWith("file://"))
        assertEquals(5, store.load(ContentCollection.BANNERS).single().articleId)
    }

    companion object {
        private const val API = "http://server/api/v1"
    }
}
