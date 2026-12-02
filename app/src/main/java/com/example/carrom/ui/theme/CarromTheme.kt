package com.example.carrom.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R

@Immutable
data class CarromAppPalette(
    val id: String,
    val name: String,
    val subtitle: String,
    val bgTop: Color,
    val bgMid: Color,
    val bgDeep: Color,
    val surfaceCard: Color,
    val surfaceElevated: Color,
    val gold: Color,
    val goldBright: Color,
    val amber: Color,
    val emerald: Color,
    val queenRuby: Color,
    val sky: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val borderGold: Color,
    val borderSubtle: Color,
    val navGlassTop: Color,
    val navGlassBottom: Color,
    val onAccent: Color,
)

object CarromThemeCatalog {
    val midnightSapphire = CarromAppPalette(
        id = "midnight_sapphire",
        name = "Midnight Sapphire",
        subtitle = "Royal Navy • Electric Cyan & Champagne",
        bgTop = Color(0xFF0E172E),
        bgMid = Color(0xFF080E1E),
        bgDeep = Color(0xFF050812),
        surfaceCard = Color(0xFF121E38),
        surfaceElevated = Color(0xFF1A2A4D),
        gold = Color(0xFF38BDF8),
        goldBright = Color(0xFF7DD3FC),
        amber = Color(0xFFF5C451),
        emerald = Color(0xFF2DD4BF),
        queenRuby = Color(0xFFFB7185),
        sky = Color(0xFFA78BFA),
        textPrimary = Color(0xFFF1F5FB),
        textSecondary = Color(0xFF94A6C8),
        borderGold = Color(0x5238BDF8),
        borderSubtle = Color(0x28FFFFFF),
        navGlassTop = Color(0xEE18284A),
        navGlassBottom = Color(0xF50B1326),
        onAccent = Color(0xFF041322),
    )

    val neonAmethyst = CarromAppPalette(
        id = "neon_amethyst",
        name = "Cosmic Amethyst",
        subtitle = "Obsidian Violet • Neon Orchid & Mint",
        bgTop = Color(0xFF1A102E),
        bgMid = Color(0xFF110A20),
        bgDeep = Color(0xFF090512),
        surfaceCard = Color(0xFF201538),
        surfaceElevated = Color(0xFF2C1D4B),
        gold = Color(0xFFC084FC),
        goldBright = Color(0xFFE9D5FF),
        amber = Color(0xFFFBBF24),
        emerald = Color(0xFF34D399),
        queenRuby = Color(0xFFF43F5E),
        sky = Color(0xFF38BDF8),
        textPrimary = Color(0xFFFAF5FF),
        textSecondary = Color(0xFFB5A4D4),
        borderGold = Color(0x55C084FC),
        borderSubtle = Color(0x26FFFFFF),
        navGlassTop = Color(0xEE2B1B4A),
        navGlassBottom = Color(0xF5140B26),
        onAccent = Color(0xFF180828),
    )

    val obsidianEmerald = CarromAppPalette(
        id = "obsidian_emerald",
        name = "Obsidian Emerald",
        subtitle = "Deep Club Jade • Vivid Mint & Gold",
        bgTop = Color(0xFF09211B),
        bgMid = Color(0xFF061612),
        bgDeep = Color(0xFF030C0A),
        surfaceCard = Color(0xFF0F2922),
        surfaceElevated = Color(0xFF16382E),
        gold = Color(0xFF34D399),
        goldBright = Color(0xFF6EE7B7),
        amber = Color(0xFFF59E0B),
        emerald = Color(0xFF22D3EE),
        queenRuby = Color(0xFFFB7185),
        sky = Color(0xFFFACC15),
        textPrimary = Color(0xFFECFDF5),
        textSecondary = Color(0xFF93BFB0),
        borderGold = Color(0x5234D399),
        borderSubtle = Color(0x26FFFFFF),
        navGlassTop = Color(0xEE14362C),
        navGlassBottom = Color(0xF5071914),
        onAccent = Color(0xFF032118),
    )

    val crimsonVelvet = CarromAppPalette(
        id = "crimson_velvet",
        name = "Crimson Velvet",
        subtitle = "Burgundy Noir • Rose Gold & Ember",
        bgTop = Color(0xFF240D15),
        bgMid = Color(0xFF17080E),
        bgDeep = Color(0xFF0D0408),
        surfaceCard = Color(0xFF2D121C),
        surfaceElevated = Color(0xFF3D1926),
        gold = Color(0xFFFB7185),
        goldBright = Color(0xFFFDA4AF),
        amber = Color(0xFFF59E0B),
        emerald = Color(0xFF2DD4BF),
        queenRuby = Color(0xFFFF2E63),
        sky = Color(0xFFFDE047),
        textPrimary = Color(0xFFFFF1F2),
        textSecondary = Color(0xFFCFA1AC),
        borderGold = Color(0x54FB7185),
        borderSubtle = Color(0x26FFFFFF),
        navGlassTop = Color(0xEE3C1724),
        navGlassBottom = Color(0xF51A090F),
        onAccent = Color(0xFF24040C),
    )

