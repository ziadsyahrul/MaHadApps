package com.ziadsyahrul.mahadapps.content

import com.ziadsyahrul.mahadapps.activities.image.ImageArticle
import com.ziadsyahrul.mahadapps.activities.model.ModelBanner
import com.ziadsyahrul.mahadapps.activities.model.ModelDoa
import com.ziadsyahrul.mahadapps.activities.model.ModelDzikir
import com.ziadsyahrul.mahadapps.activities.model.ModelHadits

/**
 * @property name nama koleksi di API
 * @property asset file JSON bawaan yang dipakai sebelum ada unduhan
 */
class ContentCollection<T> private constructor(
    val name: String,
    val asset: String?,
    val parse: (String) -> List<T>,
    val imageUrls: (List<T>) -> List<String> = { emptyList() }
) {
    companion object {
        val DOA = ContentCollection("doa", "doaharian.json", ModelDoa::parse)
        val HADITS = ContentCollection("hadits", "datahadits.json", ModelHadits::parse)
        val DZIKIR_PAGI = ContentCollection("dzikir-pagi", "dzikirpagi.json", ModelDzikir::parse)
        val DZIKIR_PETANG = ContentCollection("dzikir-petang", "dzikirpetang.json", ModelDzikir::parse)
        val ARTICLES = ContentCollection("articles", "articles.json", ImageArticle::parse) { items ->
            items.mapNotNull { it.imageUrl }
        }
        val BANNERS = ContentCollection("banners", null, ModelBanner::parse) { items ->
            items.map { it.imageUrl }
        }

        val ALL = listOf(DOA, HADITS, DZIKIR_PAGI, DZIKIR_PETANG, ARTICLES, BANNERS)
    }
}
