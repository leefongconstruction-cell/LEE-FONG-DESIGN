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
                entry.placement?.clamped()?.let { p ->
                    put("posX", p.x.toDouble())
                    put("posY", p.y.toDouble())
                    put("scale", p.scale.toDouble())
                    put("facing", p.facing.name)
                }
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
                    val placement = if (obj.has("posX") && obj.has("posY")) {
                        val facingName = obj.optString("facing", FurnitureFacing.FRONT.name)
                        val facing = runCatching { FurnitureFacing.valueOf(facingName) }
                            .getOrDefault(FurnitureFacing.FRONT)
                        FurniturePlacement(
                            x = obj.optDouble("posX", 0.5).toFloat(),
                            y = obj.optDouble("posY", 0.6).toFloat(),
                            scale = obj.optDouble("scale", 1.0).toFloat(),
                            facing = facing
                        ).clamped()
                    } else {
                        null
                    }
                    add(
                        SelectedBundleItem(
                            item = item,
                            finish = finish,
                            quantity = quantity,
                            placement = placement
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }
}
