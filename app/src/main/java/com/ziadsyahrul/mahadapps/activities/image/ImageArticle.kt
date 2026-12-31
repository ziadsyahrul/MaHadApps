package com.ziadsyahrul.mahadapps.activities.image

import android.os.Parcelable
import androidx.annotation.DrawableRes
import com.ziadsyahrul.mahadapps.R
import com.ziadsyahrul.mahadapps.content.parseItems
import com.ziadsyahrul.mahadapps.content.stringOrNull
import kotlinx.parcelize.Parcelize

/** [id] bernilai null untuk artikel bawaan aplikasi, karena belum punya identitas di server. */
@Parcelize
data class ImageArticle(
    val id: Int?,
    val imageTitle: String,
    val imageDesc: String,
    @DrawableRes val imageSrc: Int?,
    val imageUrl: String?,
    val sourceName: String?,
    val sourceUrl: String?
) : Parcelable {
    companion object {
        private val BUNDLED_IMAGES = mapOf(
            "img_article1" to R.drawable.img_article1,
            "img_article2" to R.drawable.img_article2,
            "img_article3" to R.drawable.img_article3,
            "img_article4" to R.drawable.img_article4,
            "img_article5" to R.drawable.img_article5,
            "img_article6" to R.drawable.img_article6,
            "img_article7" to R.drawable.img_article7,
            "img_article8" to R.drawable.img_article8,
            "img_article9" to R.drawable.img_article9,
            "img_article10" to R.drawable.img_article10
        )

        fun parse(json: String): List<ImageArticle> = parseItems(json) { item ->
            ImageArticle(
                id = if (item.isNull("id")) null else item.getInt("id"),
                imageTitle = item.getString("title"),
                imageDesc = item.getString("body"),
                imageSrc = BUNDLED_IMAGES[item.stringOrNull("image")],
                imageUrl = item.stringOrNull("image_url"),
                sourceName = item.stringOrNull("source_name"),
                sourceUrl = item.stringOrNull("source_url")
            )
        }
    }
}
