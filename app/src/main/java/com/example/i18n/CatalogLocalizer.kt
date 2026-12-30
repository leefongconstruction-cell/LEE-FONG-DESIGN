package com.example.i18n

import com.example.data.FinishOption
import com.example.data.FurnitureCategory
import com.example.data.FurnitureItem
import com.example.data.InteriorStyle
import com.example.data.PackageTier
import com.example.data.RoomStatus
import com.example.data.UnitCategory

data class LocalizedText(
    val en: String,
    val ms: String,
    val zhCn: String,
    val zhTw: String
) {
    fun get(language: AppLanguage): String = when (language) {
        AppLanguage.EN_GB -> en
        AppLanguage.MS -> ms
        AppLanguage.ZH_CN -> zhCn
        AppLanguage.ZH_TW -> zhTw
    }
}

data class LocalizedItemCopy(
    val name: LocalizedText,
    val material: LocalizedText,
    val description: LocalizedText,
    val badge: LocalizedText? = null
)

private fun t(en: String, ms: String, zhCn: String, zhTw: String) =
    LocalizedText(en, ms, zhCn, zhTw)

object CatalogLocalizer {
    fun categoryLabel(category: FurnitureCategory, lang: AppLanguage): String = when (category) {
        FurnitureCategory.ALL -> t("All", "Semua", "全部", "全部")
        FurnitureCategory.SOFA -> t("Sofas", "Sofa", "客厅沙发", "客廳沙發")
        FurnitureCategory.TABLE -> t("Tables", "Meja Kopi", "茶几边几", "茶几邊几")
        FurnitureCategory.CHAIR -> t("Armchairs", "Kerusi Santai", "休闲单椅", "休閒單椅")
        FurnitureCategory.DINING -> t("Dining", "Ruang Makan", "餐桌椅", "餐桌椅")
        FurnitureCategory.STORAGE -> t("Cabinetry", "Kabinet", "柜体收纳", "櫃體收納")
        FurnitureCategory.BED -> t("Bedroom", "Bilik Tidur", "卧室床具", "臥室床具")
        FurnitureCategory.LIGHTING -> t("Lighting", "Lampu", "灯具", "燈具")
        FurnitureCategory.DECOR -> t("Decor & Rugs", "Hiasan", "软装绿植", "軟裝綠植")
    }.get(lang)

    fun styleLabel(style: InteriorStyle, lang: AppLanguage): String = when (style) {
        InteriorStyle.ALL -> t("All Styles", "Semua Gaya", "全部风格", "全部風格")
        InteriorStyle.JAPANDI -> t("Japandi", "Japandi", "原木侘寂", "原木侘寂")
        InteriorStyle.CREAM -> t("Cream Minimal", "Krim Minimalis", "奶油极简", "奶油極簡")
        InteriorStyle.WALNUT -> t("Mid-Century Walnut", "Walnut Klasik", "中古胡桃", "中古胡桃")
        InteriorStyle.NORDIC -> t("Modern Luxe", "Moden Mewah", "现代轻奢", "現代輕奢")
    }.get(lang)

    fun statusLabel(status: RoomStatus, lang: AppLanguage): String = when (status) {
        RoomStatus.PENDING_CLEAR -> t("Pending Clear", "Menunggu AI", "待 AI 清空", "待 AI 清空")
        RoomStatus.CLEARING -> t("AI Clearing…", "Mengosongkan…", "AI 清空中", "AI 清空中")
        RoomStatus.CLEARED -> t("Cleared · Ready", "Kosong · Sedia", "已清空 · 可选配", "已清空 · 可選配")
        RoomStatus.STAGING -> t("AI Staging…", "Menyusun…", "AI 布置中", "AI 佈置中")
        RoomStatus.STAGED -> t("Staged Preview", "Siap Digubah", "已生成搭配", "已生成搭配")
        RoomStatus.CLEAR_FAILED -> t("Clearing Failed", "Gagal Kosong", "清空失败", "清空失敗")
    }.get(lang)

    fun unitCategoryLabel(category: UnitCategory, lang: AppLanguage): String = when (category) {
        UnitCategory.ALL -> t("All", "Semua", "全部", "全部")
        UnitCategory.STUDIO -> t("Studio", "Studio", "Studio", "Studio")
        UnitCategory.ONE_BED -> t("1-Bedroom", "1 Bilik", "一房", "一房")
        UnitCategory.TWO_BED -> t("2-Bedroom", "2 Bilik", "两房", "兩房")
        UnitCategory.THREE_BED -> t("3-Bedroom", "3 Bilik", "三房", "三房")
        UnitCategory.THREE_PLUS_ONE -> t("3+1 Bed", "3+1 Bilik", "3+1 房", "3+1 房")
        UnitCategory.DUPLEX -> t("Duplex", "Duplex", "复式 Duplex", "複式 Duplex")
        UnitCategory.PENTHOUSE -> t("Penthouse", "Penthouse", "顶层 Penthouse", "頂層 Penthouse")
    }.get(lang)

