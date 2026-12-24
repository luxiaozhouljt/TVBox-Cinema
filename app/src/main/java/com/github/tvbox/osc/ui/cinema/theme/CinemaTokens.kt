package com.github.tvbox.osc.ui.cinema.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/**
 * LumaPlay 设计系统 Tokens（OLED 深黑 #0A0A0B + 双层暗面 #141416/#1D1D20 + 荧光柠檬黄 #F1F667）
 */
object CinemaTokens {
    val Bg = Color(0xFF0A0A0B)
    val BgDeep = Color(0xFF050506)
    val Surface = Color(0xFF141416)
    val SurfaceElevated = Color(0xFF1D1D20)
    val SurfaceHigher = Color(0xFF28282D)
    val SurfaceGlass = Color(0xE0141416)
    val SurfaceOverlay = Color(0x990A0A0B)
    val SurfacePill = Color(0x22FFFFFF)

    val CardBorder = Color(0x16FFFFFF)
    val GlassBorder = Color(0x24FFFFFF)
    val Divider = Color(0x14FFFFFF)

    val Accent = Color(0xFFF1F667)
    val Gold = Accent
    val GoldBright = Color(0xFFF7FA9A)
    val GoldSoft = Color(0x26F1F667)
    val GoldBorder = Color(0x88F1F667)
    val OnGold = Color(0xFF0A0A0B)

    val TextPrimary = Color(0xFFF5F5F7)
    val TextSecondary = Color(0xFFA3A3AB)
    val TextMuted = Color(0xFF6E6E77)

    val NeutralBadgeBg = Color(0x33A3A3AB)
    val LiveRed = Color(0xFFFF453A)
    val Danger = Color(0xFFFF453A)
    val DangerSoft = Color(0x2BFF453A)
    val Positive = Color(0xFF30D158)
    val PositiveSoft = Color(0x3330D158)
    val Success = Positive

    // 设置与片库分组彩色圆角图标底色
    val IconPurple = Color(0xFF7B61FF)
    val IconBlue = Color(0xFF0A84FF)
    val IconOrange = Color(0xFFFF9F0A)
    val IconGreen = Color(0xFF30D158)
    val IconRed = Color(0xFFFF453A)
    val IconTeal = Color(0xFF32ADE6)
    val IconIndigo = Color(0xFF5E5CE6)
    val IconPink = Color(0xFFFF375F)

    val CardRadius = 16.dp
    val PosterRadius = 12.dp
    val SheetRadius = 24.dp
    val PillRadius = 999.dp
    val FloatingDockClearance = 92.dp
}
