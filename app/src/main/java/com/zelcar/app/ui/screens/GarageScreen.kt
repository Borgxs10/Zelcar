package com.zelcar.app.ui.screens

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zelcar.app.data.CarEntity
import com.zelcar.app.domain.brl
import com.zelcar.app.domain.brl0
import com.zelcar.app.domain.costPerKm
import com.zelcar.app.domain.monthTotal
import com.zelcar.app.domain.nkm
import com.zelcar.app.ui.AppState
import com.zelcar.app.ui.CarMode
import com.zelcar.app.ui.Dest
import com.zelcar.app.ui.GarageFilter
import com.zelcar.app.ui.ZelcarViewModel
import com.zelcar.app.ui.components.BtnKind
import com.zelcar.app.ui.components.CarSilhouette
import com.zelcar.app.ui.components.EmptyState
import com.zelcar.app.ui.components.Muted
import com.zelcar.app.ui.components.SilverStage
import com.zelcar.app.ui.components.TagKind
import com.zelcar.app.ui.components.WrapRow
import com.zelcar.app.ui.components.ZButton
import com.zelcar.app.ui.components.ZChip
import com.zelcar.app.ui.components.ZIcon
import com.zelcar.app.ui.components.ZIcons
import com.zelcar.app.ui.components.ZTag
import com.zelcar.app.ui.components.dashedBorder
import com.zelcar.app.ui.components.zCard
import com.zelcar.app.ui.theme.Z
import com.zelcar.app.ui.theme.ZShape
import com.zelcar.app.ui.theme.bodyStyle
import com.zelcar.app.ui.theme.headingStyle
import com.zelcar.app.ui.theme.kickerStyle

