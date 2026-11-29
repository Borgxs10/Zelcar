package com.zelcar.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.layout
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.zelcar.app.ui.theme.Z
import com.zelcar.app.ui.theme.ZShape
import com.zelcar.app.ui.theme.bodyStyle
import com.zelcar.app.ui.theme.headingStyle
import com.zelcar.app.ui.theme.kickerStyle

// ─────────────────────────────────────────────────────────────
// Texto
// ─────────────────────────────────────────────────────────────

/** Rótulo de seção (11sp caixa-alta, cor accent-700). */
@Composable
fun SectionLabel(text: String, modifier: Modifier = Modifier, top: Dp = 24.dp, bottom: Dp = 4.dp) {
    Text(
        text.uppercase(),
        style = kickerStyle(),
        color = Z.c.a700,
        modifier = modifier.padding(top = top, bottom = bottom),
    )
}

/** Rótulo pequeno cinza (ex.: "KM ATUAL"). */
@Composable
fun Kicker(text: String, modifier: Modifier = Modifier, color: Color = Z.c.text.copy(alpha = 0.5f), tracking: Float = 0.1f) {
    Text(text.uppercase(), style = kickerStyle().copy(letterSpacing = tracking.em), color = color, modifier = modifier)
}

@Composable
fun ScreenTitle(text: String, size: Int = 32, modifier: Modifier = Modifier) {
    Text(text, style = headingStyle(size.sp, -0.03f).copy(fontWeight = FontWeight.Bold), color = Z.c.text, modifier = modifier)
}

@Composable
fun Muted(text: String, modifier: Modifier = Modifier, size: Float = 12f, alpha: Float = 0.6f) {
    Text(text, style = bodyStyle(size.sp), color = Z.c.text.copy(alpha = alpha), modifier = modifier)
}

// ─────────────────────────────────────────────────────────────
// Cartão (substitui a antiga moldura "blueprint")
// ─────────────────────────────────────────────────────────────

/** Superfície padrão: fundo de cartão, borda fina e cantos de 22dp. */
@Composable
fun Modifier.zCard(shape: Shape = ZShape.card, fill: Color = Z.c.card): Modifier =
    this.clip(shape).background(fill, shape).border(1.dp, Z.c.divider, shape)

/** Mantém o nome antigo para as telas existentes; agora desenha um cartão arredondado. */
@Composable
fun Blueprint(
    modifier: Modifier = Modifier,
    padding: Dp = 16.dp,
    onClick: (() -> Unit)? = null,
    fill: Color = Z.c.card,
    content: @Composable BoxScope.() -> Unit,
) {
    Box(
        modifier
            .zCard(fill = fill)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(padding),
        content = content,
    )
}

// ─────────────────────────────────────────────────────────────
// Tags e chips
// ─────────────────────────────────────────────────────────────
enum class TagKind { Accent, Neutral, Outline, Ok, Warn, Bad, Info }

@Composable
fun ZTag(text: String, kind: TagKind = TagKind.Neutral, modifier: Modifier = Modifier) {
    val z = Z.c
    val (bg, fg, border) = when (kind) {
        TagKind.Accent -> Triple(z.accent, z.onAccent, null)
        TagKind.Neutral -> Triple(z.n200, z.text.copy(alpha = 0.85f), null)
        TagKind.Outline -> Triple(Color.Transparent, z.text, z.divider)
        TagKind.Ok -> Triple(z.ok.copy(alpha = 0.14f), z.ok, null)
        TagKind.Warn -> Triple(z.warn.copy(alpha = 0.14f), z.warn, null)
        TagKind.Bad -> Triple(z.bad.copy(alpha = 0.14f), z.bad, null)
        TagKind.Info -> Triple(z.info.copy(alpha = 0.14f), z.info, null)
    }
    Text(
        text,
        style = bodyStyle(11.sp, FontWeight.SemiBold),
        color = fg,
        maxLines = 1,
        modifier = modifier
            .background(bg, ZShape.pill)
            .then(if (border != null) Modifier.border(1.dp, border, ZShape.pill) else Modifier)
            .padding(horizontal = 10.dp, vertical = 5.dp),
    )
}

