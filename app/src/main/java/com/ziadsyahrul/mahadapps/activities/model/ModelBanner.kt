package com.ziadsyahrul.mahadapps.activities.model

import com.ziadsyahrul.mahadapps.content.parseItems

data class ModelBanner(val imageUrl: String, val articleId: Int?) {
    companion object {
        fun parse(json: String): List<ModelBanner> = parseItems(json) { item ->
            ModelBanner(
                imageUrl = item.getString("image_url"),
                articleId = if (item.isNull("article_id")) null else item.getInt("article_id")
            )
        }
    }
}
