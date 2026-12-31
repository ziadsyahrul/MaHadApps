package com.ziadsyahrul.mahadapps.content

import org.json.JSONObject

/** Membaca bentuk `{"data": [...]}` yang dipakai JSON bawaan aplikasi maupun API. */
fun <T> parseItems(json: String, transform: (JSONObject) -> T): List<T> {
    val data = JSONObject(json).getJSONArray("data")
    return List(data.length()) { transform(data.getJSONObject(it)) }
}

/** Nomor urut untuk ditampilkan. JSON bawaan belum punya `number`, di sana `id` adalah nomor urut. */
fun JSONObject.itemNumber(): Int = if (has("number")) getInt("number") else getInt("id")

fun JSONObject.stringOrNull(name: String): String? =
    if (isNull(name)) null else getString(name).takeIf { it.isNotBlank() }
