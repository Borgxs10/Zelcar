package com.zelcar.app.ui

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import com.zelcar.app.ui.theme.ZShape
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.zelcar.app.ui.components.ZIcon
import com.zelcar.app.ui.components.ZIcons
import com.zelcar.app.ui.screens.CarScreen
import com.zelcar.app.ui.screens.ChecklistScreen
import com.zelcar.app.ui.screens.FinanceScreen
import com.zelcar.app.ui.screens.GarageScreen
import com.zelcar.app.ui.screens.LogbookScreen
import com.zelcar.app.ui.screens.OnboardingScreen
import com.zelcar.app.ui.screens.PairingScreen
import com.zelcar.app.ui.screens.PaywallScreen
import com.zelcar.app.ui.screens.RemindersScreen
import com.zelcar.app.ui.screens.SettingsScreen
import com.zelcar.app.ui.sheets.AddCarSheet
import com.zelcar.app.ui.sheets.AddExpenseSheet
import com.zelcar.app.ui.sheets.AddNoteSheet
import com.zelcar.app.ui.sheets.CheckPickSheet
import com.zelcar.app.ui.sheets.IssueSheet
import com.zelcar.app.ui.sheets.KmSheet
import com.zelcar.app.ui.sheets.ReportSheet
import com.zelcar.app.ui.sheets.TransferSheet
import com.zelcar.app.ui.theme.Z
import com.zelcar.app.ui.theme.ZColors
import com.zelcar.app.ui.theme.bodyStyle
import com.zelcar.app.ui.theme.headingStyle
import kotlinx.coroutines.launch

@Composable
fun ZelcarRoot(vm: ZelcarViewModel) {
    val state by vm.state.collectAsStateWithLifecycle()
    if (!state.ui.loaded) {
        Box(Modifier.fillMaxSize().background(Z.c.canvas))
    } else {
        ZelcarScaffold(vm, state)
    }
}

/** Fundo do app: marinho com um brilho azul discreto no topo (claro: gelo azulado). */
private fun Modifier.zelcarBackground(z: ZColors): Modifier = this
    .background(z.canvas)
    .drawBehind {
        drawRect(
            Brush.radialGradient(
                listOf(Color(0xFF3B8FF0).copy(alpha = if (z.dark) 0.22f else 0.10f), Color.Transparent),
                center = Offset(size.width * 0.85f, -size.height * 0.08f), radius = size.width * 1.1f,
            ),
        )
    }

