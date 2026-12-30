package com.stepan.stepball.model

import androidx.compose.ui.graphics.Color

/**
 * 5 progressive Stadium tiers in StepHub's Build Your Own Club / Stadium mode.
 */
enum class StadiumTier(
    val level: Int,
    val title: String,
    val subtitle: String,
    val capacity: Int,
    val upgradeCostCoins: Int,
    val matchdayIncomeCoins: Int,
    val defaultStadiumName: String
) {
    SUNDAY_LEAGUE(
        level = 0,
        title = "Sunday-League Pitch",
        subtitle = "Dusty touchlines, wooden posts & park benches",
        capacity = 150,
        upgradeCostCoins = 0,
        matchdayIncomeCoins = 30,
        defaultStadiumName = "Muddy Meadow Park"
    ),
    WOODEN_STANDS(
        level = 1,
        title = "Wooden Grandstand",
        subtitle = "Freshly mowed turf & timber terrace stand",
        capacity = 2_500,
        upgradeCostCoins = 120,
        matchdayIncomeCoins = 60,
        defaultStadiumName = "Timber Terrace Ground"
    ),
    FLOODLIT_GROUND(
        level = 2,
        title = "Floodlit Town Ground",
        subtitle = "4 steel floodlight pylons & covered twin stands",
        capacity = 12_000,
        upgradeCostCoins = 280,
        matchdayIncomeCoins = 110,
        defaultStadiumName = "Floodlight Park"
    ),
    EUROPEAN_BOWL(
        level = 3,
        title = "European Bowl",
        subtitle = "Double-tier wrap-around bowl & glowing LED boards",
        capacity = 45_000,
        upgradeCostCoins = 550,
        matchdayIncomeCoins = 180,
        defaultStadiumName = "Continental Bowl"
    ),
    ICONIC_ARENA(
        level = 4,
        title = "90,000-Seat Iconic Arena",
        subtitle = "Monumental roof arch, laser floodlights & electric crowd",
        capacity = 90_000,
        upgradeCostCoins = 1_000,
        matchdayIncomeCoins = 300,
        defaultStadiumName = "Grand Champions Arena"
    );

    val nextTier: StadiumTier?
        get() = entries.getOrNull(level + 1)

    companion object {
        fun fromLevel(level: Int): StadiumTier =
            entries.getOrElse(level.coerceIn(0, entries.lastIndex)) { SUNDAY_LEAGUE }
    }
}

enum class CrestShape(val id: String, val label: String, val costCoins: Int) {
    CLASSIC_SHIELD("classic", "Classic", 0),
    HEXAGON("hexagon", "Hexagon", 100),
    LAUREL_CIRCLE("circle", "Laurel", 180),
    ROYAL_DIAMOND("diamond", "Imperial", 300);

    companion object {
        fun fromId(id: String): CrestShape = entries.find { it.id == id } ?: CLASSIC_SHIELD
    }
}

enum class CrestPattern(val id: String, val label: String, val costCoins: Int) {
    SOLID("solid", "Plain", 0),
    VERTICAL_STRIPES("stripes", "Stripes", 80),
    DIAGONAL_SASH("sash", "Sash", 120),
    SPLIT_HALVES("halves", "Halves", 120),
    CHEVRON("chevron", "Chevron", 180);

    companion object {
        fun fromId(id: String): CrestPattern = entries.find { it.id == id } ?: SOLID
    }
}

enum class CrestEmblem(val id: String, val label: String, val costCoins: Int) {
    BALL("ball", "Football", 0),
    STAR("star", "Star", 90),
    CROWN("crown", "Crown", 180),
    BOLT("bolt", "Bolt", 220),
    TROPHY("trophy", "Trophy", 300);

    companion object {
        fun fromId(id: String): CrestEmblem = entries.find { it.id == id } ?: BALL
    }
}

enum class ClubKitPattern(val id: String, val label: String, val costCoins: Int) {
    PLAIN("plain", "Basic", 0),
    VERTICAL_STRIPES("stripes", "Stripes", 100),
    HORIZONTAL_HOOPS("hoops", "Hoops", 120),
    DIAGONAL_SASH("sash", "Sash", 160),
    HALF_AND_HALF("halves", "Halves", 160),
    VIP_GOLD_TRIM("vip_gold", "Royal Gold", 320);

    companion object {
        fun fromId(id: String): ClubKitPattern = entries.find { it.id == id } ?: PLAIN
    }
}

