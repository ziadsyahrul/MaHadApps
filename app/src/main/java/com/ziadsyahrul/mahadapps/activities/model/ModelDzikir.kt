package com.ziadsyahrul.mahadapps.activities.model

import android.content.res.AssetManager
import org.json.JSONObject

data class ModelDzikir(
    val id: Int,
    val title: String,
    val count: String,
    val arabic: String,
    val latin: String,
    val translation: String,
    val benefit: String,
    val source: String
) {
    companion object {
        fun load(assets: AssetManager, fileName: String): List<ModelDzikir> =
            parse(assets.open(fileName).bufferedReader().use { it.readText() })

        fun parse(json: String): List<ModelDzikir> {
            val data = JSONObject(json).getJSONArray("data")
            return List(data.length()) { i ->
                val item = data.getJSONObject(i)
                ModelDzikir(
                    id = item.getInt("id"),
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
}
