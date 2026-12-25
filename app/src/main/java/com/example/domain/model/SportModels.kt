package com.example.domain.model

import androidx.compose.ui.graphics.Color

/**
 * Decoupled sport category enum for the curve-first athletic micro-landscape stage.
 * Zero dependency on weather, temperature, precipitation, or wind data.
 */
enum class SportType(val key: String, val label: String) {
    BASKETBALL("basketball", "篮球"),
    SOCCER("soccer", "足球"),
    BOXING("boxing", "拳击"),
    RACING("racing", "赛车")
}

/**
 * All 8 handcrafted sports micro-landscape scripts (2 variants per sport).
 */
enum class SportScenario(
    val sportType: SportType,
    val variant: Int,
    val code: String,
    val title: String
) {
    BASKETBALL_JUMP_SHOT(SportType.BASKETBALL, 0, "A", "弧顶跳投"),
    BASKETBALL_CROSSOVER(SportType.BASKETBALL, 1, "B", "变向突破扬尘"),
    SOCCER_FREE_KICK(SportType.SOCCER, 0, "A", "弧线任意球"),
    SOCCER_HEEL_TOUCH(SportType.SOCCER, 1, "B", "脚后跟磕球与碎草"),
    BOXING_COMBO(SportType.BOXING, 0, "A", "节奏组合拳"),
    BOXING_SLIP(SportType.BOXING, 1, "B", "闪躲与绳梯步法"),
    RACING_APEX(SportType.RACING, 0, "A", "弯道压弯与围棋格"),
    RACING_FINISH(SportType.RACING, 1, "B", "冲线尾流扬尘");

    companion object {
        fun forSport(type: SportType, variant: Int): SportScenario =
            entries.firstOrNull { it.sportType == type && it.variant == variant }
                ?: entries.first { it.sportType == type }
    }
}

/**
 * Soft muted Morandi athletic palette (no harsh neon or sharp contrast).
 */
object SportPalette {
    val HazeBlue = Color(0xFF7D9AB5)
    val OatWhite = Color(0xFFEDE6DA)
    val WarmApricot = Color(0xFFE3B28E)
    val SageGreen = Color(0xFF8AA896)
    val CoralPink = Color(0xFFD9958E)
    val DeepIndigo = Color(0xFF3E4C6B)
    val CharcoalSoft = Color(0xFF3A414D)
    val SoftSkin = Color(0xFFE6CCB4)
    val WarmHair = Color(0xFF4C3E36)

    // Gear & surface accents
    val BasketballLeather = Color(0xFFD18656)
    val DustGrey = Color(0xFFBDC3CB)
    val DustWarm = Color(0xFFD4C1A8)
    val DustSand = Color(0xFFC4B09B)
    val TurfGreen = Color(0xFF7CA082)
    val TurfDark = Color(0xFF31463A)
    val TurfLight = Color(0xFF3A5244)
    val WoodBase = Color(0xFF5A493D)
    val WoodGrain = Color(0xFF4A3B31)
    val CourtPaint = Color(0xFF7D9AB5)
    val CanvasMat = Color(0xFF383F4B)
    val CanvasWeave = Color(0xFF464E5C)
    val AsphaltDark = Color(0xFF232830)
    val AsphaltGrain = Color(0xFF343B46)
    val RacingGroove = Color(0xFF1A1E24)
    val CheckerBlack = Color(0xFF2B313B)
    val CheckerWhite = Color(0xFFE7E0D5)
    val RimMetal = Color(0xFFC77F67)
    val FabricShade = Color(0xFF1E2430)
    val FabricSheen = Color(0xFFF3ECE1)

    fun adapt(color: Color, reducedMotionOrNight: Boolean, alphaScale: Float = 1f): Color {
        return MorandiPalette.adapt(color, reducedMotionOrNight, alphaScale)
    }
}