@Composable
fun GarageScreen(state: AppState, vm: ZelcarViewModel) {
    val z = Z.c
    val ui = state.ui
    val all = state.data.cars
    val active = state.activeCar
    val showHero = active != null && ui.garageFilter != GarageFilter.Buying
    val cars = all.filter {
        when (ui.garageFilter) {
            GarageFilter.All -> true
            GarageFilter.Mine -> !it.buying
            GarageFilter.Buying -> it.buying
        }
    }.filter { !(showHero && it.id == active?.id) }

    ScreenScroll {
        Body(top = 8) {
            Text(
                buildAnnotatedString {
                    append("${all.size} ${if (all.size == 1) "veículo" else "veículos"} · plano ")
                    withStyle(SpanStyle(color = z.a700, fontWeight = FontWeight.SemiBold)) { append(if (state.isPro) "Pro" else "Grátis") }
                    append(" · " + if (ui.syncing) "sincronizando…" else "sincronizado agora")
                },
                style = bodyStyle(12.sp), color = z.text.copy(alpha = 0.6f),
            )

            if (all.isEmpty()) {
                Column(Modifier.padding(top = 18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    EmptyState(
                        "Sua garagem está vazia",
                        "Adicione seu primeiro carro ou explore o app com dados de exemplo.",
                        "Adicionar carro", { vm.openAddCar(CarMode.Owned) },
                    )
                    ZButton("Carregar dados de exemplo", { vm.loadDemo() }, kind = BtnKind.Ghost)
                }
                return@Body
            }

            if (showHero && active != null) {
                ActiveCarHero(state, vm, active)
                QuickActions(vm)
            }

            Row(
                Modifier.fillMaxWidth().padding(top = 24.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("Sua garagem", style = headingStyle(19.sp), color = z.text, modifier = Modifier.weight(1f))
            }
            WrapRow(Modifier.padding(top = 10.dp)) {
                GarageFilter.entries.forEach { f ->
                    ZChip(f.label, ui.garageFilter == f, { vm.setGarageFilter(f) })
                }
            }
            Column(Modifier.padding(top = 12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (cars.isEmpty()) {
                    Muted(
                        if (ui.garageFilter == GarageFilter.Buying) "Nenhum carro em compra." else "Nenhum outro carro aqui.",
                        size = 13f, modifier = Modifier.padding(vertical = 8.dp),
                    )
                }
                cars.forEach { c -> CarRow(state, vm, c) }
            }
            Muted(
                "Toque e segure um carro para transferir ou excluir.",
                size = 11f, alpha = 0.55f, modifier = Modifier.padding(top = 18.dp),
            )
        }
    }
}

/** Cartão grande do carro ativo, sobre o estúdio prata. */
@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ActiveCarHero(state: AppState, vm: ZelcarViewModel, c: CarEntity) {
    val z = Z.c
    val pend = pendingOf(state, c).size
    val exp = state.data.expenses.filter { it.carId == c.id }
    val month = state.today.month.getDisplayName(java.time.format.TextStyle.FULL, java.util.Locale("pt", "BR"))
        .replaceFirstChar { it.uppercase() }
    SilverStage(
        Modifier
            .padding(top = 16.dp)
            .fillMaxWidth()
            .height(262.dp)
            .combinedClickable(onClick = { vm.openCar(c) }, onLongClick = { vm.askCarActions(c) }),
    ) {
        Row(
            Modifier.fillMaxWidth().padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                (if (c.id == state.mainCarId) "Principal" else "Na garagem") + " · " + c.plate,
                style = bodyStyle(12.sp, FontWeight.SemiBold), color = z.ink,
                modifier = Modifier
                    .background(Color.White.copy(alpha = 0.7f), ZShape.pill)
                    .padding(horizontal = 12.dp, vertical = 7.dp),
            )
            Row(
                Modifier.background(z.ink, ZShape.pill).padding(horizontal = 12.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Box(Modifier.size(6.dp).background(if (pend > 0) StageWarn else StageOk, CircleShape))
                Text(
                    when (pend) { 0 -> "Em dia"; 1 -> "1 pendência"; else -> "$pend pendências" },
                    style = bodyStyle(12.sp, FontWeight.SemiBold), color = Color(0xFFF1F5F9),
                )
            }
        }
        Column(Modifier.padding(start = 20.dp, top = 62.dp)) {
            Text(c.name, style = headingStyle(28.sp, -0.03f).copy(fontWeight = FontWeight.Bold), color = z.ink, maxLines = 1)
            Text(
                c.year.toString() + (if (c.color != "—") " · ${c.color}" else ""),
                style = bodyStyle(13.sp), color = z.ink.copy(alpha = 0.75f),
            )
        }
        CarSilhouette(
            Modifier.align(Alignment.BottomEnd).offset(x = 36.dp, y = (-38).dp).width(300.dp),
        )
        Row(
            Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(Color.White.copy(alpha = 0.55f)),
        ) {
            HeroStat("Km atual", nkm(c.km), Modifier.weight(1f))
            HeroStat("Custo/km", if (exp.isEmpty()) "—" else brl(costPerKm(exp, c.km, state.today)), Modifier.weight(1f))
            HeroStat(month, brl0(monthTotal(exp, state.today.year, state.today.monthValue)), Modifier.weight(1f))
        }
    }
}

/** Pontos de status sobre a pílula marinho do estúdio (fixos: o fundo é escuro nos dois temas). */
private val StageOk = Color(0xFF4FD994)
private val StageWarn = Color(0xFFFFC94D)

@Composable
private fun HeroStat(label: String, value: String, modifier: Modifier) {
    val z = Z.c
    Column(modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
        Text(label.uppercase(), style = kickerStyle().copy(fontSize = 10.sp), color = z.ink.copy(alpha = 0.7f), maxLines = 1)
        Text(value, style = headingStyle(17.sp, -0.01f), color = z.ink, maxLines = 1)
    }
}

@Composable
private fun QuickActions(vm: ZelcarViewModel) {
    Row(Modifier.fillMaxWidth().padding(top = 12.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        QuickAction("Gasto", ZIcons.Plus, Modifier.weight(1f)) { vm.go(Dest.AddExpense, push = true) }
        QuickAction("Atualizar km", ZIcons.Odometer, Modifier.weight(1f)) { vm.go(Dest.Km, push = true) }
        QuickAction("Nota", ZIcons.TabLogbook, Modifier.weight(1f)) { vm.go(Dest.AddNote, push = true) }
    }
}

@Composable
private fun QuickAction(label: String, icon: List<String>, modifier: Modifier, onClick: () -> Unit) {
    val z = Z.c
    Column(
        modifier
            .height(78.dp)
            .zCard(ZShape.card)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        ZIcon(icon, size = 20.dp, tint = z.text)
        Text(label, style = bodyStyle(13.sp, FontWeight.SemiBold), color = z.text, maxLines = 1)
    }
}

/** Linha compacta para os demais carros (e os em compra, com borda tracejada). */
@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun CarRow(state: AppState, vm: ZelcarViewModel, c: CarEntity) {
    val z = Z.c
    val pend = pendingOf(state, c).size
    val checks = state.data.checks.filter { it.carId == c.id }
    val checked = checks.count { it.state != "unset" }
    val issues = checks.count { it.state == "issue" }
    val surface = if (c.buying) Modifier.dashedBorder(z.n400) else Modifier.zCard()
    Row(
        Modifier
            .fillMaxWidth()
            .clip(ZShape.card)
            .then(surface)
            .combinedClickable(
                onClick = { if (c.buying) vm.openBuyingChecklist() else vm.openCar(c) },
                onLongClick = { vm.askCarActions(c) },
            )
            .padding(horizontal = 14.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        if (c.buying) {
            Box(Modifier.size(52.dp).background(z.n200, ZShape.tile), contentAlignment = Alignment.Center) {
                Text(
                    buildAnnotatedString {
                        append("$checked")
                        withStyle(SpanStyle(fontSize = 11.sp, color = z.text.copy(alpha = 0.55f))) { append("/23") }
                    },
                    style = headingStyle(15.sp, 0f), color = z.text,
                )
            }
        } else {
            SilverStage(Modifier.size(52.dp), shape = ZShape.tile) {
                CarSilhouette(Modifier.align(Alignment.Center).width(42.dp), shadow = false)
            }
        }
        Column(Modifier.weight(1f)) {
            Text(c.name, style = headingStyle(16.sp, -0.01f), color = z.text, maxLines = 1)
            Muted(
                if (c.buying) "Em compra · " + (if (issues == 1) "1 problema" else "$issues problemas")
                else "${c.year} · ${nkm(c.km)} km · ${c.plate}",
                size = 12f, alpha = 0.65f,
            )
        }
        when {
            c.buying -> ZTag("Checklist", TagKind.Warn)
            pend > 0 -> ZTag(if (pend == 1) "1 pendência" else "$pend pendências", TagKind.Warn)
            else -> ZTag("Em dia", TagKind.Ok)
        }
    }
}
