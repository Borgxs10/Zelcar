package com.zelcar.app.ui.screens

import androidx.compose.foundation.background
import com.zelcar.app.ui.theme.kickerStyle
import com.zelcar.app.ui.theme.ZShape
import com.zelcar.app.ui.components.zCard
import com.zelcar.app.ui.components.SilverStage
import com.zelcar.app.ui.components.ProgressBar
import com.zelcar.app.ui.components.CarSilhouette
import com.zelcar.app.domain.RankedReminder
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.Alignment
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zelcar.app.domain.brl
import com.zelcar.app.domain.brl0
import com.zelcar.app.domain.costPerKm
import com.zelcar.app.domain.dmy
import com.zelcar.app.domain.monthTotal
import com.zelcar.app.domain.nkm
import com.zelcar.app.domain.toDate
import com.zelcar.app.ui.AppState
import com.zelcar.app.ui.CarMode
import com.zelcar.app.ui.Dest
import com.zelcar.app.ui.ZelcarViewModel
import com.zelcar.app.ui.components.BtnKind
import com.zelcar.app.ui.components.EmptyState
import com.zelcar.app.ui.components.Muted
import com.zelcar.app.ui.components.SectionLabel
import com.zelcar.app.ui.components.ZButton
import com.zelcar.app.ui.components.ZIcon
import com.zelcar.app.ui.components.ZIcons
import com.zelcar.app.ui.components.ZRow
import com.zelcar.app.ui.theme.Z
import com.zelcar.app.ui.theme.bodyStyle
import com.zelcar.app.ui.theme.headingStyle

