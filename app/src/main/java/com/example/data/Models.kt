package com.example.data

import androidx.annotation.DrawableRes

enum class PackageTier(
    val shortLabel: String,
    val title: String,
    val subtitle: String,
    val budgetRm: Int,
    val roomCoverage: String,
    val badge: String,
    val accentHex: Long
) {
    RM_30K(
        shortLabel = "RM 30k",
        title = "RM 30k 轻装实用配套",
        subtitle = "适合公寓 / 小户型 / 投资房整装",
        budgetRm = 30_000,
        roomCoverage = "客厅 · 餐厅 · 主卧",
        badge = "入门整包",
        accentHex = 0xFFE6ECF7
    ),
    RM_50K(
        shortLabel = "RM 50k",
        title = "RM 50k 品质舒适配套",
        subtitle = "适合三房家庭 · 实木岩板质感升级",
        budgetRm = 50_000,
        roomCoverage = "客厅 · 餐厅 · 主卧 · 软装灯饰",
        badge = "热门首选",
        accentHex = 0xFFF7EBDA
    ),
    RM_100K(
        shortLabel = "RM 100k",
        title = "RM 100k 奢享全屋配套",
        subtitle = "适合大平层 / 排屋别墅全案旗舰",
        budgetRm = 100_000,
        roomCoverage = "客厅 · 餐厅 · 主次卧 · 整墙柜与灯饰",
        badge = "旗舰全案",
        accentHex = 0xFF21346C
    )
}

enum class FurnitureCategory(val label: String) {
    ALL("全部"),
    SOFA("客厅沙发"),
    TABLE("茶几边几"),
    CHAIR("休闲单椅"),
    DINING("餐桌椅"),
    STORAGE("柜体收纳"),
    BED("卧室床具"),
    LIGHTING("灯具"),
    DECOR("软装绿植")
}

enum class InteriorStyle(val label: String) {
    ALL("全部风格"),
    JAPANDI("原木侘寂"),
    CREAM("奶油极简"),
    WALNUT("中古胡桃"),
    NORDIC("现代轻奢")
}

data class FinishOption(
    val id: String,
    val name: String,
    val colorHex: Long,
    val promptDescriptor: String
)

data class FurnitureItem(
    val id: String,
    val name: String,
    val tier: PackageTier,
    val category: FurnitureCategory,
    val style: InteriorStyle,
    val priceRm: Int,
    val dimensions: String,
    val material: String,
    val description: String,
    val promptDescription: String,
    val finishes: List<FinishOption>,
    @DrawableRes val imageRes: Int? = null,
    val badge: String? = null
)

data class BundlePreset(
    val id: String,
    val tier: PackageTier,
    val title: String,
    val subtitle: String,
    val style: InteriorStyle,
    val itemIds: List<String>,
    val accentHex: Long
)

enum class FurnitureFacing(val promptDescriptor: String) {
    FRONT("facing toward the camera / viewer"),
    LEFT("angled / facing toward the left side of the room"),
    RIGHT("angled / facing toward the right side of the room"),
    BACK("facing away from the camera toward the back wall")
}

data class FurniturePlacement(
    val x: Float,
    val y: Float,
    val scale: Float = 1f,
    val facing: FurnitureFacing = FurnitureFacing.FRONT
) {
    fun clamped(): FurniturePlacement = copy(
        x = x.coerceIn(0.08f, 0.92f),
        y = y.coerceIn(0.14f, 0.90f),
        scale = scale.coerceIn(0.6f, 1.4f)
    )

    companion object {
        fun defaultFor(category: FurnitureCategory, index: Int): FurniturePlacement {
            val base = when (category) {
                FurnitureCategory.SOFA -> FurniturePlacement(0.50f, 0.62f, 1.05f, FurnitureFacing.FRONT)
                FurnitureCategory.TABLE -> FurniturePlacement(0.50f, 0.78f, 0.95f, FurnitureFacing.FRONT)
                FurnitureCategory.CHAIR -> FurniturePlacement(0.24f, 0.66f, 0.95f, FurnitureFacing.RIGHT)
                FurnitureCategory.DINING -> FurniturePlacement(0.72f, 0.60f, 1.0f, FurnitureFacing.LEFT)
                FurnitureCategory.STORAGE -> FurniturePlacement(0.50f, 0.36f, 1.0f, FurnitureFacing.FRONT)
                FurnitureCategory.BED -> FurniturePlacement(0.50f, 0.56f, 1.10f, FurnitureFacing.FRONT)
                FurnitureCategory.LIGHTING -> FurniturePlacement(0.22f, 0.34f, 0.90f, FurnitureFacing.FRONT)
                FurnitureCategory.DECOR -> FurniturePlacement(0.80f, 0.44f, 0.90f, FurnitureFacing.FRONT)
                FurnitureCategory.ALL -> FurniturePlacement(0.50f, 0.58f, 1.0f, FurnitureFacing.FRONT)
            }
            val shiftX = ((index % 3) - 1) * 0.08f
            val shiftY = ((index / 3) % 2) * 0.07f
            return base.copy(x = base.x + shiftX, y = base.y + shiftY).clamped()
        }
    }
}

data class SelectedBundleItem(
    val item: FurnitureItem,
    val finish: FinishOption,
    val quantity: Int,
    val placement: FurniturePlacement? = null
) {
    val subtotalRm: Int get() = item.priceRm * quantity
}

enum class RoomStatus(val label: String) {
    PENDING_CLEAR("待 AI 清空"),
    CLEARING("AI 清空中"),
    CLEARED("已清空 · 可选配"),
    STAGING("AI 布置中"),
    STAGED("已生成搭配"),
    CLEAR_FAILED("清空失败")
}

data class StylistAdvice(
    val harmonyScore: Int,
    val headline: String,
    val summary: String,
    val layoutTips: List<String>,
    val lightingTip: String,
    val recommendedItemNames: List<String>
)
