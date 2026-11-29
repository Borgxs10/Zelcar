package com.zelcar.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.zelcar.app.R

/**
 * Tokens do design system Zelcar ("Garagem"), nos dois temas.
 * Azul-marinho (tema do app) com acento azul; destaques do carro sobre um "estúdio" prata-azulado.
 * Os nomes antigos (bg, surface, a100…a900) foram mantidos para as telas continuarem funcionando.
 */
@Immutable
class ZColors(
    val dark: Boolean,
    val bg: Color,
    val surface: Color,
    val text: Color,
    val divider: Color,
    val accent: Color,
    val a100: Color, val a200: Color, val a300: Color, val a400: Color, val a500: Color,
    val a600: Color, val a700: Color, val a800: Color, val a900: Color,
    val n200: Color, val n300: Color, val n400: Color, val n500: Color,
    val ok: Color, val warn: Color, val bad: Color, val info: Color,
    /** Fundo escuro usado no scanner e nos toasts. */
    val ground: Color = Color(0xFF1D2D3D),
    /** Fundo do app. */
    val canvas: Color,
    /** Texto/ícone sobre o acento (botão primário, FAB, chip ativo). */
    val onAccent: Color = Color(0xFF08121F),
    /** Cartões (blocos do bento, linhas de lista). */
    val card: Color,
    /** Chip/aba selecionado: fundo invertido (claro no escuro, escuro no claro). */
    val inverse: Color,
    val onInverse: Color,
    /** Degradê prata do "estúdio" onde o carro aparece, e a tinta escura usada sobre ele. */
    val silverTop: Color = Color(0xFFE8EFF8),
    val silverBottom: Color = Color(0xFFB4C4D8),
    val ink: Color = Color(0xFF0D1F33),
)

val LightZ = ZColors(
    dark = false,
    bg = Color(0xFFF5F8FC), surface = Color(0xFFFFFFFF), text = Color(0xFF10202F),
    divider = Color(0x2E2F78C8), accent = Color(0xFF2F6FBD),
    a100 = Color(0xFFE3EFFC), a200 = Color(0xFFCBE1F9), a300 = Color(0xFF9FC8F1), a400 = Color(0xFF6AA8E6),
    a500 = Color(0xFF3B82D6), a600 = Color(0xFF2F6FBD), a700 = Color(0xFF1F5A9E), a800 = Color(0xFF174577),
    a900 = Color(0xFF10304F),
    n200 = Color(0xFFE4EAF2), n300 = Color(0xFFD0DAE6), n400 = Color(0xFFA9B8CA), n500 = Color(0xFF7F90A5),
    ok = Color(0xFF1C8A4E), warn = Color(0xFF9A6200), bad = Color(0xFFC0392B), info = Color(0xFF1F5A9E),
    canvas = Color(0xFFF5F8FC),
    onAccent = Color(0xFFFFFFFF),
    card = Color(0xFFFFFFFF), inverse = Color(0xFF10202F), onInverse = Color(0xFFF1F5F9),
    ground = Color(0xFF1D2D3D),
    silverTop = Color(0xFFEEF3F9), silverBottom = Color(0xFFBFCDDD), ink = Color(0xFF0D1F33),
)

val DarkZ = ZColors(
    dark = true,
    bg = Color(0xFF0D1F33), surface = Color(0xFF17314D), text = Color(0xFFF1F5F9),
    divider = Color(0x339CC9F5), accent = Color(0xFF4F9AEB),
    a100 = Color(0xFF13304F), a200 = Color(0xFF1A4068), a300 = Color(0xFF26578A), a400 = Color(0xFF3A7CC0),
    a500 = Color(0xFF4F9AEB), a600 = Color(0xFF74B4F5), a700 = Color(0xFF9FCBFA), a800 = Color(0xFFC4E0FD),
    a900 = Color(0xFFE3F0FE),
    n200 = Color(0xFF1C3552), n300 = Color(0xFF284566), n400 = Color(0xFF46607E), n500 = Color(0xFF7088A3),
    ok = Color(0xFF4FD994), warn = Color(0xFFFFC94D), bad = Color(0xFFFF8577), info = Color(0xFF8FC4FB),
    canvas = Color(0xFF08121F),
    onAccent = Color(0xFF08121F),
    card = Color(0xFF102338), inverse = Color(0xFFF1F5F9), onInverse = Color(0xFF08121F),
    ground = Color(0xFF1D2D3D),
    silverTop = Color(0xFFE8EFF8), silverBottom = Color(0xFFB4C4D8), ink = Color(0xFF0D1F33),
)

