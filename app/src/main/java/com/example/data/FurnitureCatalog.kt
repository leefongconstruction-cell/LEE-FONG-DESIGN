package com.example.data

import com.example.R

/**
 * Furniture catalog structured around RM 30k / RM 50k / RM 100k starter packages.
 * Sample items are placeholders and can be replaced directly with the partner factory's real SKUs.
 */
object FurnitureCatalog {
    val items: List<FurnitureItem> = listOf(
        // ============================================================
        // RM 30,000 轻装实用配套 (Total = RM 30,000)
        // ============================================================
        FurnitureItem(
            id = "sofa_30k_main",
            name = "云汐三人布艺沙发",
            tier = PackageTier.RM_30K,
            category = FurnitureCategory.SOFA,
            style = InteriorStyle.CREAM,
            priceRm = 5200,
            dimensions = "220 × 95 × 76 cm",
            material = "耐磨猫抓布 + 实木内架",
            description = "线条简约耐看，防污面料好打理，小户型与出租公寓热门主沙发。",
            promptDescription = "compact modern three-seater fabric sofa on slim oak wood legs",
            finishes = listOf(
                FinishOption("oat", "燕麦奶白", 0xFFF0EAE0, "warm oatmeal beige woven fabric"),
                FinishOption("grey", "浅暖岩灰", 0xFFB8B3AA, "soft warm light grey fabric")
            ),
            imageRes = R.drawable.img_furniture_sofa,
            badge = "30k 主件"
        ),
        FurnitureItem(
            id = "table_30k_coffee",
            name = "屿石简约椭圆茶几",
            tier = PackageTier.RM_30K,
            category = FurnitureCategory.TABLE,
            style = InteriorStyle.JAPANDI,
            priceRm = 1600,
            dimensions = "115 × 62 × 36 cm",
            material = "哑光石纹板 + 白橡木脚",
            description = "轻盈圆角台面不占过道空间，防水耐刮，轻松搭配各类布艺沙发。",
            promptDescription = "minimalist oval coffee table with light stone top and oak wooden legs",
            finishes = listOf(
                FinishOption("cream_oak", "米白 / 原木", 0xFFE6DEC8, "cream matte stone top with light oak legs"),
                FinishOption("walnut", "浅灰 / 胡桃", 0xFF8B6F56, "warm grey stone top with walnut legs")
            ),
            imageRes = R.drawable.img_furniture_table
        ),
        FurnitureItem(
            id = "storage_30k_tv",
            name = "浮影极简电视柜",
            tier = PackageTier.RM_30K,
            category = FurnitureCategory.STORAGE,
            style = InteriorStyle.CREAM,
            priceRm = 2400,
            dimensions = "180 × 38 × 42 cm",
            material = "E0 环保板材 + 实木脚",
            description = "三抽屉隐形拉手设计，收纳路由器与遥控器更整洁。",
            promptDescription = "sleek low-profile minimalist wooden TV media console with clean drawers",
            finishes = listOf(
                FinishOption("cream", "奶油白橡", 0xFFEDE6DA, "warm matte cream and pale oak trim"),
                FinishOption("oak", "自然原木", 0xFFD4B891, "natural oak finish")
            )
        ),
        FurnitureItem(
            id = "dining_30k_table",
            name = "晨光四人原木餐桌",
            tier = PackageTier.RM_30K,
            category = FurnitureCategory.DINING,
            style = InteriorStyle.JAPANDI,
            priceRm = 3200,
            dimensions = "140 × 80 × 75 cm",
            material = "橡胶木 / 白蜡木直拼",
            description = "尺寸紧凑利落，适合 4 人日常用餐与办公阅读。",
            promptDescription = "compact Scandinavian rectangular light solid wood dining table with tapered legs",
            finishes = listOf(
                FinishOption("natural", "原木清漆", 0xFFD9BE95, "natural light ash wood"),
                FinishOption("walnut", "暖胡桃色", 0xFF6B4C35, "warm walnut stained wood")
            )
        ),
        FurnitureItem(
            id = "dining_30k_chairs",
            name = "曲木藤编餐椅（4 把组）",
            tier = PackageTier.RM_30K,
            category = FurnitureCategory.DINING,
            style = InteriorStyle.JAPANDI,
            priceRm = 2600,
            dimensions = "50 × 49 × 76 cm / 把",
            material = "橡木曲木 + 仿藤透气靠背",
            description = "轻便耐坐、透气清爽，4 把成组配齐餐厅空间。",
            promptDescription = "set of four Japandi bentwood dining chairs with woven cane rattan backrests",
            finishes = listOf(
                FinishOption("oak", "自然橡木", 0xFFD0B187, "natural oak with light cane"),
                FinishOption("black", "哑光黑橡", 0xFF33302D, "matte black oak with natural cane")
            )
        ),
        FurnitureItem(
            id = "bed_30k_master",
            name = "云眠 1.8m 软包主卧床架",
            tier = PackageTier.RM_30K,
            category = FurnitureCategory.BED,
            style = InteriorStyle.CREAM,
            priceRm = 5600,
            dimensions = "212 × 188 × 95 cm",
            material = "防污亚麻软包 + 静音排骨架",
            description = "柔厚软包靠背，舒适承托，让主卧瞬间温柔升级。",
            promptDescription = "modern upholstered queen platform bed with soft linen headboard and crisp ivory bedding",
            finishes = listOf(
                FinishOption("oat", "燕麦米灰", 0xFFE5DDD0, "oatmeal beige upholstered bed with white linen bedding"),
                FinishOption("navy", "星夜深蓝", 0xFF283A6E, "deep navy upholstered headboard with cream bedding")
            )
        ),
        FurnitureItem(
            id = "bed_30k_nightstands",
            name = "素隅双抽床头柜（一对）",
            tier = PackageTier.RM_30K,
            category = FurnitureCategory.BED,
            style = InteriorStyle.JAPANDI,
            priceRm = 1800,
            dimensions = "45 × 38 × 46 cm / 个",
            material = "环保木饰面 + 缓冲导轨",
            description = "床头两侧对称搭配，随手收纳日常小物。",
            promptDescription = "pair of minimalist two-drawer wooden bedside nightstands",
            finishes = listOf(
                FinishOption("oak", "浅橡木", 0xFFD6BA92, "natural light oak"),
                FinishOption("cream", "柔雾白", 0xFFF2ECE2, "matte warm cream")
            )
        ),
        FurnitureItem(
            id = "storage_30k_wardrobe",
            name = "主卧定制四门衣柜（含基础床垫）",
            tier = PackageTier.RM_30K,
            category = FurnitureCategory.STORAGE,
            style = InteriorStyle.CREAM,
            priceRm = 7600,
            dimensions = "180 × 58 × 220 cm",
            material = "防潮 E0 颗粒板 + 独立袋装弹簧床垫",
            description = "示例整包收纳+睡眠组合，后续可替换为合作家具厂实样尺寸。",
            promptDescription = "clean floor-to-ceiling matte cream four-door modern minimalist bedroom wardrobe with slim brass handles",
            finishes = listOf(
                FinishOption("warm_white", "暖哑白", 0xFFF2EEE6, "matte warm white minimalist cabinetry"),
                FinishOption("wood_mix", "原木拼白", 0xFFDDC8AE, "light oak wood and matte white combination")
            )
        ),

        // ============================================================
        // RM 50,000 品质舒适配套 (Total = RM 50,000)
        // ============================================================
        FurnitureItem(
            id = "sofa_50k_l",
            name = "栖木 L 型转角羽绒沙发",
            tier = PackageTier.RM_50K,
            category = FurnitureCategory.SOFA,
            style = InteriorStyle.JAPANDI,
            priceRm = 9800,
            dimensions = "290 × 170 × 74 cm",
            material = "高支水洗棉麻 + 鹅绒填充",
            description = "宽敞贵妃躺位搭配可拆洗布套，三房家庭客厅的松弛重心。",
            promptDescription = "generous L-shaped modular sectional down-filled sofa upholstered in textured relaxed linen",
            finishes = listOf(
                FinishOption("cream", "燕麦奶白", 0xFFF1ECE1, "creamy oat white linen"),
                FinishOption("taupe", "暖咖灰", 0xFFA3988C, "warm taupe stone fabric")
            ),
            imageRes = R.drawable.img_furniture_sofa,
            badge = "50k 主件"
        ),
        FurnitureItem(
            id = "chair_50k_accent",
            name = "林语胡桃木马鞍皮单椅",
            tier = PackageTier.RM_50K,
            category = FurnitureCategory.CHAIR,
            style = InteriorStyle.WALNUT,
            priceRm = 3800,
            dimensions = "74 × 80 × 76 cm",
            material = "北美黑胡桃实木 + 头层植鞣皮",
            description = "手工打磨扶手曲线，提升客厅层次感与质感格调。",
            promptDescription = "mid-century modern lounge armchair with rich walnut wood frame and cognac saddle leather cushions",
            finishes = listOf(
                FinishOption("cognac", "复古焦糖", 0xFFB06636, "cognac saddle leather and dark walnut"),
                FinishOption("navy", "绅士藏蓝", 0xFF283A6E, "deep navy leather and walnut frame")
            ),
            imageRes = R.drawable.img_furniture_chair,
            badge = "热门单品"
        ),
        FurnitureItem(
            id = "table_50k_coffee",
            name = "涟漪天然洞石子母茶几",
            tier = PackageTier.RM_50K,
            category = FurnitureCategory.TABLE,
            style = InteriorStyle.JAPANDI,
            priceRm = 2900,
            dimensions = "125 × 72 × 36 cm",
            material = "天然米洞石 + 实木柱脚",
            description = "雕塑感洞石肌理台面，搭配实木底座沉稳高级。",
            promptDescription = "sculptural oval coffee table with honed cream travertine stone top and curved solid white oak legs",
            finishes = listOf(
                FinishOption("travertine", "天然米洞石", 0xFFE6DEC8, "cream travertine top with natural oak legs"),
                FinishOption("walnut", "深胡桃撞石", 0xFF7D5C43, "beige stone top with walnut legs")
            ),
            imageRes = R.drawable.img_furniture_table
        ),
        FurnitureItem(
            id = "storage_50k_tv",
            name = "悬空极简客厅电视组合柜",
            tier = PackageTier.RM_50K,
            category = FurnitureCategory.STORAGE,
            style = InteriorStyle.NORDIC,
            priceRm = 4500,
            dimensions = "240 × 40 × 45 cm",
            material = "烤漆面板 + 隐藏式灯带槽",
            description = "悬空设计视觉轻盈，扫地机自由进出，预留走线与氛围灯槽。",
            promptDescription = "modern floating wide TV media console with clean handleless matte doors and warm wood accent",
            finishes = listOf(
                FinishOption("ivory", "丝绒哑白", 0xFFF2ECE2, "matte ivory lacquer with warm walnut top"),
                FinishOption("walnut", "烟熏胡桃", 0xFF634834, "smoked walnut wood finish")
            )
        ),
        FurnitureItem(
            id = "dining_50k_table",
            name = "奢白岩板六人餐桌",
            tier = PackageTier.RM_50K,
            category = FurnitureCategory.DINING,
            style = InteriorStyle.NORDIC,
            priceRm = 5800,
            dimensions = "180 × 90 × 75 cm",
            material = "12mm 进口岩板 + 碳素钢脚",
            description = "耐高温抗刮擦易清洁，轻松应对六人家庭聚餐。",
            promptDescription = "modern six-seater sintered stone marble-look dining table on sleek sculptural legs",
            finishes = listOf(
                FinishOption("white_marble", "雪山白岩板", 0xFFF3F1ED, "white veined sintered stone top with brushed brass base"),
                FinishOption("grey_stone", "意式灰岩板", 0xFF8C8E92, "grey matte stone top with dark bronze legs")
            )
        ),
        FurnitureItem(
            id = "dining_50k_chairs",
            name = "鞍皮弧背餐椅（6 把组）",
            tier = PackageTier.RM_50K,
            category = FurnitureCategory.DINING,
            style = InteriorStyle.WALNUT,
            priceRm = 4800,
            dimensions = "54 × 52 × 78 cm / 把",
            material = "环保超纤鞍皮 + 黑钢腿",
            description = "弧形贴合腰背，色彩温润百搭，成组呈现高级餐厅氛围。",
            promptDescription = "set of six sleek modern dining chairs upholstered in smooth saddle leather on slim tapered legs",
            finishes = listOf(
                FinishOption("caramel", "暖焦糖棕", 0xFFB87646, "warm caramel saddle leather"),
                FinishOption("taupe", "摩卡灰驼", 0xFF8F8375, "mocha taupe leather")
            )
        ),
        FurnitureItem(
            id = "storage_50k_sideboard",
            name = "长风藤编拱门餐边柜",
            tier = PackageTier.RM_50K,
            category = FurnitureCategory.STORAGE,
            style = InteriorStyle.WALNUT,
            priceRm = 4600,
            dimensions = "160 × 42 × 85 cm",
            material = "胡桃木皮 + 手工藤编柜门",
            description = "兼顾酒杯茶具收纳与玄关装饰台面，细节韵味十足。",
            promptDescription = "wide mid-century sideboard credenza with fluted wood and woven rattan doors",
            finishes = listOf(
                FinishOption("walnut", "暖胡桃木", 0xFF6E4E37, "warm walnut wood with natural rattan"),
                FinishOption("oak", "自然橡木", 0xFFD4B891, "light white oak with natural rattan")
            )
        ),
        FurnitureItem(
            id = "bed_50k_master",
            name = "主卧实木软包大床 + 床头柜组",
            tier = PackageTier.RM_50K,
            category = FurnitureCategory.BED,
            style = InteriorStyle.NORDIC,
            priceRm = 8800,
            dimensions = "220 × 195 × 100 cm（含双柜）",
            material = "头层真皮靠包 + 白蜡木床架",
            description = "主卧全套床品框架一次配齐，质感厚实静音稳固。",
            promptDescription = "upscale modern upholstered king bed with solid wood frame, matching nightstands, and layered neutral linen bedding",
            finishes = listOf(
                FinishOption("cream", "奶油米白", 0xFFEDE6DA, "warm cream leather headboard with oak frame"),
                FinishOption("navy", "皇家藏蓝", 0xFF21346C, "deep navy velvet headboard with brass accent")
            )
        ),
        FurnitureItem(
            id = "decor_50k_soft",
            name = "设计师吊灯 + 羊毛地毯软装包",
            tier = PackageTier.RM_50K,
            category = FurnitureCategory.DECOR,
            style = InteriorStyle.CREAM,
            priceRm = 5000,
            dimensions = "地毯 200×300cm + 吊灯/落地灯",
            material = "新西兰混纺羊毛 + 黄铜玻璃",
            description = "含餐厅黄铜吊灯、客厅落地灯及大尺寸客厅地毯。",
            promptDescription = "large plush ivory wool area rug paired with brushed brass opal glass pendant chandelier and warm rice paper floor lamp",
            finishes = listOf(
                FinishOption("gold_ivory", "香槟金 / 奶白", 0xFFEADCC2, "warm brushed gold lighting and ivory wool rug")
            )
        ),

        // ============================================================
        // RM 100,000 奢享全屋配套 (Total = RM 100,000)
        // ============================================================
        FurnitureItem(
            id = "sofa_100k_modular",
            name = "意式旗舰模块真皮大沙发",
            tier = PackageTier.RM_100K,
            category = FurnitureCategory.SOFA,
            style = InteriorStyle.NORDIC,
            priceRm = 22000,
            dimensions = "340 × 180 × 73 cm",
            material = "全粒面头层牛皮 + 高回弹羽绒",
            description = "宽阔旗舰尺寸，自由拼搭岛台模块，气场与舒适兼备。",
            promptDescription = "luxury Italian oversized modular curved sofa in supple full-grain cream leather with low wide proportions",
            finishes = listOf(
                FinishOption("ivory", "云脂象牙白", 0xFFF4EFE6, "ivory full-grain leather"),
                FinishOption("cognac", "意式焦糖棕", 0xFFA45E32, "rich cognac Italian leather")
            ),
            imageRes = R.drawable.img_furniture_sofa,
            badge = "100k 旗舰"
        ),
        FurnitureItem(
            id = "chair_100k_pair",
            name = "胡桃木设计师休闲单椅（一对）",
            tier = PackageTier.RM_100K,
            category = FurnitureCategory.CHAIR,
            style = InteriorStyle.WALNUT,
            priceRm = 9500,
            dimensions = "78 × 82 × 75 cm / 把",
            material = "进口黑胡桃 + 全青马鞍皮",
            description = "双椅对称摆放打造豪宅级会客洽谈角。",
            promptDescription = "pair of luxury mid-century sculptural walnut wood lounge armchairs in supple cognac leather",
            finishes = listOf(
                FinishOption("cognac", "焦糖马鞍皮", 0xFFB06636, "cognac saddle leather and rich walnut"),
                FinishOption("olive", "橄榄墨绿皮", 0xFF4F5E48, "olive green leather and walnut")
            ),
            imageRes = R.drawable.img_furniture_chair
        ),
        FurnitureItem(
            id = "table_100k_marble",
            name = "天然大理石雕塑茶几与边几组",
            tier = PackageTier.RM_100K,
            category = FurnitureCategory.TABLE,
            style = InteriorStyle.NORDIC,
            priceRm = 7500,
            dimensions = "145 × 80 × 34 cm（含边几）",
            material = "天然洞石/大理石 + 实木黄铜",
            description = "大尺寸艺术感茶几与配套边几，成为客厅视觉焦点。",
            promptDescription = "luxury sculptural marble and travertine coffee table set with matching brass-accented side table",
            finishes = listOf(
                FinishOption("calacatta", "鱼肚白石纹", 0xFFF2EFEA, "Calacatta white marble with subtle brass plinth"),
                FinishOption("travertine", "意式米洞石", 0xFFE6DEC8, "honed travertine stone with dark walnut base")
            ),
            imageRes = R.drawable.img_furniture_table
        ),
        FurnitureItem(
            id = "storage_100k_tv_wall",
            name = "整墙实木格栅电视收纳系统",
            tier = PackageTier.RM_100K,
            category = FurnitureCategory.STORAGE,
            style = InteriorStyle.WALNUT,
            priceRm = 11500,
            dimensions = "360 × 45 × 260 cm（按现场定制）",
            material = "北美胡桃木饰面 + 智能暖光灯带",
            description = "客厅主墙一站式高定收纳与格栅背景，大气浑然天成。",
            promptDescription = "floor-to-ceiling luxury walnut fluted wood TV feature wall with integrated floating media console and warm LED recessed shelving",
            finishes = listOf(
                FinishOption("walnut_gold", "胡桃木 / 暖金灯槽", 0xFF5D4330, "fluted walnut paneling with warm brass accents")
            )
        ),
        FurnitureItem(
            id = "dining_100k_table",
            name = "旗舰岩板八人长餐桌",
            tier = PackageTier.RM_100K,
            category = FurnitureCategory.DINING,
            style = InteriorStyle.NORDIC,
            priceRm = 12500,
            dimensions = "240 × 100 × 75 cm",
            material = "20mm 进口通体岩板 + 黄铜底座",
            description = "宴客级大台面，天然石纹通透大气，稳固耐用。",
            promptDescription = "grand luxury eight-seater marble-veined sintered stone dining table with architectural brushed brass pedestal legs",
            finishes = listOf(
                FinishOption("luxury_white", "奢石雪山白", 0xFFF4F2ED, "luxury white veined stone with brass base"),
                FinishOption("obsidian", "云影墨灰", 0xFF474A50, "dramatic dark grey marble stone with bronze base")
            )
        ),
        FurnitureItem(
            id = "dining_100k_chairs",
            name = "意式绒皮餐椅（8 把组）",
            tier = PackageTier.RM_100K,
            category = FurnitureCategory.DINING,
            style = InteriorStyle.NORDIC,
            priceRm = 9000,
            dimensions = "56 × 55 × 79 cm / 把",
            material = "进口小牛皮/科技绒 + 拉丝金脚",
            description = "八把高定弧形餐椅，奢华舒适，宴请尽显格调。",
            promptDescription = "set of eight luxury curved upholstered leather dining chairs with slim brushed brass legs",
            finishes = listOf(
                FinishOption("champagne", "香槟驼色", 0xFFCDB18B, "champagne taupe leather with brass legs"),
                FinishOption("navy", "深海藏蓝", 0xFF21346C, "deep royal navy velvet-leather with brass legs")
            )
        ),
        FurnitureItem(
            id = "storage_100k_bar",
            name = "高定玻璃展示酒柜 / 餐边柜一体",
            tier = PackageTier.RM_100K,
            category = FurnitureCategory.STORAGE,
            style = InteriorStyle.WALNUT,
            priceRm = 8500,
            dimensions = "220 × 45 × 240 cm",
            material = "长虹/灰玻铝框 + 实木层板灯带",
            description = "优雅陈列收藏酒品与餐具，餐厅视觉升级利器。",
            promptDescription = "built-in luxury dining sideboard with smoked glass display cabinet doors and warm interior LED lighting",
            finishes = listOf(
                FinishOption("smoke_walnut", "茶玻 / 胡桃木", 0xFF564234, "dark walnut with smoked bronze glass and warm lighting")
            )
        ),
        FurnitureItem(
            id = "bed_100k_master",
            name = "主卧旗舰真皮大床套装",
            tier = PackageTier.RM_100K,
            category = FurnitureCategory.BED,
            style = InteriorStyle.NORDIC,
            priceRm = 9500,
            dimensions = "228 × 205 × 112 cm（含双柜+长凳）",
            material = "头层牛皮 + 实木护墙软包",
            description = "五星级酒店式宽大床屏搭配床尾凳与双床头柜。",
            promptDescription = "five-star hotel style luxury king bed with wide padded leather headboard, matching nightstands, upholstered bench, and crisp white bedding",
            finishes = listOf(
                FinishOption("ivory", "香槟奶白", 0xFFF0E9DC, "ivory leather headboard with gold trim"),
                FinishOption("navy", "深邃藏蓝", 0xFF21346C, "royal navy upholstered headboard with brushed gold accents")
            )
        ),
        FurnitureItem(
            id = "bed_100k_guest",
            name = "次卧双人床与床头柜套装",
            tier = PackageTier.RM_100K,
            category = FurnitureCategory.BED,
            style = InteriorStyle.JAPANDI,
            priceRm = 5500,
            dimensions = "212 × 162 × 95 cm",
            material = "白蜡木 + 防污亚麻",
            description = "兼顾家人与宾客居住舒适度，延续全屋统一美学。",
            promptDescription = "serene modern queen guest bedroom bed with warm oak frame and natural beige linen bedding",
            finishes = listOf(
                FinishOption("oat", "燕麦亚麻", 0xFFE3DACB, "warm oat linen with light oak")
            )
        ),
        FurnitureItem(
            id = "decor_100k_full",
            name = "全屋氛围灯具、地毯与绿植陈设",
            tier = PackageTier.RM_100K,
            category = FurnitureCategory.DECOR,
            style = InteriorStyle.NORDIC,
            priceRm = 4500,
            dimensions = "全屋客厅+餐厅+主卧陈设",
            material = "拉丝黄铜 + 手工羊毛 + 室内橄榄树",
            description = "含旗舰吊灯、手工大尺寸羊毛地毯与大型仿真橄榄树陶盆。",
            promptDescription = "designer brushed brass pendant chandelier, large textured wool rug, sculptural floor lamp, and tall potted olive tree",
            finishes = listOf(
                FinishOption("brass_cream", "暖金 / 奶油砂", 0xFFD9BE91, "brushed brass accents with cream wool rug and olive green foliage")
            )
        )
    )

