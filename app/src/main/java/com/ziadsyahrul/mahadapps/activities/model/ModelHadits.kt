package com.ziadsyahrul.mahadapps.activities.model

import com.ziadsyahrul.mahadapps.content.itemNumber
import com.ziadsyahrul.mahadapps.content.parseItems

class ModelHadits {

    var strId: String? = null
    var strTitle: String? = null
    var strArabic: String? = null
    var strTranslation: String? = null

    companion object {
        fun parse(json: String): List<ModelHadits> = parseItems(json) { item ->
            ModelHadits().apply {
                strId = item.itemNumber().toString()
                strTitle = item.getString("title")
                strArabic = item.getString("arabic")
                strTranslation = item.getString("translation")
            }
        }
    }
}