val LocalZ = staticCompositionLocalOf { DarkZ }

/** Acesso curto: `Z.accent`, `Z.divider`… */
object Z {
    val c: ZColors @Composable @ReadOnlyComposable get() = LocalZ.current
}

/** Raios de canto do sistema: tudo é arredondado, botões e chips são pílulas. */
object ZShape {
    val card = RoundedCornerShape(22.dp)
    val cardLg = RoundedCornerShape(28.dp)
    val field = RoundedCornerShape(14.dp)
    val tile = RoundedCornerShape(16.dp)
    val pill = RoundedCornerShape(percent = 50)
}

object ZFont {
    val body = FontFamily(
        Font(R.font.manrope_regular, FontWeight.Normal),
        Font(R.font.manrope_medium, FontWeight.Medium),
        Font(R.font.manrope_semibold, FontWeight.SemiBold),
        Font(R.font.manrope_bold, FontWeight.Bold),
    )
    val heading = FontFamily(
        Font(R.font.archivo_medium, FontWeight.Medium),
        Font(R.font.archivo_semibold, FontWeight.SemiBold),
        Font(R.font.archivo_bold, FontWeight.Bold),
    )
}

/** Títulos usam Archivo 600 (apertado); corpo usa Manrope. */
fun headingStyle(size: TextUnit, tracking: Float = -0.025f, lineHeight: Float = 1.1f) = TextStyle(
    fontFamily = ZFont.heading,
    fontWeight = FontWeight.SemiBold,
    fontSize = size,
    letterSpacing = tracking.em,
    lineHeight = size * lineHeight,
)

fun bodyStyle(size: TextUnit = 15.sp, weight: FontWeight = FontWeight.Normal, lineHeight: TextUnit = TextUnit.Unspecified) =
    TextStyle(fontFamily = ZFont.body, fontWeight = weight, fontSize = size, lineHeight = lineHeight)

/** Rótulo de seção: 11sp, caixa-alta, espaçamento largo. */
fun kickerStyle() = TextStyle(
    fontFamily = ZFont.body, fontSize = 11.sp, letterSpacing = 0.12.em, fontWeight = FontWeight.SemiBold,
)

private fun scheme(z: ZColors): ColorScheme {
    val base = if (z.dark) darkColorScheme() else lightColorScheme()
    return base.copy(
        primary = z.accent, onPrimary = z.onAccent,
        primaryContainer = z.a200, onPrimaryContainer = z.a900,
        secondaryContainer = z.a200, onSecondaryContainer = z.a900,
        background = z.bg, onBackground = z.text,
        surface = z.bg, onSurface = z.text,
        surfaceContainerLow = z.card,
        surfaceVariant = z.surface, onSurfaceVariant = z.text.copy(alpha = 0.7f),
        surfaceContainer = z.surface, surfaceContainerHigh = z.surface, surfaceContainerHighest = z.surface,
        outline = z.divider, outlineVariant = z.divider,
        inverseSurface = z.ground, inverseOnSurface = Color(0xFFF2F2F3), inversePrimary = z.a300,
        error = z.bad,
    )
}

@Composable
fun ZelcarTheme(dark: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    val z = if (dark) DarkZ else LightZ
    CompositionLocalProvider(LocalZ provides z) {
        MaterialTheme(colorScheme = scheme(z), content = content)
    }
}
