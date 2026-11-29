package com.zelcar.app.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.zelcar.app.data.CarEntity
import com.zelcar.app.domain.RankedReminder
import com.zelcar.app.domain.dmyy
import com.zelcar.app.domain.nkm
import com.zelcar.app.domain.rankReminders
import com.zelcar.app.domain.toDate
import com.zelcar.app.ui.AppState
import com.zelcar.app.ui.theme.Z

/** Área rolável de uma tela (as ilustrações "hero" sangram até as bordas, então não há padding aqui). */
@Composable
fun ScreenScroll(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Column(modifier.fillMaxSize().verticalScroll(rememberScrollState()), content = content)
}

/** Conteúdo com as margens padrão do design (16dp nas laterais, 172dp embaixo para a barra de abas e o FAB). */
@Composable
fun Body(modifier: Modifier = Modifier, top: Int = 20, content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = top.dp, bottom = 172.dp),
        content = content,
    )
}

enum class HeroKind { Car, Checklist, Finance, Reminders, Logbook, Pairing }

/**
 * Antes desenhava a ilustração "blueprint" do topo de cada tela. Na direção visual "Garagem"
 * as telas abrem direto no título; fica só um respiro abaixo da barra superior.
 */
@Composable
@Suppress("UNUSED_PARAMETER")
fun ScreenHero(kind: HeroKind) {
    Spacer(Modifier.height(12.dp))
}

/** Lembretes do carro, ordenados por urgência. */
fun remindersOf(state: AppState, car: CarEntity): List<RankedReminder> =
    rankReminders(state.data.reminders.filter { it.carId == car.id }, car.km, state.today)

/** "Pendências" = lembretes que vencem em até 45 dias ou já venceram. */
fun pendingOf(state: AppState, car: CarEntity): List<RankedReminder> =
    remindersOf(state, car).filter { it.days <= 45 }

fun dueText(r: RankedReminder): String = when {
    r.isKm && (r.remainKm ?: 0) < 0 -> "atrasado em ${nkm(-(r.remainKm ?: 0))} km"
    r.isKm -> "vence em ${nkm(r.remainKm ?: 0)} km (~${r.days} dias)"
    r.days < 0 -> "atrasado há ${-r.days} dias · ${r.reminder.dueEpochDay.toDate().dmyy()}"
    else -> "vence em ${r.days} dias · ${r.reminder.dueEpochDay.toDate().dmyy()}"
}
