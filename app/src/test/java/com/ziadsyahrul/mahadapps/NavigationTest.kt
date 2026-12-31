package com.ziadsyahrul.mahadapps

import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasScrollToNodeAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.ComposeContentTestRule
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import com.ziadsyahrul.mahadapps.data.ContentCollection
import com.ziadsyahrul.mahadapps.data.ContentRepository
import com.ziadsyahrul.mahadapps.data.ContentStore
import com.ziadsyahrul.mahadapps.ui.MahadNavHost
import com.ziadsyahrul.mahadapps.ui.theme.MahadTheme
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File

@RunWith(RobolectricTestRunner::class)
class NavigationTest {
    @get:Rule(order = 0)
    val folder = TemporaryFolder()

    @get:Rule(order = 1)
    val compose: ComposeContentTestRule = createComposeRule()

    private lateinit var store: ContentStore

    @Before
    fun setUp() {
        store = ContentStore(folder.root) { File("src/main/assets/$it").inputStream() }
    }

    private fun start() = compose.setContent {
        MahadTheme { MahadNavHost(ContentRepository(store, api = null, cacheImage = {})) }
    }

    private fun waitFor(text: String) =
        compose.waitUntil(5_000) { compose.onAllNodes(hasText(text)).fetchSemanticsNodes().isNotEmpty() }

    private fun openMenu(label: String) = compose.onNodeWithText(label).performScrollTo().performClick()

    private fun goBack() {
        compose.onNodeWithContentDescription("Kembali").performClick()
        waitFor("Artikel Lainnya")
    }

    @Test
    fun doa_bisaDicariDanDibuka() {
        start()
        openMenu("Doa Harian")
        waitFor("Doa Sebelum Makan")

        compose.onNodeWithText("Cari doa…").performTextInput("sesudah makan")
        compose.waitUntil(5_000) {
            compose.onAllNodes(hasText("Doa Sebelum Makan")).fetchSemanticsNodes().isEmpty()
        }
        val doa = store.load(ContentCollection.Doa).first { it.title == "Doa Sesudah Makan" }
        compose.onNodeWithText(doa.translation).assertDoesNotExist()
        compose.onNodeWithText(doa.title).performClick()
        compose.onNodeWithText(doa.translation).assertExists()

        compose.onNodeWithContentDescription("Hapus pencarian").performClick()
        waitFor("Doa Sebelum Makan")
        compose.onNodeWithText("Cari doa…").performTextInput("zzz")
        waitFor("Doa tidak ditemukan")
        goBack()
    }

    @Test
    fun dzikirPagiDanPetang_menampilkanIsinyaMasingMasing() {
        start()
        openMenu("Dzikir Pagi")
        waitFor("1. Ayat Kursi")
        val list = compose.onNode(hasScrollToNodeAction())
        list.performScrollToNode(hasText("5. Memasuki Pagi", substring = true))
        list.performScrollToNode(hasText("19. ", substring = true))
        goBack()

        openMenu("Dzikir Petang")
        waitFor("1. Ayat Kursi")
        compose.onNode(hasScrollToNodeAction()).performScrollToNode(hasText("5. Memasuki Sore", substring = true))
    }

    @Test
    fun hadits_terbuka() {
        start()
        openMenu("Hadits")
        waitFor("Amalan Bergantung Pada Niat")
        goBack()
    }

    @Test
    fun artikel_terbukaDanBisaKembali() {
        start()
        openMenu("Artikel Lainnya")
        val article = store.load(ContentCollection.Articles).first()
        waitFor(article.title)
        compose.onNodeWithText(article.title).performClick()
        waitFor(article.body)
        compose.onNodeWithContentDescription("Kembali").performClick()
        waitFor("Artikel")
        compose.onNodeWithText("Artikel").assertIsDisplayed()
    }

    @Test
    fun bannerDenganArtikelYangSudahDihapus_membukaDaftarArtikel() {
        store.save(
            ContentCollection.Banners,
            """{"version":"v1","data":[{"id":1,"image_url":"http://server/a.png","article_id":999}]}"""
        )
        start()
        val banner = SemanticsMatcher("banner") {
            it.config.getOrNull(SemanticsActions.OnClick)?.label == "Buka artikel"
        }
        compose.waitUntil(5_000) { compose.onAllNodes(banner).fetchSemanticsNodes().size == 1 }
        compose.onNode(banner).performClick()
        waitFor(store.load(ContentCollection.Articles).first().title)
        goBack()
    }
}