enum class ClubColorPalette(
    val id: String,
    val label: String,
    val primaryHex: Long,
    val secondaryHex: Long,
    val accentHex: Long,
    val costCoins: Int
) {
    GENERIC_SLATE("slate", "Sunday Grey", 0xFF64748B, 0xFFE2E8F0, 0xFF334155, 0),
    CRIMSON_ROYALTY("crimson", "Crimson", 0xFF950A1A, 0xFFFFFFFF, 0xFFF4CA64, 60),
    EMERALD_PITCH("emerald", "Emerald", 0xFF006837, 0xFFFFFFFF, 0xFFA5F4B6, 60),
    ROYAL_NAVY("navy", "Royal Blue", 0xFF1D4ED8, 0xFFFFFFFF, 0xFF93C5FD, 80),
    SUNSET_AMBER("amber", "Amber Gold", 0xFFB45309, 0xFF1F1B1A, 0xFFFDE68A, 120),
    MIDNIGHT_GOLD("midnight", "Midnight Gold", 0xFF18181B, 0xFFF4CA64, 0xFFFCE39D, 220),
    VIOLET_GALAXY("violet", "Galaxy Purple", 0xFF6D28D9, 0xFFFFFFFF, 0xFFDDD6FE, 160);

    val primaryColor: Color get() = Color(primaryHex)
    val secondaryColor: Color get() = Color(secondaryHex)
    val accentColor: Color get() = Color(accentHex)

    companion object {
        fun fromId(id: String): ClubColorPalette = entries.find { it.id == id } ?: GENERIC_SLATE
    }
}

data class MyClubState(
    val clubName: String = "My Sunday FC",
    val clubTag: String = "MFC",
    val stadiumName: String = StadiumTier.SUNDAY_LEAGUE.defaultStadiumName,
    val stadiumLevel: Int = 0,
    val crestShapeId: String = CrestShape.CLASSIC_SHIELD.id,
    val crestPatternId: String = CrestPattern.SOLID.id,
    val crestEmblemId: String = CrestEmblem.BALL.id,
    val paletteId: String = ClubColorPalette.GENERIC_SLATE.id,
    val kitPatternId: String = ClubKitPattern.PLAIN.id,
    val kitNumber: Int = 10,
    val unlockedShapes: Set<String> = setOf(CrestShape.CLASSIC_SHIELD.id),
    val unlockedPatterns: Set<String> = setOf(CrestPattern.SOLID.id),
    val unlockedEmblems: Set<String> = setOf(CrestEmblem.BALL.id),
    val unlockedPalettes: Set<String> = setOf(ClubColorPalette.GENERIC_SLATE.id),
    val unlockedKits: Set<String> = setOf(ClubKitPattern.PLAIN.id),
    val lastIncomeClaimMs: Long = 0L
) {
    val stadiumTier: StadiumTier get() = StadiumTier.fromLevel(stadiumLevel)
    val crestShape: CrestShape get() = CrestShape.fromId(crestShapeId)
    val crestPattern: CrestPattern get() = CrestPattern.fromId(crestPatternId)
    val crestEmblem: CrestEmblem get() = CrestEmblem.fromId(crestEmblemId)
    val palette: ClubColorPalette get() = ClubColorPalette.fromId(paletteId)
    val kitPattern: ClubKitPattern get() = ClubKitPattern.fromId(kitPatternId)

    /**
     * Club Prestige Rating (1..99 OVR) scaling with stadium tier + unlocked club cosmetics.
     */
    val prestigeRating: Int
        get() {
            val stadiumScore = when (stadiumLevel) {
                0 -> 42
                1 -> 56
                2 -> 70
                3 -> 84
                else -> 94
            }
            val cosmeticBonus = (
                (unlockedShapes.size - 1) +
                    (unlockedPatterns.size - 1) +
                    (unlockedEmblems.size - 1) +
                    (unlockedPalettes.size - 1) +
                    (unlockedKits.size - 1)
                ).coerceAtMost(5)
            return (stadiumScore + cosmeticBonus).coerceIn(40, 99)
        }

    fun canClaimMatchdayIncome(nowMs: Long = System.currentTimeMillis()): Boolean =
        lastIncomeClaimMs <= 0L || (nowMs - lastIncomeClaimMs) >= MATCHDAY_INCOME_COOLDOWN_MS

    fun nextIncomeCooldownLabel(nowMs: Long = System.currentTimeMillis()): String {
        val elapsed = (nowMs - lastIncomeClaimMs).coerceAtLeast(0L)
        val rem = (MATCHDAY_INCOME_COOLDOWN_MS - elapsed).coerceAtLeast(0L)
        val totalMin = rem / 60_000L
        val h = totalMin / 60L
        val m = totalMin % 60L
        return if (h > 0L) "${h}h ${m}m" else "${m.coerceAtLeast(1)}m"
    }

    companion object {
        const val MATCHDAY_INCOME_COOLDOWN_MS = 6L * 60L * 60L * 1000L // 6 hours
    }
}
