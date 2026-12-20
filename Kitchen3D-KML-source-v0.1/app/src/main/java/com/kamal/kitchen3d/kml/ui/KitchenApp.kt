package com.kamal.kitchen3d.kml.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kamal.kitchen3d.kml.plan2d.Plan2D
import kotlinx.coroutines.delay

/** Sky gradient: blue at the top fading to white near the ground. NO grid, NO numbers. */
@Composable
private fun SceneLayer(vm: KitchenViewModel) {
    Box(
        Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Glass.SkyTop, Glass.SkyMid, Glass.SkyBottom)))
    ) {
        if (vm.mode == ViewMode.D2) {
            Plan2D(vm)
        } else {
            val msg = when (vm.mode) {
                ViewMode.D3 -> "3D scene (Filament): not built yet — Phase 1"
                ViewMode.RENDER -> "render mode: not built yet — Phase 4"
                else -> "PT path tracer: not built yet — Phase 5"
            }
            Box(Modifier.align(Alignment.Center).glass(RoundedCornerShape(24.dp)).padding(horizontal = 22.dp, vertical = 14.dp)) {
                Text(msg, fontSize = 14.sp, color = Glass.Ink)
            }
        }
    }
}

@Composable
private fun Scrim(color: Color = Color.Transparent, onTap: () -> Unit) {
    Box(
        Modifier.fillMaxSize().background(color)
            .clickable(indication = null, interactionSource = remember { MutableInteractionSource() }, onClick = onTap)
    )
}

/** Root composable. Layout is physically fixed (LTR); Arabic text still shapes RTL inside Text. */
@Composable
fun KitchenApp(vm: KitchenViewModel, showWelcomeInitially: Boolean, onWelcomeSeen: () -> Unit) {
    var showWelcome by remember { mutableStateOf(showWelcomeInitially) }
    var showSizes by remember { mutableStateOf(false) }
    var showClear by remember { mutableStateOf(false) }

    LaunchedEffect(vm.toast) {
        if (vm.toast != null) { delay(3200); vm.clearToast() }
    }

    MaterialTheme(colorScheme = lightColorScheme()) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Box(Modifier.fillMaxSize()) {
                SceneLayer(vm)

                if (vm.presentation) {
                    // Presentation mode («عرض للزبون»): ALL UI hidden except screenshot + exit.
                    CameraButton(
                        { vm.showToast("Screenshot: not built yet (Phase 4)") },
                        Modifier.align(Alignment.TopStart).statusBarsPadding().padding(10.dp)
                    )
                    Box(Modifier.align(Alignment.TopEnd).statusBarsPadding().padding(10.dp)) {
                        RoundGlassButton(Icons.Outlined.Close, "خروج", size = 46) { vm.presentation = false }
                    }
                } else {
                    TopBar(vm, Modifier.align(Alignment.TopCenter).statusBarsPadding().padding(top = 8.dp))
                    CameraButton(
                        { vm.showToast("Screenshot: not built yet (Phase 4)") },
                        Modifier.align(Alignment.TopStart).statusBarsPadding().padding(start = 10.dp, top = 74.dp)
                    )
                    AddFab(
                        { vm.panel = if (vm.panel == PanelKind.ADD) PanelKind.NONE else PanelKind.ADD },
                        Modifier.align(Alignment.BottomEnd).navigationBarsPadding().padding(8.dp)
                    )
                    if (vm.selectedId != null) {
                        SelectionButtons(vm, Modifier.align(Alignment.BottomStart).navigationBarsPadding().padding(start = 10.dp, bottom = 10.dp))
                    }

                    // Right panel: below the pill, 8dp from the right and bottom edges.
                    if (vm.panel == PanelKind.ADD) {
                        Scrim { vm.panel = PanelKind.NONE }
                        AddUnitPanel(
                            vm,
                            Modifier.align(Alignment.TopEnd).statusBarsPadding()
                                .padding(top = 72.dp, end = 8.dp, bottom = 8.dp).navigationBarsPadding()
                                .fillMaxHeight()
                        )
                    }

                    if (vm.menu != MenuKind.NONE) {
                        Scrim { vm.menu = MenuKind.NONE }
                        val mod = Modifier.align(Alignment.TopEnd).statusBarsPadding().padding(top = 72.dp, end = 10.dp)
                        if (vm.menu == MenuKind.VIEW) ViewMenu(vm, mod)
                        else MoreMenu(vm, { a -> if (a == MoreAction.SIZES) showSizes = true else showClear = true }, mod)
                    }

                    if (vm.drawerOpen) {
                        Scrim(Color(0x40000000)) { vm.drawerOpen = false }
                        DrawerPanel(
                            vm,
                            Modifier.align(Alignment.TopStart).statusBarsPadding().padding(start = 8.dp, top = 8.dp, bottom = 8.dp)
                                .navigationBarsPadding()
                        )
                    }
                }

                vm.toast?.let { msg ->
                    ToastPill(msg, Modifier.align(Alignment.BottomCenter).navigationBarsPadding().padding(bottom = 96.dp))
                }

                if (showSizes) SizesDialog(vm.design, { w, d, h -> vm.setRoom(w, d, h); showSizes = false }, { showSizes = false })
                if (showClear) ClearAllDialog({ vm.clearAll(); showClear = false }, { showClear = false })
                if (showWelcome) {
                    WelcomeDialog(
                        onPick = { t ->
                            vm.loadTemplate(t)
                            if (t.id != "empty") vm.projectName = t.nameAr
                            showWelcome = false
                            onWelcomeSeen()
                        },
                        onDismiss = { showWelcome = false; onWelcomeSeen() }
                    )
                }
            }
        }
    }
}