    fun tierTitle(tier: PackageTier, lang: AppLanguage): String = when (tier) {
        PackageTier.RM_30K -> t("RM 30k Essential Package", "Pakej Asas RM 30k", "RM 30k 轻装实用配套", "RM 30k 輕裝實用配套")
        PackageTier.RM_50K -> t("RM 50k Comfort Package", "Pakej Selesa RM 50k", "RM 50k 品质舒适配套", "RM 50k 品質舒適配套")
        PackageTier.RM_100K -> t("RM 100k Signature Package", "Pakej Eksklusif RM 100k", "RM 100k 奢享全屋配套", "RM 100k 奢享全屋配套")
    }.get(lang)

    fun tierSubtitle(tier: PackageTier, lang: AppLanguage): String = when (tier) {
        PackageTier.RM_30K -> t(
            "Ideal for apartments, condos & investment units",
            "Sesuai untuk apartmen, kondominium & unit sewaan",
            "适合公寓 / 小户型 / 投资房整装",
            "適合公寓 / 小戶型 / 投資房整裝"
        )
        PackageTier.RM_50K -> t(
            "Ideal for family homes · upgraded timber & stone",
            "Sesuai untuk rumah keluarga · kayu & batu berkualiti",
            "适合三房家庭 · 实木岩板质感升级",
            "適合三房家庭 · 實木岩板質感升級"
        )
        PackageTier.RM_100K -> t(
            "Full-home flagship for luxury condos & landed homes",
            "Set utama kediaman mewah & rumah bertanah",
            "适合大平层 / 排屋别墅全案旗舰",
            "適合大平層 / 排屋別墅全案旗艦"
        )
    }.get(lang)

    fun tierCoverage(tier: PackageTier, lang: AppLanguage): String = when (tier) {
        PackageTier.RM_30K -> t("Living · Dining · Master Bedroom", "Ruang Tamu · Makan · Bilik Utama", "客厅 · 餐厅 · 主卧", "客廳 · 餐廳 · 主臥")
        PackageTier.RM_50K -> t("Living · Dining · Master · Lighting & Rugs", "Ruang Tamu · Makan · Utama · Lampu", "客厅 · 餐厅 · 主卧 · 软装灯饰", "客廳 · 餐廳 · 主臥 · 軟裝燈飾")
        PackageTier.RM_100K -> t("Living · Dining · Master & Guest · Feature Walls", "Tamu · Makan · Utama & Tetamu · Kabinet", "客厅 · 餐厅 · 主次卧 · 整墙柜与灯饰", "客廳 · 餐廳 · 主次臥 · 整牆櫃與燈飾")
    }.get(lang)

    fun tierBadge(tier: PackageTier, lang: AppLanguage): String = when (tier) {
        PackageTier.RM_30K -> t("Essential", "Asas", "入门整包", "入門整包")
        PackageTier.RM_50K -> t("Most Popular", "Pilihan Utama", "热门首选", "熱門首選")
        PackageTier.RM_100K -> t("Flagship", "Eksklusif", "旗舰全案", "旗艦全案")
    }.get(lang)

    fun presetSubtitle(tier: PackageTier, lang: AppLanguage): String = when (tier) {
        PackageTier.RM_30K -> t("8 curated core pieces for living, dining & master", "8 item teras untuk ruang tamu, makan & bilik utama", "客厅 · 餐厅 · 主卧 8 件整包", "客廳 · 餐廳 · 主臥 8 件整包")
        PackageTier.RM_50K -> t("9 upgraded timber & sintered-stone pieces", "9 item kayu & batu berkualiti tinggi", "实木岩板升级 · 9 件精选全包", "實木岩板升級 · 9 件精選全包")
        PackageTier.RM_100K -> t("10 bespoke flagship pieces across the whole home", "10 item eksklusif menyeluruh kediaman", "大平层/排屋旗舰 · 10 件全案", "大平層/排屋旗艦 · 10 件全案")
    }.get(lang)

    fun finishName(finish: FinishOption, lang: AppLanguage): String =
        finishNames[finish.id]?.get(lang) ?: finish.name

    fun itemName(item: FurnitureItem, lang: AppLanguage): String =
        itemCopy[item.id]?.name?.get(lang) ?: item.name

    fun itemMaterial(item: FurnitureItem, lang: AppLanguage): String =
        itemCopy[item.id]?.material?.get(lang) ?: item.material

    fun itemDescription(item: FurnitureItem, lang: AppLanguage): String =
        itemCopy[item.id]?.description?.get(lang) ?: item.description

    fun itemBadge(item: FurnitureItem, lang: AppLanguage): String? =
        itemCopy[item.id]?.badge?.get(lang) ?: item.badge