@Composable
private fun ZelcarScaffold(vm: ZelcarViewModel, state: AppState) {
    val z = Z.c
    val ui = state.ui
    val screen = ui.screen
    val context = LocalContext.current

    // Snackbar com "Desfazer" real (o ViewModel manda a ação de desfazer junto da mensagem).
    val snackHost = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    LaunchedEffect(Unit) {
        vm.snacks.collect { s ->
            snackHost.currentSnackbarData?.dismiss()
            scope.launch {
                val r = snackHost.showSnackbar(
                    message = s.message,
                    actionLabel = if (s.undo != null) "Desfazer" else null,
                    duration = SnackbarDuration.Short,
                )
                if (r == SnackbarResult.ActionPerformed) s.undo?.invoke()
            }
        }
    }

    // Permissão de notificações (Android 13+), pedida uma vez depois do onboarding.
    val notifLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { }
    var asked by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(state.settings.onboarded) {
        if (state.settings.onboarded && !asked && Build.VERSION.SDK_INT >= 33 && state.settings.notifReminders) {
            asked = true
            val granted = ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
                PackageManager.PERMISSION_GRANTED
            if (!granted) notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    BackHandler(enabled = ui.dialog != null || ui.pickId != null || (screen != Dest.Garage && screen != Dest.Onboarding)) {
        when {
            ui.dialog != null -> vm.closeDialog()
            ui.pickId != null -> vm.closePick()
            else -> vm.back()
        }
    }

    // Folha aberta mostra, por baixo, a tela que a abriu.
    val under = if (screen.sheet) (ui.stack.lastOrNull() ?: Dest.rootOf(screen.tab)) else screen
    val onboarding = screen == Dest.Onboarding

    Box(Modifier.fillMaxSize().zelcarBackground(z)) {
        Column(Modifier.fillMaxSize().imePadding().then(if (onboarding) Modifier.systemBarsPadding() else Modifier)) {
            if (!onboarding) {
                ZTopBar(
                    title = screen.appBarTitle,
                    back = screen.backIcon,
                    syncing = ui.syncing,
                    onNav = { vm.back() },
                    onSync = { vm.sync() },
                    onMore = { vm.go(Dest.Settings) },
                )
            }
            Box(Modifier.weight(1f).fillMaxWidth()) {
                ScreenHost(under, state, vm)
                // Espaço ocupado pela barra de abas flutuante (sobe o FAB e o snackbar acima dela).
                val navSpace = if (onboarding) 16.dp else 96.dp
                val fab = if (screen.sheet) null else fabFor(under)
                if (fab != null) {
                    ZFab(
                        label = fab,
                        onClick = {
                            when (under) {
                                Dest.Garage -> vm.openAddCar(CarMode.Owned)
                                Dest.Finance -> vm.go(Dest.AddExpense, push = true)
                                Dest.Logbook -> vm.go(Dest.AddNote, push = true)
                                else -> vm.addReminder()
                            }
                        },
                        modifier = Modifier.align(Alignment.BottomEnd).navigationBarsPadding()
                            .padding(end = 16.dp, bottom = navSpace),
                    )
                }
                SnackbarHost(
                    snackHost,
                    modifier = Modifier.align(Alignment.BottomCenter).navigationBarsPadding()
                        .padding(start = 16.dp, end = 16.dp, bottom = navSpace),
                    snackbar = { ZSnackbar(it) },
                )
                if (!onboarding) {
                    ZBottomBar(
                        selected = screen.tab,
                        onSelect = { vm.go(Dest.rootOf(it)) },
                        modifier = Modifier.align(Alignment.BottomCenter),
                    )
                }
            }
        }

        // Folhas, seletor do checklist e diálogos ficam por cima de tudo.
        when (screen) {
            Dest.AddExpense -> AddExpenseSheet(state, vm)
            Dest.AddNote -> AddNoteSheet(state, vm)
            Dest.Issue -> IssueSheet(state, vm)
            Dest.Km -> KmSheet(state, vm)
            Dest.AddCar -> AddCarSheet(state, vm)
            Dest.Transfer -> TransferSheet(state, vm)
            Dest.Report -> ReportSheet(state, vm)
            else -> Unit
        }
        if (ui.pickId != null) CheckPickSheet(state, vm)
        ui.dialog?.let { ZDialog(it, onDismiss = { vm.closeDialog() }) }
    }
}

private fun fabFor(dest: Dest): String? = when (dest) {
    Dest.Garage -> "Novo carro"
    Dest.Finance -> "Gasto"
    Dest.Logbook -> "Nota"
    Dest.Reminders -> "Lembrete"
    else -> null
}

@Composable
private fun ScreenHost(dest: Dest, state: AppState, vm: ZelcarViewModel) {
    when (dest) {
        Dest.Onboarding -> OnboardingScreen(vm)
        Dest.Car -> CarScreen(state, vm)
        Dest.Checklist -> ChecklistScreen(state, vm)
        Dest.Finance -> FinanceScreen(state, vm)
        Dest.Reminders -> RemindersScreen(state, vm)
        Dest.Logbook -> LogbookScreen(state, vm)
        Dest.Settings -> SettingsScreen(state, vm)
        Dest.Pairing -> PairingScreen(state, vm)
        Dest.Paywall -> PaywallScreen(state, vm)
        else -> GarageScreen(state, vm)
    }
}

// ─────────────────────────────────────────────────────────────
// Top app bar (56dp), navigation bar (80dp) e FAB estendido
// ─────────────────────────────────────────────────────────────
@Composable
private fun ZTopBar(
    title: String,
    back: Boolean,
    syncing: Boolean,
    onNav: () -> Unit,
    onSync: () -> Unit,
    onMore: () -> Unit,
) {
    val z = Z.c
    Row(
        Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .height(64.dp)
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButtonBox(onNav, if (back) "Voltar" else "Garagem") {
            ZIcon(if (back) ZIcons.Back else ZIcons.Menu, size = 20.dp, tint = z.text)
        }
        Text(
            title, style = headingStyle(20.sp, -0.02f).copy(fontWeight = FontWeight.Bold), color = z.text,
            modifier = Modifier.weight(1f).padding(horizontal = 12.dp), maxLines = 1,
        )
        IconButtonBox(onSync, "Sincronizar") { SyncIcon(syncing) }
        Box(Modifier.width(8.dp))
        IconButtonBox(onMore, "Configurações") { ZIcon(ZIcons.Dots, size = 20.dp, tint = z.text) }
    }
}

@Composable
private fun IconButtonBox(onClick: () -> Unit, label: String, content: @Composable () -> Unit) {
    val z = Z.c
    Box(
        Modifier
            .size(44.dp)
            .clip(CircleShape)
            .background(z.card, CircleShape)
            .border(1.dp, z.divider, CircleShape)
            .clickable(onClickLabel = label, onClick = onClick)
            .semantics { contentDescription = label },
        contentAlignment = Alignment.Center,
    ) { content() }
}

@Composable
private fun SyncIcon(syncing: Boolean) {
    val z = Z.c
    if (syncing) {
        val t = rememberInfiniteTransition(label = "sync")
        val angle by t.animateFloat(
            0f, 360f,
            infiniteRepeatable(tween(900, easing = LinearEasing)),
            label = "syncAngle",
        )
        ZIcon(ZIcons.Sync, Modifier.rotate(angle), size = 22.dp, tint = z.accent)
    } else {
        ZIcon(ZIcons.Sync, size = 22.dp, tint = z.text)
    }
}

/** Barra de abas em pílula flutuante: só ícones, a aba ativa vira um círculo no acento. */
@Composable
private fun ZBottomBar(selected: Tab?, onSelect: (Tab) -> Unit, modifier: Modifier = Modifier) {
    val z = Z.c
    Row(
        modifier
            .navigationBarsPadding()
            .padding(bottom = 16.dp)
            .shadow(18.dp, ZShape.pill, ambientColor = Color.Black, spotColor = Color.Black)
            .background(if (z.dark) Color(0xEB132A44) else Color(0xF2FFFFFF), ZShape.pill)
            .border(1.dp, z.divider, ZShape.pill)
            .padding(6.dp)
            .selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Tab.entries.forEach { tab ->
            val on = tab == selected
            Box(
                Modifier
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(if (on) z.accent else Color.Transparent, CircleShape)
                    .selectable(selected = on, role = Role.Tab, onClick = { onSelect(tab) })
                    .semantics { contentDescription = tab.label },
                contentAlignment = Alignment.Center,
            ) {
                ZIcon(tab.icon, size = 22.dp, tint = if (on) z.onAccent else z.text.copy(alpha = 0.7f))
            }
        }
    }
}

@Composable
private fun ZFab(label: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val z = Z.c
    Row(
        modifier
            .shadow(14.dp, ZShape.pill, ambientColor = z.accent, spotColor = z.accent)
            .clip(ZShape.pill)
            .background(z.accent, ZShape.pill)
            .clickable(onClick = onClick)
            .padding(start = 18.dp, end = 22.dp, top = 15.dp, bottom = 15.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        ZIcon(ZIcons.Plus, size = 20.dp, tint = z.onAccent)
        Text(label, style = bodyStyle(15.sp, FontWeight.Bold), color = z.onAccent)
    }
}
