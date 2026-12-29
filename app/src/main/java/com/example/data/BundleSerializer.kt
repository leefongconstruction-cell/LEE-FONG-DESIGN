package com.example.data

import org.json.JSONArray
import org.json.JSONObject

object BundleSerializer {
    fun encode(items: List<SelectedBundleItem>): String {
        val array = JSONArray()
        items.forEach { entry ->
            val obj = JSONObject().apply {
                put("itemId", entry.item.id)
                put("finishId", entry.finish.id)
                put("quantity", entry.quantity)
            }
            array.put(obj)
        }
        return array.toString()
    }

    fun decode(json: String): List<SelectedBundleItem> {
        if (json.isBlank()) return emptyList()
        return runCatching {
            val array = JSONArray(json)
            buildList {
                for (i in 0 until array.length()) {
                    val obj = array.optJSONObject(i) ?: continue
                    val itemId = obj.optString("itemId")
                    val finishId = obj.optString("finishId")
                    val quantity = obj.optInt("quantity", 1).coerceAtLeast(1)
                    val item = FurnitureCatalog.findById(itemId) ?: continue
                    val finish = item.finishes.firstOrNull { it.id == finishId }
                        ?: item.finishes.first()
                    add(SelectedBundleItem(item = item, finish = finish, quantity = quantity))
                }
            }
        }.getOrDefault(emptyList())
    }
}
