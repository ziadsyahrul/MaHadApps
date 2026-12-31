package com.ziadsyahrul.mahadapps

import com.ziadsyahrul.mahadapps.activities.model.ModelDzikir
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class DzikirDataTest {
    private fun load(name: String) = ModelDzikir.parse(File("src/main/assets/$name").readText())

    private fun assertComplete(items: List<ModelDzikir>) {
        assertEquals(19, items.size)
        assertEquals((1..19).toList(), items.map { it.number })
        assertEquals(19, items.map { it.arabic }.distinct().size)
        items.forEach {
            assertTrue(it.title, listOf(it.title, it.count, it.arabic, it.latin, it.translation, it.benefit, it.source).none(String::isBlank))
        }
    }

    @Test
    fun dzikirPagi_isComplete() {
        val items = load("dzikirpagi.json")
        assertComplete(items)
        assertTrue(items.none { it.arabic.startsWith("أَمْسَيْنَا") })
    }

    @Test
    fun dzikirPetang_isComplete() {
        val items = load("dzikirpetang.json")
        assertComplete(items)
        assertTrue(items.none { it.arabic.startsWith("أَصْبَحْنَا") })
    }
}