/** Chip de filtro (Todos / Meus carros / …). */
@Composable
fun ZChip(label: String, selected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val z = Z.c
    Text(
        label,
        style = bodyStyle(13.sp, if (selected) FontWeight.SemiBold else FontWeight.Medium),
        color = if (selected) z.onInverse else z.text.copy(alpha = 0.8f),
        modifier = modifier
            .defaultMinSize(minHeight = 38.dp)
            .clip(ZShape.pill)
            .background(if (selected) z.inverse else Color.Transparent, ZShape.pill)
            .border(1.dp, if (selected) z.inverse else z.divider, ZShape.pill)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 9.dp),
    )
}

/** Chip de categoria (formulário de gasto). */
@Composable
fun ZCategoryChip(label: String, selected: Boolean, onClick: () -> Unit) {
    val z = Z.c
    Text(
        label,
        style = bodyStyle(13.sp, FontWeight.SemiBold),
        color = if (selected) z.onAccent else z.text,
        modifier = Modifier
            .clip(ZShape.pill)
            .background(if (selected) z.accent else z.card, ZShape.pill)
            .border(1.dp, if (selected) z.accent else z.divider, ZShape.pill)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 11.dp),
    )
}

// ─────────────────────────────────────────────────────────────
// Botões, segmentado, checkbox, linha
// ─────────────────────────────────────────────────────────────
enum class BtnKind { Primary, Secondary, Ghost }

@Composable
fun ZButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    kind: BtnKind = BtnKind.Secondary,
    enabled: Boolean = true,
    colorOverride: Pair<Color, Color>? = null, // (fundo, texto) — ex.: paywall
) {
    val z = Z.c
    val bg = colorOverride?.first ?: when (kind) {
        BtnKind.Primary -> z.accent
        BtnKind.Secondary -> z.card
        BtnKind.Ghost -> Color.Transparent
    }
    val fg = colorOverride?.second ?: when (kind) {
        BtnKind.Primary -> z.onAccent
        BtnKind.Secondary -> z.text
        BtnKind.Ghost -> z.a700
    }
    val border = when {
        colorOverride != null -> Color.Transparent
        kind == BtnKind.Primary -> z.accent
        kind == BtnKind.Secondary -> z.divider
        else -> Color.Transparent
    }
    Box(
        modifier
            .defaultMinSize(minHeight = 54.dp)
            .clip(ZShape.pill)
            .background(if (enabled) bg else bg.copy(alpha = bg.alpha * 0.45f), ZShape.pill)
            .border(1.dp, border, ZShape.pill)
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text,
            style = bodyStyle(15.sp, FontWeight.Bold),
            color = if (enabled) fg else fg.copy(alpha = 0.45f),
            textAlign = TextAlign.Center,
        )
    }
}

/** Controle segmentado de largura total (Mês / Trimestre / Ano). */
@Composable
fun SegControl(options: List<String>, selected: Int, onSelect: (Int) -> Unit, modifier: Modifier = Modifier) {
    val z = Z.c
    Row(modifier.fillMaxWidth().zCard(ZShape.pill).padding(4.dp)) {
        options.forEachIndexed { i, label ->
            Box(
                Modifier
                    .weight(1f)
                    .clip(ZShape.pill)
                    .background(if (i == selected) z.inverse else Color.Transparent, ZShape.pill)
                    .clickable { onSelect(i) }
                    .padding(vertical = 12.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    label, style = bodyStyle(13.sp, FontWeight.SemiBold),
                    color = if (i == selected) z.onInverse else z.text.copy(alpha = 0.75f),
                )
            }
        }
    }
}

