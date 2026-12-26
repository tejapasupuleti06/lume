package com.lume.tracker.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

data class LumeGlassTokens(
    val isDark: Boolean,
    val bgTop: Color,
    val bgMid: Color,
    val bgBot: Color,
    val text: Color,
    val muted: Color,
    val subtle: Color,
    val accent: Color,
    val warnText: Color,
    val glassFill: Color,
    val glassFillStrong: Color,
    val glassBorder: Color,
    val divider: Color,
    val dockFill: Color,
    val sheetFill: Color,
    val activePillFill: Color,
    val activePillBorder: Color,
    val chipActiveBg: Color,
    val chipActiveText: Color,
    val orb1: Color,
    val orb2: Color,
    val orb3: Color
)

val LocalGlass = staticCompositionLocalOf {
    buildGlassTokens(isDark = true, alpha = 0.62f)
}

fun buildGlassTokens(isDark: Boolean, alpha: Float): LumeGlassTokens {
    val a = alpha.coerceIn(0.25f, 0.85f)
    return if (isDark) {
        LumeGlassTokens(
            isDark = true,
            bgTop = LumePalette.DarkBgTop,
            bgMid = LumePalette.DarkBgMid,
            bgBot = LumePalette.DarkBgBot,
            text = Color(0xFFEEF4F3),
            muted = Color(0xFFA6C1BD),
            subtle = Color(0xFF789A95),
            accent = LumePalette.PeachCrayola,
            warnText = LumePalette.PeachCrayola,
            glassFill = LumePalette.Wintergreen.copy(alpha = (a * 0.22f).coerceIn(0.08f, 0.28f)),
            glassFillStrong = LumePalette.MyrtleGreen.copy(alpha = (a * 0.34f).coerceIn(0.14f, 0.38f)),
            glassBorder = LumePalette.Wintergreen.copy(alpha = 0.32f),
            divider = LumePalette.Wintergreen.copy(alpha = 0.20f),
            dockFill = LumePalette.DarkJungleGreen.copy(alpha = 0.86f),
            sheetFill = LumePalette.DarkJungleGreen.copy(alpha = 0.94f),
            activePillFill = LumePalette.MyrtleGreen.copy(alpha = 0.36f),
            activePillBorder = LumePalette.PeachCrayola.copy(alpha = 0.42f),
            chipActiveBg = LumePalette.PeachCrayola,
            chipActiveText = LumePalette.DarkJungleGreen,
            orb1 = LumePalette.MyrtleGreen.copy(alpha = 0.44f),
            orb2 = LumePalette.PeachCrayola.copy(alpha = 0.20f),
            orb3 = LumePalette.Wintergreen.copy(alpha = 0.26f)
        )
    } else {
        LumeGlassTokens(
            isDark = false,
            bgTop = LumePalette.LightBgTop,
            bgMid = LumePalette.LightBgMid,
            bgBot = LumePalette.LightBgBot,
            text = LumePalette.DarkJungleGreen,
            muted = Color(0xFF395553),
            subtle = Color(0xFF55706E),
            accent = LumePalette.MyrtleGreen,
            warnText = Color(0xFF8C4F1C),
            glassFill = Color.White.copy(alpha = a.coerceIn(0.35f, 0.85f)),
            glassFillStrong = Color.White.copy(alpha = (a + 0.16f).coerceIn(0.50f, 0.92f)),
            glassBorder = Color.White.copy(alpha = 0.80f),
            divider = LumePalette.DarkJungleGreen.copy(alpha = 0.09f),
            dockFill = Color.White.copy(alpha = (a + 0.20f).coerceIn(0.65f, 0.94f)),
            sheetFill = Color(0xFFF2F7F6).copy(alpha = 0.95f),
            activePillFill = LumePalette.MyrtleGreen.copy(alpha = 0.16f),
            activePillBorder = LumePalette.MyrtleGreen.copy(alpha = 0.36f),
            chipActiveBg = LumePalette.DarkJungleGreen,
            chipActiveText = LumePalette.PeachCrayola,
            orb1 = LumePalette.MyrtleGreen.copy(alpha = 0.22f),
            orb2 = LumePalette.PeachCrayola.copy(alpha = 0.42f),
            orb3 = LumePalette.Wintergreen.copy(alpha = 0.28f)
        )
    }
}

@Composable
fun LumeTheme(
    darkGlass: Boolean,
    glassAlpha: Float,
    content: @Composable () -> Unit
) {
    val tokens = buildGlassTokens(darkGlass, glassAlpha)
    val scheme = if (darkGlass) {
        darkColorScheme(
            primary = LumePalette.MyrtleGreen,
            secondary = LumePalette.PeachCrayola,
            background = LumePalette.DarkJungleGreen,
            surface = LumePalette.DarkBgMid,
            error = LumePalette.RedPigment
        )
    } else {
        lightColorScheme(
            primary = LumePalette.MyrtleGreen,
            secondary = LumePalette.Wintergreen,
            background = LumePalette.LightBgTop,
            surface = Color.White,
            error = LumePalette.RedPigment
        )
    }

    CompositionLocalProvider(LocalGlass provides tokens) {
        MaterialTheme(
            colorScheme = scheme,
            content = content
        )
    }
}

@Composable
fun GlassBackdrop(content: @Composable BoxScope.() -> Unit) {
    val g = LocalGlass.current
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.linearGradient(
                    colors = listOf(g.bgTop, g.bgMid, g.bgBot)
                )
            )
            .drawBehind {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(g.orb1, Color.Transparent),
                        center = Offset(size.width * 0.16f, size.height * 0.12f),
                        radius = size.width * 0.72f
                    ),
                    center = Offset(size.width * 0.16f, size.height * 0.12f),
                    radius = size.width * 0.72f
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(g.orb2, Color.Transparent),
                        center = Offset(size.width * 0.88f, size.height * 0.25f),
                        radius = size.width * 0.68f
                    ),
                    center = Offset(size.width * 0.88f, size.height * 0.25f),
                    radius = size.width * 0.68f
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(g.orb3, Color.Transparent),
                        center = Offset(size.width * 0.50f, size.height * 0.88f),
                        radius = size.width * 0.76f
                    ),
                    center = Offset(size.width * 0.50f, size.height * 0.88f),
                    radius = size.width * 0.76f
                )
            },
        content = content
    )
}

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    strong: Boolean = false,
    cornerRadius: Dp = 24.dp,
    content: @Composable BoxScope.() -> Unit
) {
    val g = LocalGlass.current
    val shape = RoundedCornerShape(cornerRadius)
    Box(
        modifier = modifier
            .clip(shape)
            .background(if (strong) g.glassFillStrong else g.glassFill)
            .border(1.dp, g.glassBorder, shape),
        content = content
    )
}
