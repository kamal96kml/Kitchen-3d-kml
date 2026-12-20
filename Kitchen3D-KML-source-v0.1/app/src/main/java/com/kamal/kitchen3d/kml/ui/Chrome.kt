package com.kamal.kitchen3d.kml.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Redo
import androidx.compose.material.icons.automirrored.outlined.Undo
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.FormatPaint
import androidx.compose.material.icons.outlined.Menu
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.OpenWith
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Bar button: 44dp tall, 40dp wide, round, dark line icon; active = white 70% fill. */
@Composable
fun BarButton(icon: ImageVector, desc: String, enabled: Boolean = true, active: Boolean = false, onClick: () -> Unit) {
    Box(
        Modifier
            .height(44.dp).width(40.dp)
            .clip(RoundedCornerShape(22.dp))
            .background(if (active) Color(0xB3FFFFFF) else Color.Transparent)
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            icon, contentDescription = desc,
            tint = if (enabled) Glass.Ink else Glass.Ink.copy(alpha = 0.28f),
            modifier = Modifier.size(22.dp)
        )
    }
}

/** Segmented 2D | 3D | render | PT switch inside a glass chip. Active = dark glass. */
@Composable
private fun ModeSwitch(vm: KitchenViewModel) {
    Row(Modifier.glassChip().padding(3.dp), verticalAlignment = Alignment.CenterVertically) {
        for (m in ViewMode.values()) {
            val active = vm.mode == m
            Box(
                Modifier
                    .height(34.dp)
                    .clip(CircleShape)
                    .then(if (active) Modifier.glassDark() else Modifier)
                    .clickable { vm.mode = m }
                    .padding(horizontal = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    m.label, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold,
                    color = if (active) Color.White else Glass.Ink
                )
            }
        }
    }
}

/** Floating glass pill: menu · mode switch · (name) · undo · redo · | · eye · roller · orbit · more. */
@Composable
fun TopBar(vm: KitchenViewModel, modifier: Modifier = Modifier) {
    Row(
        modifier
            .fillMaxWidth()
            .padding(horizontal = 10.dp)
            .height(56.dp)
            .glass(RoundedCornerShape(28.dp))
            .padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        BarButton(Icons.Outlined.Menu, "القائمة") { vm.drawerOpen = !vm.drawerOpen }
        Spacer(Modifier.width(6.dp))
        ModeSwitch(vm)
        Text(
            vm.projectName, fontSize = 12.sp, color = Glass.InkSoft, maxLines = 1,
            textAlign = TextAlign.Center, modifier = Modifier.weight(1f).padding(horizontal = 8.dp)
        )
        BarButton(Icons.AutoMirrored.Outlined.Undo, "تراجع (Undo)", enabled = vm.canUndo) { vm.undo() }
        BarButton(Icons.AutoMirrored.Outlined.Redo, "التراجع عن التراجع (Redo)", enabled = vm.canRedo) { vm.redo() }
        Box(Modifier.padding(horizontal = 6.dp).width(1.dp).height(24.dp).background(Glass.Hairline))
        BarButton(Icons.Outlined.Visibility, "العرض (View)") {
            vm.menu = if (vm.menu == MenuKind.VIEW) MenuKind.NONE else MenuKind.VIEW
        }
        BarButton(Icons.Outlined.FormatPaint, "الألوان (Color)") {
            vm.showToast("Color panel: not built yet (Phase 2)")
        }
        BarButton(Icons.Outlined.OpenWith, "وضع التحريك (Move units)", active = vm.moveMode) {
            vm.moveMode = !vm.moveMode
            vm.showToast(if (vm.moveMode) "وضع التحريك: اسحب أي عنصر بصباعك" else "وضع التحريك طافي")
        }
        BarButton(Icons.Outlined.MoreVert, "خيارات أخرى") {
            vm.menu = if (vm.menu == MenuKind.MORE) MenuKind.NONE else MenuKind.MORE
        }
    }
}

@Composable
private fun MenuRow(label: String, trailing: String? = null, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, fontSize = 15.sp, color = Glass.Ink, modifier = Modifier.weight(1f))
        if (trailing != null) Text(trailing, fontSize = 13.sp, color = Glass.InkSoft)
    }
}

