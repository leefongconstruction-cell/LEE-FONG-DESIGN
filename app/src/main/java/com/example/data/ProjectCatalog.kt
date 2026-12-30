package com.example.data

enum class UnitCategory {
    ALL,
    STUDIO,
    ONE_BED,
    TWO_BED,
    THREE_BED,
    THREE_PLUS_ONE,
    DUPLEX,
    PENTHOUSE
}

data class PropertyProject(
    val id: String,
    val indexNumber: Int,
    val name: String
)

data class ProjectUnitType(
    val id: String,
    val projectId: String,
    val category: UnitCategory,
    val unitType: String,
    val subType: String,
    val bedrooms: String,
    val bathrooms: Int,
    val areaSqft: Int,
    val level: String
) {
    val displayName: String
        get() = if (subType.isNotBlank()) "$unitType · $subType" else unitType
}

object ProjectCatalog {
    val projects: List<PropertyProject> = listOf(
        PropertyProject(
            id = "onyx",
            indexNumber = 1,
            name = "ONYX"
        )
    )

    val onyxUnits: List<ProjectUnitType> = listOf(
        ProjectUnitType("onyx_studio_a1", "onyx", UnitCategory.STUDIO, "STUDIO", "Type A1", "1", 1, 646, "Level 15"),
        ProjectUnitType("onyx_studio_a2", "onyx", UnitCategory.STUDIO, "STUDIO", "Type A2", "1", 1, 527, "Level 16"),
        ProjectUnitType("onyx_1b_a", "onyx", UnitCategory.ONE_BED, "1B-A", "", "1", 1, 581, "Level 7~17"),
        ProjectUnitType("onyx_1b_b_oku", "onyx", UnitCategory.ONE_BED, "1B-B (OKU)", "", "1", 1, 581, "Level 6~8"),
        ProjectUnitType("onyx_2b_a1", "onyx", UnitCategory.TWO_BED, "2B-A", "Type A1", "2", 2, 667, "Level 6~17"),
        ProjectUnitType("onyx_2b_a2", "onyx", UnitCategory.TWO_BED, "2B-A", "Type A2", "2", 2, 743, "Terrace Level 5"),
        ProjectUnitType("onyx_2b_a3", "onyx", UnitCategory.TWO_BED, "2B-A", "Type A3", "2", 2, 775, "Terrace Level 5"),
        ProjectUnitType("onyx_2b_a4", "onyx", UnitCategory.TWO_BED, "2B-A", "Type A4", "2", 2, 829, "Terrace Level 5"),
        ProjectUnitType("onyx_2b_b1", "onyx", UnitCategory.TWO_BED, "2B-B", "Type B1", "2", 2, 807, "Level 16"),
        ProjectUnitType("onyx_2b_b2", "onyx", UnitCategory.TWO_BED, "2B-B", "Type B2", "2", 2, 1001, "Level 15"),
        ProjectUnitType("onyx_3b_a1", "onyx", UnitCategory.THREE_BED, "3B-A", "Type A1", "3", 2, 990, "Level 6~16"),
        ProjectUnitType("onyx_3b_a2", "onyx", UnitCategory.THREE_BED, "3B-A", "Type A2", "3", 2, 1184, "Terrace Level 5"),
        ProjectUnitType("onyx_3b_a3", "onyx", UnitCategory.THREE_BED, "3B-A", "Type A3", "3", 2, 1281, "Terrace Level 5"),
        ProjectUnitType("onyx_3b_b1", "onyx", UnitCategory.THREE_BED, "3B-B", "Type B1", "3", 2, 1141, "Level 12~15"),
        ProjectUnitType("onyx_3b_b2", "onyx", UnitCategory.THREE_BED, "3B-B", "Type B2", "3", 2, 1346, "Level 11"),
        ProjectUnitType("onyx_3b_b3", "onyx", UnitCategory.THREE_BED, "3B-B", "Type B3", "3", 2, 1324, "Level 12"),
        ProjectUnitType("onyx_3b_c1", "onyx", UnitCategory.THREE_BED, "3B-C", "Type C1", "3", 2, 1249, "Level 6~13"),
        ProjectUnitType("onyx_3b_c2", "onyx", UnitCategory.THREE_BED, "3B-C", "Type C2", "3", 2, 1701, "Terrace Level 5"),
        ProjectUnitType("onyx_3b_d1", "onyx", UnitCategory.THREE_BED, "3B-D", "Type D1", "3", 2, 1184, "Level 6~8"),
        ProjectUnitType("onyx_3b_d2", "onyx", UnitCategory.THREE_BED, "3B-D", "Type D2", "3", 2, 1238, "Level 8~14"),
        ProjectUnitType("onyx_3b_d3", "onyx", UnitCategory.THREE_BED, "3B-D", "Type D3", "3", 2, 1485, "Terrace Level 5"),
        ProjectUnitType("onyx_3b_e1", "onyx", UnitCategory.THREE_PLUS_ONE, "3B-E", "Type E1", "3+1", 2, 1625, "Level 16"),
        ProjectUnitType("onyx_3b_e2", "onyx", UnitCategory.THREE_PLUS_ONE, "3B-E", "Type E2", "3+1", 2, 1787, "Level 15"),
        ProjectUnitType("onyx_3b_f1", "onyx", UnitCategory.THREE_BED, "3B-F", "Type F1", "3", 2, 1313, "Level 6~11"),
        ProjectUnitType("onyx_3b_f2", "onyx", UnitCategory.THREE_BED, "3B-F", "Type F2", "3", 2, 1873, "Terrace Level 5"),
        ProjectUnitType("onyx_3b_f3", "onyx", UnitCategory.THREE_BED, "3B-F", "Type F3", "3", 2, 1948, "Terrace Level 5"),
        ProjectUnitType("onyx_3b_f4", "onyx", UnitCategory.THREE_BED, "3B-F", "Type F4", "3", 2, 1938, "Terrace Level 5"),
        ProjectUnitType("onyx_3b_g", "onyx", UnitCategory.THREE_PLUS_ONE, "3B-G", "", "3+1", 2, 1819, "Level 16"),
        ProjectUnitType("onyx_3b_h1", "onyx", UnitCategory.THREE_PLUS_ONE, "3B-H", "Type H1", "3+1", 2, 1636, "Level 15~17"),
        ProjectUnitType("onyx_3b_h2", "onyx", UnitCategory.THREE_PLUS_ONE, "3B-H", "Type H2", "3+1", 2, 1744, "Level 14"),
        ProjectUnitType("onyx_3b_i", "onyx", UnitCategory.THREE_BED, "3B-i", "", "3", 2, 1346, "Level 15"),
        ProjectUnitType("onyx_3b_j", "onyx", UnitCategory.THREE_BED, "3B-J", "", "3", 2, 1141, "Level 16"),
        ProjectUnitType("onyx_duplex_f", "onyx", UnitCategory.DUPLEX, "DUPLEX F", "", "2", 2, 1195, "Level 17 & Level 17A"),
        ProjectUnitType("onyx_penthouse_a", "onyx", UnitCategory.PENTHOUSE, "PENTHOUSE A", "", "4+1", 4, 2766, "Level 17 & Level 17A"),
        ProjectUnitType("onyx_penthouse_a_plus", "onyx", UnitCategory.PENTHOUSE, "PENTHOUSE A+ (LIFT)", "", "5+1", 5, 4004, "Level 17 & Level 17A"),
        ProjectUnitType("onyx_penthouse_b", "onyx", UnitCategory.PENTHOUSE, "PENTHOUSE B", "", "3+1", 4, 2713, "Level 17 & Level 17A"),
        ProjectUnitType("onyx_penthouse_c", "onyx", UnitCategory.PENTHOUSE, "PENTHOUSE C", "", "3+1", 4, 2164, "Level 17 & Level 17A"),
        ProjectUnitType("onyx_penthouse_d", "onyx", UnitCategory.PENTHOUSE, "PENTHOUSE D", "", "4+1", 4, 2325, "Level 17 & Level 17A"),
        ProjectUnitType("onyx_penthouse_e", "onyx", UnitCategory.PENTHOUSE, "PENTHOUSE E", "", "3+1", 4, 2174, "Level 17 & Level 17A")
    )

    fun findById(id: String?): PropertyProject? =
        projects.firstOrNull { it.id == id }

    fun unitsForProject(projectId: String): List<ProjectUnitType> = when (projectId) {
        "onyx" -> onyxUnits
        else -> emptyList()
    }

    fun findUnitById(unitId: String?): ProjectUnitType? =
        onyxUnits.firstOrNull { it.id == unitId }
}