    fun itemDimensions(item: FurnitureItem, lang: AppLanguage): String =
        dimensionOverrides[item.id]?.get(lang) ?: item.dimensions

    private val dimensionOverrides: Map<String, LocalizedText> = mapOf(
        "dining_30k_chairs" to t("50 × 49 × 76 cm / ea", "50 × 49 × 76 cm / unit", "50 × 49 × 76 cm / 把", "50 × 49 × 76 cm / 把"),
        "bed_30k_nightstands" to t("45 × 38 × 46 cm / ea", "45 × 38 × 46 cm / unit", "45 × 38 × 46 cm / 个", "45 × 38 × 46 cm / 個"),
        "dining_50k_chairs" to t("54 × 52 × 78 cm / ea", "54 × 52 × 78 cm / unit", "54 × 52 × 78 cm / 把", "54 × 52 × 78 cm / 把"),
        "bed_50k_master" to t("220 × 195 × 100 cm (incl. 2 nightstands)", "220 × 195 × 100 cm (termasuk 2 meja sisi)", "220 × 195 × 100 cm（含双柜）", "220 × 195 × 100 cm（含雙櫃）"),
        "decor_50k_soft" to t("200 × 300 cm rug + pendant & floor lamp", "Permaidani 200×300cm + lampu gantung/lantai", "地毯 200×300cm + 吊灯/落地灯", "地毯 200×300cm + 吊燈/落地燈"),
        "chair_100k_pair" to t("78 × 82 × 75 cm / ea", "78 × 82 × 75 cm / unit", "78 × 82 × 75 cm / 把", "78 × 82 × 75 cm / 把"),
        "table_100k_marble" to t("145 × 80 × 34 cm (incl. side table)", "145 × 80 × 34 cm (termasuk meja sisi)", "145 × 80 × 34 cm（含边几）", "145 × 80 × 34 cm（含邊几）"),
        "storage_100k_tv_wall" to t("360 × 45 × 260 cm (made to measure)", "360 × 45 × 260 cm (tempahan khas)", "360 × 45 × 260 cm（按现场定制）", "360 × 45 × 260 cm（依現場訂製）"),
        "dining_100k_chairs" to t("56 × 55 × 79 cm / ea", "56 × 55 × 79 cm / unit", "56 × 55 × 79 cm / 把", "56 × 55 × 79 cm / 把"),
        "bed_100k_master" to t("228 × 205 × 112 cm (incl. nightstands & bench)", "228 × 205 × 112 cm (meja sisi & bangku)", "228 × 205 × 112 cm（含双柜+长凳）", "228 × 205 × 112 cm（含雙櫃+長凳）"),
        "decor_100k_full" to t("Living + dining + master suite styling", "Hiasan ruang tamu + makan + bilik utama", "全屋客厅+餐厅+主卧陈设", "全屋客廳+餐廳+主臥陳設")
    )

    private val finishNames: Map<String, LocalizedText> = mapOf(
        "oat" to t("Oatmeal", "Oat Lembut", "燕麦奶白", "燕麥奶白"),
        "grey" to t("Warm Grey", "Kelabu Hangat", "浅暖岩灰", "淺暖岩灰"),
        "cream_oak" to t("Cream / Oak", "Krim / Oak", "米白 / 原木", "米白 / 原木"),
        "walnut" to t("Walnut", "Walnut", "胡桃木色", "胡桃木色"),
        "cream" to t("Soft Cream", "Krim Lembut", "奶油米白", "奶油米白"),
        "oak" to t("Natural Oak", "Oak Semula Jadi", "自然橡木", "自然橡木"),
        "natural" to t("Natural Ash", "Ash Asli", "原木清漆", "原木清漆"),
        "black" to t("Matte Black", "Hitam Matte", "哑光黑橡", "啞光黑橡"),
        "navy" to t("Royal Navy", "Biru Navy", "皇家藏蓝", "皇家藏藍"),
        "warm_white" to t("Warm White", "Putih Hangat", "暖哑白", "暖啞白"),
        "wood_mix" to t("Oak & White", "Oak & Putih", "原木拼白", "原木拼白"),
        "taupe" to t("Warm Taupe", "Taupe Hangat", "暖咖灰", "暖咖灰"),
        "cognac" to t("Cognac Leather", "Kulit Cognac", "复古焦糖", "復古焦糖"),
        "travertine" to t("Honed Travertine", "Batu Travertine", "天然米洞石", "天然米洞石"),
        "ivory" to t("Ivory", "Gading", "丝绒象牙白", "絲絨象牙白"),
        "white_marble" to t("Snow Marble", "Marmar Putih", "雪山白岩板", "雪山白岩板"),
        "grey_stone" to t("Charcoal Stone", "Batu Kelabu", "意式灰岩板", "意式灰岩板"),
        "caramel" to t("Caramel", "Karamel", "暖焦糖棕", "暖焦糖棕"),
        "gold_ivory" to t("Brass & Ivory", "Loyang & Gading", "香槟金 / 奶白", "香檳金 / 奶白"),
        "calacatta" to t("Calacatta White", "Calacatta Putih", "鱼肚白石纹", "魚肚白石紋"),
        "walnut_gold" to t("Walnut & Brass", "Walnut & Loyang", "胡桃木 / 暖金灯槽", "胡桃木 / 暖金燈槽"),
        "luxury_white" to t("Luxury White", "Putih Mewah", "奢石雪山白", "奢石雪山白"),
        "obsidian" to t("Obsidian Grey", "Kelabu Obsidian", "云影墨灰", "雲影墨灰"),
        "champagne" to t("Champagne", "Champagne", "香槟驼色", "香檳駝色"),
        "smoke_walnut" to t("Smoked Glass", "Kaca Salai", "茶玻 / 胡桃木", "茶玻 / 胡桃木"),
        "olive" to t("Olive Green", "Hijau Zaitun", "橄榄墨绿", "橄欖墨綠"),
        "brass_cream" to t("Brushed Brass", "Loyang Berus", "暖金 / 奶油砂", "暖金 / 奶油砂")
    )

