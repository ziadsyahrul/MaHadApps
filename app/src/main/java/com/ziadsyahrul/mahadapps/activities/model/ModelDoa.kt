package com.ziadsyahrul.mahadapps.activities.model

import com.ziadsyahrul.mahadapps.content.itemNumber
import com.ziadsyahrul.mahadapps.content.parseItems

class ModelDoa {

    var strId: String? = null
    var strTitle: String? = null
    var strArabic: String? = null
    var strLatin: String? = null
    var strTranslation: String? = null

    companion object {
        fun parse(json: String): List<ModelDoa> = parseItems(json) { item ->
            ModelDoa().apply {
                strId = item.itemNumber().toString()
                strTitle = item.getString("title")
                strArabic = item.getString("arabic")
                strLatin = item.getString("latin")
                strTranslation = item.getString("translation")
            }
        }
    }
}
