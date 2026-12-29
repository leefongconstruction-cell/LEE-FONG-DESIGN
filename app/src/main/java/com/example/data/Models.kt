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

data class SelectedBundleItem(
    val item: FurnitureItem,
    val finish: FinishOption,
    val quantity: Int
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