    val classicEspresso = CarromAppPalette(
        id = "classic_espresso",
        name = "Royal Espresso",
        subtitle = "Warm Mahogany • 24K Parlor Gold",
        bgTop = Color(0xFF1D140F),
        bgMid = Color(0xFF130D0A),
        bgDeep = Color(0xFF0A0706),
        surfaceCard = Color(0xFF241A15),
        surfaceElevated = Color(0xFF31231C),
        gold = Color(0xFFE5B84B),
        goldBright = Color(0xFFFDE047),
        amber = Color(0xFFF59E0B),
        emerald = Color(0xFF10B981),
        queenRuby = Color(0xFFE11D48),
        sky = Color(0xFF38BDF8),
        textPrimary = Color(0xFFFAF6F0),
        textSecondary = Color(0xFFB9ABA0),
        borderGold = Color(0x45D4AF37),
        borderSubtle = Color(0x24FFFFFF),
        navGlassTop = Color(0xF02E211B),
        navGlassBottom = Color(0xF519120E),
        onAccent = Color(0xFF1C1207),
    )

    // Light Mode variant preserving the exact Sapphire / Club Gold design DNA
    val ivoryDaylight = CarromAppPalette(
        id = "ivory_daylight",
        name = "Ivory Daylight",
        subtitle = "Crisp Parlor Cream • Sapphire & Gold",
        bgTop = Color(0xFFF3F6FC),
        bgMid = Color(0xFFE8EEF8),
        bgDeep = Color(0xFFDCE5F4),
        surfaceCard = Color(0xFFFFFFFF),
        surfaceElevated = Color(0xFFF8FAFF),
        gold = Color(0xFF0284C7),
        goldBright = Color(0xFF0369A1),
        amber = Color(0xFFD97706),
        emerald = Color(0xFF059669),
        queenRuby = Color(0xFFE11D48),
        sky = Color(0xFF6366F1),
        textPrimary = Color(0xFF0F172A),
        textSecondary = Color(0xFF475569),
        borderGold = Color(0x550284C7),
        borderSubtle = Color(0x260F172A),
        navGlassTop = Color(0xF2FFFFFF),
        navGlassBottom = Color(0xF5EBF1FA),
        onAccent = Color(0xFFFFFFFF),
    )

    val allThemes: List<CarromAppPalette> = listOf(
        midnightSapphire,
        neonAmethyst,
        obsidianEmerald,
        crimsonVelvet,
        classicEspresso,
    )

    fun byId(id: String): CarromAppPalette = allThemes.firstOrNull { it.id == id } ?: midnightSapphire
}

val LocalCarromPalette = staticCompositionLocalOf { CarromThemeCatalog.midnightSapphire }

object CarromColors {
    val BgTop: Color @Composable get() = LocalCarromPalette.current.bgTop
    val BgMid: Color @Composable get() = LocalCarromPalette.current.bgMid
    val BgDeep: Color @Composable get() = LocalCarromPalette.current.bgDeep
    val SurfaceCard: Color @Composable get() = LocalCarromPalette.current.surfaceCard
    val SurfaceElevated: Color @Composable get() = LocalCarromPalette.current.surfaceElevated
    val Gold: Color @Composable get() = LocalCarromPalette.current.gold
    val GoldBright: Color @Composable get() = LocalCarromPalette.current.goldBright
    val Amber: Color @Composable get() = LocalCarromPalette.current.amber
    val Emerald: Color @Composable get() = LocalCarromPalette.current.emerald
    val QueenRuby: Color @Composable get() = LocalCarromPalette.current.queenRuby
    val Sky: Color @Composable get() = LocalCarromPalette.current.sky
    val TextPrimary: Color @Composable get() = LocalCarromPalette.current.textPrimary
    val TextSecondary: Color @Composable get() = LocalCarromPalette.current.textSecondary
    val TextMuted: Color @Composable get() = LocalCarromPalette.current.textSecondary.copy(alpha = 0.72f)
    val Crimson: Color @Composable get() = LocalCarromPalette.current.queenRuby
    val BorderGold: Color @Composable get() = LocalCarromPalette.current.borderGold
    val BorderSubtle: Color @Composable get() = LocalCarromPalette.current.borderSubtle
    val NavGlassTop: Color @Composable get() = LocalCarromPalette.current.navGlassTop
    val NavGlassBottom: Color @Composable get() = LocalCarromPalette.current.navGlassBottom
    val OnAccent: Color @Composable get() = LocalCarromPalette.current.onAccent
}

val OutfitDisplayFont = FontFamily(Font(R.font.outfit, FontWeight.Bold))
val SpaceGroteskHeadingFont = FontFamily(Font(R.font.space_grotesk, FontWeight.Bold))
val SoraBodyFont = FontFamily(Font(R.font.sora, FontWeight.Normal))
val OxaniumNumFont = FontFamily(Font(R.font.jetbrains_mono, FontWeight.SemiBold))