/** Eye / View menu: camera presets, auto-rotate, dimension labels, presentation mode. */
@Composable
fun ViewMenu(vm: KitchenViewModel, modifier: Modifier = Modifier) {
    Column(modifier.width(panelWidth(0.6f, 280)).glass(RoundedCornerShape(24.dp), strong = true, radius = 24.dp).padding(8.dp)) {
        val later = "3D camera: not built yet (Phase 1)"
        MenuRow("Corner · زاوية") { vm.menu = MenuKind.NONE; vm.showToast(later) }
        MenuRow("Front · أمامي") { vm.menu = MenuKind.NONE; vm.showToast(later) }
        MenuRow("Top · علوي") { vm.menu = MenuKind.NONE; vm.showToast(later) }
        MenuRow("Side · جانبي") { vm.menu = MenuKind.NONE; vm.showToast(later) }
        MenuRow("Auto-rotate") { vm.menu = MenuKind.NONE; vm.showToast(later) }
        MenuRow("Dimension labels", if (vm.design.showDims) "ON" else "OFF") {
            vm.commit { it.copy(showDims = !it.showDims) }
            vm.menu = MenuKind.NONE
        }
        MenuRow("عرض للزبون") { vm.menu = MenuKind.NONE; vm.presentation = true }
    }
}

enum class MoreAction { SIZES, CLEAR }

/** More (Kitchen) menu: exact entries in the specified order. */
@Composable
fun MoreMenu(vm: KitchenViewModel, onAction: (MoreAction) -> Unit, modifier: Modifier = Modifier) {
    fun later(name: String, phase: Int) { vm.menu = MenuKind.NONE; vm.showToast("$name: not built yet (Phase $phase)") }
    Column(modifier.width(panelWidth(0.6f, 280)).glass(RoundedCornerShape(24.dp), strong = true, radius = 24.dp).padding(8.dp)) {
        MenuRow("Sizes") { vm.menu = MenuKind.NONE; onAction(MoreAction.SIZES) }
        MenuRow("Save image") { later("Save image", 4) }
        MenuRow("Save DAE") { later("Save DAE", 4) }
        MenuRow("Save project") { later("Save project", 3) }
        MenuRow("Export design file") { later("Export design file", 3) }
        MenuRow("Import design file") { later("Import design file", 3) }
        MenuRow("Settings") { later("Settings", 2) }
        MenuRow("Quote PDF (الديفي)") { later("Quote PDF", 4) }
        MenuRow("Share") { later("Share", 3) }
        MenuRow("Help") { later("Help", 2) }
        MenuRow("Clear all…") { vm.menu = MenuKind.NONE; onAction(MoreAction.CLEAR) }
    }
}

@Composable
fun RoundGlassButton(icon: ImageVector, desc: String, size: Int = 48, dark: Boolean = false, onClick: () -> Unit) {
    Box(
        Modifier.size(size.dp)
            .then(if (dark) Modifier.glassDark() else Modifier.glass(CircleShape, radius = (size / 2).dp))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = desc, tint = if (dark) Color.White else Glass.Ink, modifier = Modifier.size((size * 0.46f).dp))
    }
}

@Composable
fun SelectionButtons(vm: KitchenViewModel, modifier: Modifier = Modifier) {
    Row(modifier, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        RoundGlassButton(Icons.Outlined.Edit, "تعديل (Edit)") { vm.showToast("Module panel: not built yet (Phase 1)") }
        RoundGlassButton(Icons.Outlined.ContentCopy, "نسخ (Duplicate)") { vm.duplicateSelected() }
        RoundGlassButton(Icons.Outlined.Delete, "حذف (Delete)") { vm.deleteSelected() }
    }
}

@Composable
fun AddFab(onClick: () -> Unit, modifier: Modifier = Modifier) {
    Box(modifier) { RoundGlassButton(Icons.Outlined.Add, "Add Unit", size = 64, onClick = onClick) }
}

@Composable
fun CameraButton(onClick: () -> Unit, modifier: Modifier = Modifier) {
    Box(modifier) { RoundGlassButton(Icons.Outlined.PhotoCamera, "لقطة (Screenshot)", size = 46, onClick = onClick) }
}

/** One toast at a time: dark glass pill. Auto-dismiss is driven by the caller (3200 ms). */
@Composable
fun ToastPill(text: String, modifier: Modifier = Modifier) {
    Box(modifier.glassDark(RoundedCornerShape(24.dp)).padding(horizontal = 20.dp, vertical = 12.dp)) {
        Text(text, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Medium)
    }
}