    val presets: List<BundlePreset> = listOf(
        BundlePreset(
            id = "preset_rm30k",
            tier = PackageTier.RM_30K,
            title = "RM 30k 轻装实用配套",
            subtitle = "客厅 · 餐厅 · 主卧 8 件整包",
            style = InteriorStyle.CREAM,
            itemIds = items.filter { it.tier == PackageTier.RM_30K }.map { it.id },
            accentHex = PackageTier.RM_30K.accentHex
        ),
        BundlePreset(
            id = "preset_rm50k",
            tier = PackageTier.RM_50K,
            title = "RM 50k 品质舒适配套",
            subtitle = "实木岩板升级 · 9 件精选全包",
            style = InteriorStyle.WALNUT,
            itemIds = items.filter { it.tier == PackageTier.RM_50K }.map { it.id },
            accentHex = PackageTier.RM_50K.accentHex
        ),
        BundlePreset(
            id = "preset_rm100k",
            tier = PackageTier.RM_100K,
            title = "RM 100k 奢享全屋配套",
            subtitle = "大平层/排屋旗舰 · 10 件全案",
            style = InteriorStyle.NORDIC,
            itemIds = items.filter { it.tier == PackageTier.RM_100K }.map { it.id },
            accentHex = PackageTier.RM_100K.accentHex
        )
    )

    fun itemsForTier(tier: PackageTier): List<FurnitureItem> = items.filter { it.tier == tier }

    fun findById(id: String): FurnitureItem? = items.firstOrNull { it.id == id }
}