    private val itemCopy: Map<String, LocalizedItemCopy> = mapOf(
        // RM 30k
        "sofa_30k_main" to LocalizedItemCopy(
            name = t("Cloud Three-Seater Fabric Sofa", "Sofa Fabrik Tiga Tempat Duduk", "云汐三人布艺沙发", "雲汐三人布藝沙發"),
            material = t("Stain-resistant woven fabric & timber frame", "Fabrik tahan kotor & rangka kayu padu", "耐磨猫抓布 + 实木内架", "耐磨貓抓布 + 實木內架"),
            description = t("Clean silhouette with easy-care upholstery, tailored for modern apartments and family lounges.", "Rekaan kemas dengan fabrik mudah dijaga, sesuai untuk apartmen moden.", "线条简约耐看，防污面料好打理，小户型与出租公寓热门主沙发。", "線條簡約耐看，防污面料好打理，小戶型與出租公寓熱門主沙發。"),
            badge = t("30k Core", "Teras 30k", "30k 主件", "30k 主件")
        ),
        "table_30k_coffee" to LocalizedItemCopy(
            name = t("Sculpted Oval Coffee Table", "Meja Kopi Bujur Minimalis", "屿石简约椭圆茶几", "嶼石簡約橢圓茶几"),
            material = t("Matte stone top & white oak legs", "Permukaan batu matte & kaki oak", "哑光石纹板 + 白橡木脚", "啞光石紋板 + 白橡木腳"),
            description = t("Soft rounded edges preserve walkways whilst offering a durable, wipe-clean tabletop.", "Bucu bulat menjimatkan ruang laluan dengan permukaan tahan calar.", "轻盈圆角台面不占过道空间，防水耐刮，轻松搭配各类布艺沙发。", "輕盈圓角檯面不佔過道空間，防水耐刮，輕鬆搭配各類布藝沙發。")
        ),
        "storage_30k_tv" to LocalizedItemCopy(
            name = t("Minimalist Low TV Console", "Kabinet TV Minimalis", "浮影极简电视柜", "浮影極簡電視櫃"),
            material = t("E0 engineered wood & solid timber legs", "Papan E0 mesra alam & kaki kayu", "E0 环保板材 + 实木脚", "E0 環保板材 + 實木腳"),
            description = t("Three handleless drawers conceal cables and media boxes for a tidy focal wall.", "Tiga laci tanpa pemegang menyembunyikan kabel dengan kemas.", "三抽屉隐形拉手设计，收纳路由器与遥控器更整洁。", "三抽屜隱形拉手設計，收納路由器與遙控器更整潔。")
        ),
        "dining_30k_table" to LocalizedItemCopy(
            name = t("Four-Seater Solid Ash Dining Table", "Meja Makan Kayu Empat Kerusi", "晨光四人原木餐桌", "晨光四人原木餐桌"),
            material = t("Rubberwood / solid ash top", "Kayu ash / getah padu", "橡胶木 / 白蜡木直拼", "橡膠木 / 白蠟木直拼"),
            description = t("Compact, welcoming dining table proportioned for daily meals and home working.", "Saiz padat dan kemas untuk makan harian serta ruang kerja.", "尺寸紧凑利落，适合 4 人日常用餐与办公阅读。", "尺寸緊湊俐落，適合 4 人日常用餐與辦公閱讀。")
        ),
        "dining_30k_chairs" to LocalizedItemCopy(
            name = t("Cane Bentwood Dining Chairs (Set of 4)", "Kerusi Makan Rotan (Set 4)", "曲木藤编餐椅（4 把组）", "曲木藤編餐椅（4 把組）"),
            material = t("Bent oak wood & breathable cane back", "Kayu oak lentur & sandaran rotan", "橡木曲木 + 仿藤透气靠背", "橡木曲木 + 仿藤透氣靠背"),
            description = t("Lightweight ergonomic chairs with airy woven backrests for comfortable dining.", "Ringan dan selesa dengan sandaran beranyam yang sejuk.", "轻便耐坐、透气清爽，4 把成组配齐餐厅空间。", "輕便耐坐、透氣清爽，4 把成組配齊餐廳空間。")
        ),
        "bed_30k_master" to LocalizedItemCopy(
            name = t("Upholstered Queen Bed Frame", "Katil Queen Berlapik Fabrik", "云眠 1.8m 软包主卧床架", "雲眠 1.8m 軟包主臥床架"),
            material = t("Performance linen headboard & slatted base", "Kepala katil linen & rangka senyap", "防污亚麻软包 + 静音排骨架", "防污亞麻軟包 + 靜音排骨架"),
            description = t("Softly padded headboard creates a restful sanctuary inside the master bedroom.", "Kepala katil empuk menambah keselesaan ruang tidur utama.", "柔厚软包靠背，舒适承托，让主卧瞬间温柔升级。", "柔厚軟包靠背，舒適承託，讓主臥瞬間溫柔升級。")
        ),
        "bed_30k_nightstands" to LocalizedItemCopy(
            name = t("Twin Bedside Nightstands (Pair)", "Meja Sisi Katil (Sepasang)", "素隅双抽床头柜（一对）", "素隅雙抽床頭櫃（一對）"),
            material = t("Wood veneer with soft-close runners", "Kemasan kayu & rel lembut", "环保木饰面 + 缓冲导轨", "環保木飾面 + 緩衝導軌"),
            description = t("Symmetrical bedside storage keeping evening essentials neatly organised.", "Storan sisi katil kemas untuk keperluan harian anda.", "床头两侧对称搭配，随手收纳日常小物。", "床頭兩側對稱搭配，隨手收納日常小物。")
        ),
        "storage_30k_wardrobe" to LocalizedItemCopy(
            name = t("Four-Door Wardrobe & Mattress Set", "Almari Empat Pintu & Tilam Asas", "主卧定制四门衣柜（含基础床垫）", "主臥訂製四門衣櫃（含基礎床墊）"),
            material = t("Moisture-resistant E0 board & pocket-spring mattress", "Papan E0 kalis lembap & tilam spring", "防潮 E0 颗粒板 + 独立袋装弹簧床垫", "防潮 E0 顆粒板 + 獨立袋裝彈簧床墊"),
            description = t("Complete placeholder sleep and storage bundle ready to swap with partner factory models.", "Set contoh simpanan & tilam yang boleh diganti mengikut model kilang.", "示例整包收纳+睡眠组合，后续可替换为合作家具厂实样尺寸。", "示範整包收納+睡眠組合，後續可替換為合作家具廠實樣尺寸。")
        ),

        // RM 50k
        "sofa_50k_l" to LocalizedItemCopy(
            name = t("L-Shaped Down-Filled Sectional Sofa", "Sofa Sudut Bentuk-L", "栖木 L 型转角羽绒沙发", "棲木 L 型轉角羽絨沙發"),
            material = t("Washed linen fabric & goose-down fill", "Fabrik linen basuh & isian bulu lembut", "高支水洗棉麻 + 鹅绒填充", "高支水洗棉麻 + 鵝絨填充"),
            description = t("Generous chaise lounge with removable covers, anchoring spacious family living areas.", "Ruang rehat luas dengan sarung boleh tanggal untuk seisi keluarga.", "宽敞贵妃躺位搭配可拆洗布套，三房家庭客厅的松弛重心。", "寬敞貴妃躺位搭配可拆洗布套，三房家庭客廳的鬆弛重心。"),
            badge = t("50k Core", "Teras 50k", "50k 主件", "50k 主件")
        ),
        "chair_50k_accent" to LocalizedItemCopy(
            name = t("Walnut & Saddle Leather Armchair", "Kerusi Kulit & Kayu Walnut", "林语胡桃木马鞍皮单椅", "林語胡桃木馬鞍皮單椅"),
            material = t("North American walnut & full-grain leather", "Walnut Amerika Utara & kulit asli", "北美黑胡桃实木 + 头层植鞣皮", "北美黑胡桃實木 + 頭層植鞣皮"),
            description = t("Sculpted solid timber armrests lend quiet mid-century warmth to any corner.", "Tempat letak tangan kayu padu memberi sentuhan mewah klasik.", "手工打磨扶手曲线，提升客厅层次感与质感格调。", "手工打磨扶手曲線，提升客廳層次感與質感格調。"),
            badge = t("Favourite", "Popular", "热门单品", "熱門單品")
        ),
        "table_50k_coffee" to LocalizedItemCopy(
            name = t("Travertine Nesting Coffee Table", "Meja Kopi Batu Travertine", "涟漪天然洞石子母茶几", "漣漪天然洞石子母茶几"),
            material = t("Honed natural travertine & oak drum base", "Batu travertine semula jadi & kayu padu", "天然米洞石 + 实木柱脚", "天然米洞石 + 實木柱腳"),
            description = t("Organic stone texture paired with sculptural timber legs for refined living spaces.", "Tekstur batu asli digandingkan dengan kaki kayu yang teguh.", "雕塑感洞石肌理台面，搭配实木底座沉稳高级。", "雕塑感洞石肌理檯面，搭配實木底座沉穩高級。")
        ),
        "storage_50k_tv" to LocalizedItemCopy(
            name = t("Floating Modern TV Media Console", "Kabinet TV Terapung Moden", "悬空极简客厅电视组合柜", "懸空極簡客廳電視組合櫃"),
            material = t("Matte lacquer doors & concealed LED channel", "Kemasan cat matte & alur lampu LED", "烤漆面板 + 隐藏式灯带槽", "烤漆面板 + 隱藏式燈帶槽"),
            description = t("Wall-hung elegance keeps the floor clear with built-in ambient lighting channels.", "Reka bentuk tergantung nampak ringan dengan laluan kabel tersorok.", "悬空设计视觉轻盈，扫地机自由进出，预留走线与氛围灯槽。", "懸空設計視覺輕盈，掃地機自由進出，預留走線與氛圍燈槽。")
        ),
        "dining_50k_table" to LocalizedItemCopy(
            name = t("Six-Seater Sintered Stone Dining Table", "Meja Makan Batu Sintered 6 Kerusi", "奢白岩板六人餐桌", "奢白岩板六人餐桌"),
            material = t("12mm sintered stone & powder-coated steel", "Batu sintered 12mm & kaki keluli", "12mm 进口岩板 + 碳素钢脚", "12mm 進口岩板 + 碳素鋼腳"),
            description = t("Heat- and scratch-resistant architectural tabletop ideal for family entertaining.", "Tahan panas dan calar serta mudah dibersihkan untuk jamuan keluarga.", "耐高温抗刮擦易清洁，轻松应对六人家庭聚餐。", "耐高溫抗刮擦易清潔，輕鬆應對六人家庭聚餐。")
        ),
        "dining_50k_chairs" to LocalizedItemCopy(
            name = t("Curved Saddle Leather Chairs (Set of 6)", "Kerusi Makan Kulit Melengkung (Set 6)", "鞍皮弧背餐椅（6 把组）", "鞍皮弧背餐椅（6 把組）"),
            material = t("Vegan saddle leather & slim steel legs", "Kulit mikro-serat & kaki keluli hitam", "环保超纤鞍皮 + 黑钢腿", "環保超纖鞍皮 + 黑鋼腿"),
            description = t("Contoured lumbar support upholstered in warm, cohesive tones.", "Sandaran ergonomik melengkung dengan warna yang serasi.", "弧形贴合腰背，色彩温润百搭，成组呈现高级餐厅氛围。", "弧形貼合腰背，色彩溫潤百搭，成組呈現高級餐廳氛圍。")
        ),
        "storage_50k_sideboard" to LocalizedItemCopy(
            name = t("Fluted Rattan Arch Sideboard", "Kabinet Sisi Rotan Klasik", "长风藤编拱门餐边柜", "長風藤編拱門餐邊櫃"),
            material = t("Walnut veneer & hand-woven cane doors", "Venir walnut & pintu rotan tenun tangan", "胡桃木皮 + 手工藤编柜门", "胡桃木皮 + 手工藤編櫃門"),
            description = t("Generous glassware storage doubling as a refined entryway credenza.", "Ruang simpanan luas sesuai juga dijadikan kabinet ruang masuk.", "兼顾酒杯茶具收纳与玄关装饰台面，细节韵味十足。", "兼顧酒杯茶具收納與玄關裝飾檯面，細節韻味十足。")
        ),
        "bed_50k_master" to LocalizedItemCopy(
            name = t("Solid Wood Master Bed & Nightstands", "Katil Utama Kayu & Meja Sisi", "主卧实木软包大床 + 床头柜组", "主臥實木軟包大床 + 床頭櫃組"),
            material = t("Leather headboard & solid ash bed frame", "Kepala katil kulit & rangka kayu ash", "头层真皮靠包 + 白蜡木床架", "頭層真皮靠包 + 白蠟木床架"),
            description = t("Matched master bedroom suite offering quiet stability and tailored luxury.", "Set bilik tidur utama lengkap yang kukuh dan bergaya.", "主卧全套床品框架一次配齐，质感厚实静音稳固。", "主臥全套床品框架一次配齊，質感厚實靜音穩固。")
        ),
        "decor_50k_soft" to LocalizedItemCopy(
            name = t("Brass Lighting & Wool Rug Pack", "Set Lampu Loyang & Permaidani Bulu", "设计师吊灯 + 羊毛地毯软装包", "設計師吊燈 + 羊毛地毯軟裝包"),
            material = t("New Zealand wool blend & brushed brass", "Bulu kambing biri-biri & loyang berus", "新西兰混纺羊毛 + 黄铜玻璃", "紐西蘭混紡羊毛 + 黃銅玻璃"),
            description = t("Includes dining chandelier, warm floor lamp, and a generous 2×3m lounge rug.", "Termasuk lampu gantung, lampu lantai dan permaidani besar.", "含餐厅黄铜吊灯、客厅落地灯及大尺寸客厅地毯。", "含餐廳黃銅吊燈、客廳落地燈及大尺寸客廳地毯。")
        ),

        // RM 100k
        "sofa_100k_modular" to LocalizedItemCopy(
            name = t("Italian Modular Full-Grain Leather Sofa", "Sofa Modular Kulit Mewah Itali", "意式旗舰模块真皮大沙发", "義式旗艦模組真皮大沙發"),
            material = t("Full-grain Italian leather & feather down", "Kulit lembu penuh & isian bulu lembut", "全粒面头层牛皮 + 高回弹羽绒", "全粒面頭層牛皮 + 高回彈羽絨"),
            description = t("Expansive island-style proportions commanding open-plan residences with effortless comfort.", "Saiz besar eksklusif dengan susunan modular yang fleksibel.", "宽阔旗舰尺寸，自由拼搭岛台模块，气场与舒适兼备。", "寬闊旗艦尺寸，自由拼搭島台模組，氣場與舒適兼備。"),
            badge = t("100k Flagship", "Eksklusif 100k", "100k 旗舰", "100k 旗艦")
        ),
        "chair_100k_pair" to LocalizedItemCopy(
            name = t("Sculpted Walnut Lounge Chairs (Pair)", "Kerusi Santai Walnut Eksklusif (Sepasang)", "胡桃木设计师休闲单椅（一对）", "胡桃木設計師休閒單椅（一對）"),
            material = t("Imported walnut & full-aniline saddle leather", "Walnut import & kulit asli premium", "进口黑胡桃 + 全青马鞍皮", "進口黑胡桃 + 全青馬鞍皮"),
            description = t("Matched pair creating a distinguished conversation corner in grand living rooms.", "Sepasang kerusi untuk sudut tetamu mewah di ruang tamu utama.", "双椅对称摆放打造豪宅级会客洽谈角。", "雙椅對稱擺放打造豪宅級會客洽談角。")
        ),
        "table_100k_marble" to LocalizedItemCopy(
            name = t("Marble Coffee & Brass Side Table Set", "Set Meja Kopi Marmar & Sisi Loyang", "天然大理石雕塑茶几与边几组", "天然大理石雕塑茶几與邊几組"),
            material = t("Natural marble/travertine & brushed brass", "Marmar/travertine asli & aksen loyang", "天然洞石/大理石 + 实木黄铜", "天然洞石/大理石 + 實木黃銅"),
            description = t("Gallery-worthy centrepiece uniting veined stone elegance with warm brass accents.", "Set meja tengah elegan dengan gabungan batu semula jadi dan loyang.", "大尺寸艺术感茶几与配套边几，成为客厅视觉焦点。", "大尺寸藝術感茶几與配套邊几，成為客廳視覺焦點。")
        ),
        "storage_100k_tv_wall" to LocalizedItemCopy(
            name = t("Full-Height Fluted Walnut TV Wall", "Sistem Dinding TV Kayu Walnut Penuh", "整墙实木格栅电视收纳系统", "整牆實木格柵電視收納系統"),
            material = t("Fluted walnut panelling & recessed warm LEDs", "Panel walnut bertekstur & lampu LED hangat", "北美胡桃木饰面 + 智能暖光灯带", "北美胡桃木飾面 + 智慧暖光燈帶"),
            description = t("Architectural floor-to-ceiling joinery uniting concealed storage with dramatic lighting.", "Kabinet penuh siling dengan pencahayaan terbina dalam yang eksklusif.", "客厅主墙一站式高定收纳与格栅背景，大气浑然天成。", "客廳主牆一站式高訂收納與格柵背景，大氣渾然天成。")
        ),
        "dining_100k_table" to LocalizedItemCopy(
            name = t("Eight-Seater Flagship Stone Dining Table", "Meja Makan Batu Mewah 8 Kerusi", "旗舰岩板八人长餐桌", "旗艦岩板八人長餐桌"),
            material = t("20mm porcelain slab & architectural brass base", "Batu porcelain 20mm & tapak loyang", "20mm 进口通体岩板 + 黄铜底座", "20mm 進口通體岩板 + 黃銅底座"),
            description = t("Banquet-scale dining centrepiece crafted for hosting family and guests in style.", "Meja makan utama saiz besar untuk jamuan mewah di rumah.", "宴客级大台面，天然石纹通透大气，稳固耐用。", "宴客級大檯面，天然石紋通透大氣，穩固耐用。")
        ),
        "dining_100k_chairs" to LocalizedItemCopy(
            name = t("Italian Velvet-Leather Dining Chairs (Set of 8)", "Kerusi Makan Kulit Mewah (Set 8)", "意式绒皮餐椅（8 把组）", "義式絨皮餐椅（8 把組）"),
            material = t("Calfskin / velvet leather & brushed brass legs", "Kulit premium & kaki loyang berus", "进口小牛皮/科技绒 + 拉丝金脚", "進口小牛皮/科技絨 + 拉絲金腳"),
            description = t("Eight tailored dining chairs delivering enduring comfort and understated glamour.", "Lapan kerusi eksklusif yang selesa dan menawan ruang makan.", "八把高定弧形餐椅，奢华舒适，宴请尽显格调。", "八把高訂弧形餐椅，奢華舒適，宴請盡顯格調。")
        ),
        "storage_100k_bar" to LocalizedItemCopy(
            name = t("Bespoke Smoked-Glass Display Cabinet", "Kabinet Paparan Kaca & Bar Eksklusif", "高定玻璃展示酒柜 / 餐边柜一体", "高訂玻璃展示酒櫃 / 餐邊櫃一體"),
            material = t("Aluminium smoked glass doors & lit timber shelving", "Kaca salai bingkai aluminium & lampu rak", "长虹/灰玻铝框 + 实木层板灯带", "長虹/灰玻鋁框 + 實木層板燈帶"),
            description = t("Illuminated glassware and wine showcase framing the formal dining room.", "Pameran koleksi gelas dan minuman yang menambah nilai estetika.", "优雅陈列收藏酒品与餐具，餐厅视觉升级利器。", "優雅陳列收藏酒品與餐具，餐廳視覺升級利器。")
        ),
        "bed_100k_master" to LocalizedItemCopy(
            name = t("Signature Master Suite Leather Bed Set", "Set Katil Utama Kulit Bertaraf Hotel", "主卧旗舰真皮大床套装", "主臥旗艦真皮大床套裝"),
            material = t("Top-grain leather, solid timber & bench", "Kulit penuh, kayu padu & bangku hujung katil", "头层牛皮 + 实木护墙软包", "頭層牛皮 + 實木護牆軟包"),
            description = t("Five-star hotel suite aesthetic including wide headboard, nightstands, and bed bench.", "Gaya hotel lima bintang lengkap dengan bangku dan meja sisi.", "五星级酒店式宽大床屏搭配床尾凳与双床头柜。", "五星級酒店式寬大床屏搭配床尾凳與雙床頭櫃。")
        ),
        "bed_100k_guest" to LocalizedItemCopy(
            name = t("Guest Queen Bed & Nightstand Suite", "Set Katil & Meja Sisi Bilik Tetamu", "次卧双人床与床头柜套装", "次臥雙人床與床頭櫃套裝"),
            material = t("Solid ash timber & performance linen", "Kayu ash & linen tahan kotor", "白蜡木 + 防污亚麻", "白蠟木 + 防污亞麻"),
            description = t("Calm, welcoming secondary suite harmonised with the home's architectural palette.", "Melengkapkan keselesaan bilik tetamu dengan tema yang serasi.", "兼顾家人与宾客居住舒适度，延续全屋统一美学。", "兼顧家人與賓客居住舒適度，延續全屋統一美學。")
        ),
        "decor_100k_full" to LocalizedItemCopy(
            name = t("Whole-Home Lighting, Rugs & Greenery Pack", "Set Lampu, Permaidani & Hiasan Penuh", "全屋氛围灯具、地毯与绿植陈设", "全屋氛圍燈具、地毯與綠植陳設"),
            material = t("Brushed brass, tufted wool & olive tree planter", "Loyang, permaidani bulu & pokok zaitun", "拉丝黄铜 + 手工羊毛 + 室内橄榄树", "拉絲黃銅 + 手工羊毛 + 室內橄欖樹"),
            description = t("Signature finishing touches unifying light, softness, and biophilic warmth.", "Sentuhan akhir menyeluruh untuk pencahayaan dan suasana hangat.", "含旗舰吊灯、手工大尺寸羊毛地毯与大型仿真橄榄树陶盆。", "含旗艦吊燈、手工大尺寸羊毛地毯與大型仿真橄欖樹陶盆。")
        )
    )
}