private val CarromTypography = Typography(
    headlineLarge = TextStyle(
        fontFamily = OutfitDisplayFont,
        fontWeight = FontWeight.Bold,
        fontSize = 27.sp,
        lineHeight = 33.sp,
        letterSpacing = (-0.2).sp,
    ),
    headlineMedium = TextStyle(
        fontFamily = OutfitDisplayFont,
        fontWeight = FontWeight.Bold,
        fontSize = 21.sp,
        lineHeight = 27.sp,
        letterSpacing = 0.sp,
    ),
    titleLarge = TextStyle(
        fontFamily = SpaceGroteskHeadingFont,
        fontWeight = FontWeight.Bold,
        fontSize = 19.sp,
        lineHeight = 24.sp,
        letterSpacing = (-0.1).sp,
    ),
    titleMedium = TextStyle(
        fontFamily = SpaceGroteskHeadingFont,
        fontWeight = FontWeight.Bold,
        fontSize = 16.sp,
        lineHeight = 22.sp,
    ),
    titleSmall = TextStyle(
        fontFamily = SpaceGroteskHeadingFont,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 19.sp,
    ),
    bodyLarge = TextStyle(
        fontFamily = SoraBodyFont,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 21.sp,
    ),
    bodyMedium = TextStyle(
        fontFamily = SoraBodyFont,
        fontWeight = FontWeight.Normal,
        fontSize = 13.5.sp,
        lineHeight = 19.sp,
    ),
    bodySmall = TextStyle(
        fontFamily = SoraBodyFont,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 16.sp,
    ),
    labelLarge = TextStyle(
        fontFamily = SpaceGroteskHeadingFont,
        fontWeight = FontWeight.Bold,
        fontSize = 13.sp,
        letterSpacing = 0.5.sp,
    ),
    labelMedium = TextStyle(
        fontFamily = SpaceGroteskHeadingFont,
        fontWeight = FontWeight.SemiBold,
        fontSize = 11.5.sp,
        letterSpacing = 0.3.sp,
    ),
    labelSmall = TextStyle(
        fontFamily = SoraBodyFont,
        fontWeight = FontWeight.SemiBold,
        fontSize = 10.5.sp,
        letterSpacing = 0.2.sp,
    ),
)

@Composable
fun CarromProTheme(
    themeId: String = "midnight_sapphire",
    themeMode: String = "dark",
    content: @Composable () -> Unit,
) {
    val useLight = when (themeMode) {
        "light" -> true
        "auto" -> !isSystemInDarkTheme()
        else -> false
    }
    val palette = if (useLight) CarromThemeCatalog.ivoryDaylight else CarromThemeCatalog.byId(themeId)
    val colorScheme = if (useLight) {
        lightColorScheme(
            primary = palette.gold,
            onPrimary = palette.onAccent,
            secondary = palette.emerald,
            onSecondary = palette.onAccent,
            tertiary = palette.queenRuby,
            onTertiary = Color.White,
            background = palette.bgMid,
            onBackground = palette.textPrimary,
            surface = palette.surfaceCard,
            onSurface = palette.textPrimary,
            surfaceVariant = palette.surfaceElevated,
            onSurfaceVariant = palette.textSecondary,
            outline = palette.borderGold,
        )
    } else {
        darkColorScheme(
            primary = palette.gold,
            onPrimary = palette.onAccent,
            secondary = palette.emerald,
            onSecondary = palette.onAccent,
            tertiary = palette.queenRuby,
            onTertiary = Color.White,
            background = palette.bgMid,
            onBackground = palette.textPrimary,
            surface = palette.surfaceCard,
            onSurface = palette.textPrimary,
            surfaceVariant = palette.surfaceElevated,
            onSurfaceVariant = palette.textSecondary,
            outline = palette.borderGold,
        )
    }

    CompositionLocalProvider(LocalCarromPalette provides palette) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = CarromTypography,
            content = content,
        )
    }
}

fun Modifier.clubCardSurface(
    shape: Shape = RoundedCornerShape(20.dp),
    highlightBorder: Boolean = false,
): Modifier = composed {
    val p = LocalCarromPalette.current
    this
        .clip(shape)
        .background(
            Brush.verticalGradient(
                listOf(
                    p.surfaceElevated.copy(alpha = 0.94f),
                    p.surfaceCard.copy(alpha = 0.96f),
                )
            )
        )
        .border(
            width = if (highlightBorder) 1.35.dp else 1.dp,
            brush = Brush.verticalGradient(
                listOf(
                    if (highlightBorder) p.gold.copy(alpha = 0.85f) else p.gold.copy(alpha = 0.30f),
                    p.borderSubtle,
                )
            ),
            shape = shape,
        )
}

fun Modifier.clubBackground(): Modifier = composed {
    val p = LocalCarromPalette.current
    this.background(
        Brush.verticalGradient(
            listOf(
                p.bgTop,
                p.bgMid,
                p.bgDeep,
            )
        )
    )
}
