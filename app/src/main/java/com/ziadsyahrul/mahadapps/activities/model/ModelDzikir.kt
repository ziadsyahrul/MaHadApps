package com.ziadsyahrul.mahadapps.activities.model

import com.ziadsyahrul.mahadapps.content.itemNumber
import com.ziadsyahrul.mahadapps.content.parseItems

data class ModelDzikir(
    val number: Int,
    val title: String,
    val count: String,
    val arabic: String,
    val latin: String,
    val translation: String,
    val benefit: String,
    val source: String
) {
    companion object {
        fun parse(json: String): List<ModelDzikir> = parseItems(json) { item ->
            ModelDzikir(
                number = item.itemNumber(),
                title = item.getString("title"),
                count = item.getString("count"),
                arabic = item.getString("arabic"),
                latin = item.getString("latin"),
                translation = item.getString("translation"),
                benefit = item.getString("benefit"),
                source = item.getString("source")
            )
        }
    }
}