/** Caixa quadrada de marcação (checklist, transferência, relatório). */
@Composable
fun ZCheckBox(mark: String, on: Boolean, issue: Boolean = false, size: Dp = 22.dp) {
    val z = Z.c
    val bg = when {
        on -> z.accent
        issue -> z.bad
        else -> Color.Transparent
    }
    val border = when {
        on -> z.accent
        issue -> z.bad
        else -> z.n400
    }
    val fg = if (on || issue) z.onAccent else z.text.copy(alpha = 0.6f)
    Box(
        Modifier.size(size).background(bg, CircleShape).border(1.5.dp, border, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Text(mark, style = bodyStyle(12.sp, FontWeight.Bold), color = fg)
    }
}

/** Linha de lista com divisor inferior (mín. 48dp de toque). */
@Composable
fun ZRow(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    content: @Composable RowScope.() -> Unit,
) {
    val z = Z.c
    Row(
        modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 48.dp)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .drawBehind {
                drawLine(z.divider, Offset(0f, size.height), Offset(size.width, size.height), 1.dp.toPx())
            }
            .padding(vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        content = content,
    )
}

@Composable
fun Divider(modifier: Modifier = Modifier) {
    Box(modifier.fillMaxWidth().height(1.dp).background(Z.c.divider))
}

// ─────────────────────────────────────────────────────────────
// Campos
// ─────────────────────────────────────────────────────────────
@Composable
fun ZField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    keyboardType: KeyboardType = KeyboardType.Text,
    singleLine: Boolean = true,
    minLines: Int = 1,
) {
    val z = Z.c
    Column(modifier) {
        Text(label, style = bodyStyle(12.sp, FontWeight.Medium), color = z.text.copy(alpha = 0.65f), modifier = Modifier.padding(bottom = 6.dp))
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = singleLine,
            minLines = minLines,
            textStyle = bodyStyle(15.sp, FontWeight.Medium).copy(color = z.text),
            cursorBrush = SolidColor(z.accent),
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
            modifier = Modifier.fillMaxWidth(),
            decorationBox = { inner ->
                Box(
                    Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 52.dp)
                        .background(z.card, ZShape.field)
                        .border(1.dp, z.divider, ZShape.field)
                        .padding(horizontal = 14.dp, vertical = 14.dp),
                    contentAlignment = if (singleLine) Alignment.CenterStart else Alignment.TopStart,
                ) {
                    if (value.isEmpty() && placeholder.isNotEmpty()) {
                        Text(placeholder, style = bodyStyle(15.sp), color = z.text.copy(alpha = 0.45f))
                    }
                    inner()
                }
            },
        )
    }
}

// ─────────────────────────────────────────────────────────────
// Utilitário de layout
// ─────────────────────────────────────────────────────────────

/** Faz o filho ocupar [amount] a menos de altura, para o título "subir" sobre a imagem. */
fun Modifier.pullUp(amount: Dp): Modifier = layout { measurable, constraints ->
    val p = measurable.measure(constraints)
    val h = (p.height - amount.roundToPx()).coerceAtLeast(0)
    layout(p.width, h) { p.place(0, 0) }
}

// ─────────────────────────────────────────────────────────────
// Folha inferior: cabeçalho comum
// ─────────────────────────────────────────────────────────────
@Composable
fun SheetHeader(kicker: String, title: String, subtitle: String? = null, titleSize: Int = 30) {
    Column {
        Text(kicker.uppercase(), style = kickerStyle(), color = Z.c.a700)
        Text(title, style = headingStyle(titleSize.sp, -0.02f), color = Z.c.text, modifier = Modifier.padding(top = 6.dp))
        if (subtitle != null) Muted(subtitle, size = 13.5f, alpha = 0.7f, modifier = Modifier.padding(top = 6.dp))
    }
}

/** Caixa de nota/hint com borda fina. */
@Composable
fun HintBox(text: String, modifier: Modifier = Modifier, alpha: Float = 0.85f) {
    Text(
        text,
        style = bodyStyle(12.5.sp),
        color = Z.c.text.copy(alpha = alpha),
        modifier = modifier.fillMaxWidth().zCard(ZShape.tile).padding(14.dp),
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WrapRow(
    modifier: Modifier = Modifier,
    gap: Dp = 8.dp,
    content: @Composable () -> Unit,
) {
    FlowRow(modifier, horizontalArrangement = Arrangement.spacedBy(gap), verticalArrangement = Arrangement.spacedBy(gap)) {
        content()
    }
}

@Composable
fun Gap(h: Dp) = Spacer(Modifier.height(h))

@Composable
fun HGap(w: Dp) = Spacer(Modifier.width(w))

/** Valor grande em Archivo (ex.: "R$ 1.234,00"). */
@Composable
fun BigNumber(text: String, size: Int, color: Color = Z.c.text, modifier: Modifier = Modifier) {
    Text(text, style = headingStyle(size.sp, 0f, 1f), color = color, modifier = modifier, maxLines = 1, overflow = TextOverflow.Clip)
}

@Composable
fun BorderBox(modifier: Modifier = Modifier, content: @Composable BoxScope.() -> Unit) {
    Box(modifier.border(BorderStroke(1.dp, Z.c.divider), ZShape.tile), content = content)
}

@Composable
fun BoldBody(text: String, size: Float = 15f, modifier: Modifier = Modifier, color: Color = Z.c.text) {
    Text(text, style = bodyStyle(size.sp, FontWeight.Normal), color = color, modifier = modifier)
}