@Composable
fun CarScreen(state: AppState, vm: ZelcarViewModel) {
    val z = Z.c
    val car = state.activeCar
    if (car == null) {
        ScreenScroll { Body { EmptyState("Nenhum carro", "Adicione um carro para ver a ficha.", "Adicionar carro", { vm.openAddCar(CarMode.Owned) }) } }
        return
    }
    val now = state.today
    val exp = state.carExpenses
    val cur = monthTotal(exp, now.year, now.monthValue)
    val prevD = now.minusMonths(1)
    val prev = monthTotal(exp, prevD.year, prevD.monthValue)
    val delta = if (prev > 0) Math.round((cur - prev) / prev * 100).toInt() else null
    val ranked = remindersOf(state, car)
    val next = ranked.firstOrNull()
    val pending = ranked.filter { it.days <= 45 }
    val cpk = if (exp.isEmpty()) "—" else brl(costPerKm(exp, car.km, now))

    ScreenScroll {
        Body(top = 8) {
            SilverStage(Modifier.fillMaxWidth().height(230.dp)) {
                Column(Modifier.padding(start = 20.dp, top = 20.dp)) {
                    Text(
                        (if (car.id == state.mainCarId) "PRINCIPAL" else "NA GARAGEM") + " · " + car.plate,
                        style = kickerStyle(), color = z.ink.copy(alpha = 0.7f),
                    )
                    Text(
                        car.name, style = headingStyle(30.sp, -0.035f).copy(fontWeight = FontWeight.Bold), color = z.ink,
                        maxLines = 2, modifier = Modifier.padding(top = 4.dp, end = 20.dp),
                    )
                    Text(
                        car.year.toString() + (if (car.color != "—") " · ${car.color}" else ""),
                        style = bodyStyle(13.sp), color = z.ink.copy(alpha = 0.75f),
                    )
                }
                CarSilhouette(Modifier.align(Alignment.BottomEnd).offset(x = 44.dp, y = (-14).dp).width(310.dp))
            }
            Row(Modifier.padding(top = 10.dp).height(IntrinsicSize.Max), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Metric("Km atual", nkm(car.km), "Atualizar agora", true, Modifier.weight(1f)) { vm.go(Dest.Km, push = true) }
                Metric("Custo por km", cpk, "últimos 90 dias", false, Modifier.weight(1f))
            }
            if (next != null) NextServiceCard(next, car.km, Modifier.padding(top = 10.dp)) { vm.go(Dest.Reminders) }
            Row(Modifier.padding(top = 10.dp).height(IntrinsicSize.Max), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Metric(
                    "Gasto no mês", brl0(cur),
                    if (delta == null) "sem mês anterior" else (if (delta >= 0) "+" else "") + "$delta% vs. mês anterior",
                    true, Modifier.weight(1f),
                ) { vm.go(Dest.Finance) }
                Metric(
                    "Pendências", pending.size.toString(),
                    if (pending.isEmpty()) "tudo em dia" else "em até 45 dias", false, Modifier.weight(1f),
                ) { vm.go(Dest.Reminders) }
            }
            SectionLabel("Verificações pendentes · ${pending.size}")
            pending.forEach { p ->
                ZRow(onClick = { vm.go(Dest.Reminders) }) {
                    ZIcon(ZIcons.Warn, tint = z.accent)
                    Column(Modifier.weight(1f)) {
                        Text(p.reminder.label, style = bodyStyle(15.sp), color = z.text)
                        Muted(dueText(p), size = 11.5f)
                    }
                    ZIcon(ZIcons.Chevron, tint = z.text.copy(alpha = 0.35f))
                }
            }
            SectionLabel("Últimos registros")
            exp.take(2).forEach { e ->
                ZRow(onClick = { vm.go(Dest.Finance) }) {
                    Column(Modifier.weight(1f)) {
                        Text("${e.cat} · ${e.title}", style = bodyStyle(15.sp), color = z.text)
                        Muted("${e.epochDay.toDate().dmy()} · ${nkm(e.km)} km", size = 11.5f)
                    }
                    Text(brl(e.value), style = headingStyle(18.sp, 0f), color = z.text)
                }
            }
            state.carNotes.take(1).forEach { n ->
                ZRow(onClick = { vm.go(Dest.Logbook) }) {
                    Column(Modifier.weight(1f)) {
                        Text("Nota · ${n.title}", style = bodyStyle(15.sp), color = z.text)
                        Muted("${n.epochDay.toDate().dmy()} · ${nkm(n.km)} km", size = 11.5f)
                    }
                    Text("›", style = headingStyle(18.sp, 0f), color = z.text)
                }
            }
            ZButton(
                "Registrar gasto", { vm.go(Dest.AddExpense, push = true) },
                Modifier.padding(top = 22.dp).fillMaxWidth(), kind = BtnKind.Primary,
            )
            Row(Modifier.padding(top = 10.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                ZButton("Transferir", { vm.go(Dest.Transfer, push = true) }, Modifier.weight(1f))
                ZButton("Relatório PDF", { vm.go(Dest.Report, push = true) }, Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun Metric(
    label: String, value: String, sub: String, accentSub: Boolean, modifier: Modifier,
    onClick: (() -> Unit)? = null,
) {
    val z = Z.c
    Column(
        modifier.fillMaxHeight().zCard().then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier).padding(16.dp),
    ) {
        Text(label, style = bodyStyle(12.sp), color = z.text.copy(alpha = 0.6f))
        Text(value, style = headingStyle(28.sp, -0.03f), color = z.text, maxLines = 1, modifier = Modifier.padding(top = 14.dp))
        Text(sub, style = bodyStyle(11.5.sp), color = if (accentSub) z.a700 else z.text.copy(alpha = 0.55f), maxLines = 2)
    }
}

/** Bloco largo do próximo serviço, com barra de progresso do intervalo. */
@Composable
private fun NextServiceCard(next: RankedReminder, km: Int, modifier: Modifier, onClick: () -> Unit) {
    val z = Z.c
    val r = next.reminder
    val badge = if (next.isKm) nkm(maxOf(0, next.remainKm ?: 0)) + " km" else "${maxOf(0, next.days)} dias"
    // Fração do intervalo já percorrida desde a última troca (só para lembretes por km).
    val frac: Float? = if (next.isKm && r.everyKm > 0) ((km - r.lastKm).toFloat() / r.everyKm).coerceIn(0f, 1f) else null
    Column(modifier.fillMaxWidth().zCard().clickable(onClick = onClick).padding(16.dp)) {
        Row(verticalAlignment = Alignment.Top) {
            Column(Modifier.weight(1f)) {
                Text("Próximo serviço", style = bodyStyle(12.sp), color = z.text.copy(alpha = 0.6f))
                Text(r.label, style = headingStyle(19.sp, -0.02f), color = z.text, modifier = Modifier.padding(top = 2.dp))
            }
            Text(
                badge, style = bodyStyle(12.sp, FontWeight.Bold), color = z.onAccent,
                modifier = Modifier.background(z.accent, ZShape.pill).padding(horizontal = 11.dp, vertical = 6.dp),
            )
        }
        if (frac != null) {
            ProgressBar(listOf(frac to z.accent), height = 8.dp, modifier = Modifier.padding(top = 14.dp))
            Row(Modifier.fillMaxWidth().padding(top = 8.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                Muted(nkm(r.lastKm) + " km", size = 12f)
                Muted(nkm(r.lastKm + r.everyKm) + " km", size = 12f)
            }
        } else {
            Muted(dueText(next), size = 12f, modifier = Modifier.padding(top = 8.dp))
        }
    }
}
