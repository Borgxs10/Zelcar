package com.zelcar.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.scale
import com.zelcar.app.ui.theme.Z
import com.zelcar.app.ui.theme.ZShape

/**
 * "Estúdio" prata onde o carro aparece (topo da Garagem e da Ficha).
 * O conteúdo usa [com.zelcar.app.ui.theme.ZColors.ink] como cor de texto, pois o fundo é claro nos dois temas.
 */
@Composable
fun SilverStage(
    modifier: Modifier = Modifier,
    shape: Shape = ZShape.cardLg,
    content: @Composable BoxScope.() -> Unit,
) {
    val z = Z.c
    Box(
        modifier
            .clip(shape)
            .background(Brush.linearGradient(listOf(z.silverTop, z.silverBottom), start = Offset.Zero, end = Offset.Infinite)),
        content = content,
    )
}

/** Silhueta lateral de um sedã (viewBox 310×122), usada enquanto o app não tem foto do carro. */
@Composable
fun CarSilhouette(
    modifier: Modifier = Modifier,
    body: Color = Color(0xFF12243A),
    glass: Color = Color(0xFF8FA6BF),
    shadow: Boolean = true,
) {
    val ink = Z.c.ink
    Canvas(modifier.aspectRatio(310f / 122f)) {
        val k = size.width / 310f
        scale(k, k, pivot = Offset.Zero) {
            if (shadow) {
                drawOval(Color.Black.copy(alpha = 0.18f), topLeft = Offset(7f, 108f), size = Size(296f, 12f))
            }
            drawPath(bodyPath, body)
            drawPath(frontGlass, glass)
            drawPath(rearGlass, glass)
            drawLine(Color(0xFFF1F5F9), Offset(20f, 74f), Offset(38f, 74f), 3f, StrokeCap.Round)
            drawLine(Color(0xFFE4572E), Offset(284f, 66f), Offset(298f, 66f), 3f, StrokeCap.Round)
            listOf(70f, 236f).forEach { cx ->
                drawCircle(ink, 22f, Offset(cx, 94f))
                drawCircle(Color(0xFF9DB0C6), 11f, Offset(cx, 94f))
            }
        }
    }
}

private val bodyPath = Path().apply {
    moveTo(10f, 82f)
    cubicTo(10f, 70f, 18f, 64f, 34f, 62f)
    lineTo(78f, 58f)
    cubicTo(96f, 44f, 118f, 34f, 146f, 32f)
    lineTo(196f, 32f)
    cubicTo(220f, 32f, 238f, 44f, 256f, 56f)
    lineTo(282f, 60f)
    cubicTo(294f, 62f, 300f, 68f, 300f, 78f)
    lineTo(300f, 88f)
    cubicTo(300f, 92f, 297f, 94f, 293f, 94f)
    lineTo(262f, 94f)
    arcTo(Rect(Offset(236f, 94f), 26f), 0f, -180f, false)
    lineTo(96f, 94f)
    arcTo(Rect(Offset(70f, 94f), 26f), 0f, -180f, false)
    lineTo(16f, 94f)
    cubicTo(12f, 94f, 10f, 91f, 10f, 88f)
    close()
}

private val frontGlass = Path().apply {
    moveTo(94f, 58f)
    cubicTo(108f, 46f, 126f, 40f, 148f, 39f)
    lineTo(168f, 39f)
    lineTo(170f, 58f)
    close()
}

private val rearGlass = Path().apply {
    moveTo(178f, 39f)
    lineTo(198f, 39f)
    cubicTo(214f, 39f, 228f, 46f, 240f, 58f)
    lineTo(180f, 58f)
    close()
}
