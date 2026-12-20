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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.kamal.kitchen3d.kml.data.Design
import com.kamal.kitchen3d.kml.data.LengthUnit
import com.kamal.kitchen3d.kml.data.Template
import com.kamal.kitchen3d.kml.data.Templates

@Composable
private fun GlassDialog(onDismiss: () -> Unit, content: @Composable () -> Unit) {
    Dialog(onDismissRequest = onDismiss) {
        Column(
            Modifier.width(panelWidth(0.8f, 380)).glass(RoundedCornerShape(Glass.PanelRadius), strong = true)
                .background(Color(0x66FFFFFF)).padding(20.dp)
        ) { content() }
    }
}

@Composable
private fun DialogButton(label: String, primary: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Box(
        modifier.height(44.dp)
            .then(if (primary) Modifier.glassDark(RoundedCornerShape(22.dp)) else Modifier.glassChip(RoundedCornerShape(22.dp)))
            .clickable(onClick = onClick).padding(horizontal = 20.dp),
        contentAlignment = Alignment.Center
    ) { Text(label, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = if (primary) Color.White else Glass.Ink) }
}

/** Welcome dialog: 5 examples + "new empty project". */
@Composable
fun WelcomeDialog(onPick: (Template) -> Unit, onDismiss: () -> Unit) {
    GlassDialog(onDismiss) {
        Text("Kitchen 3D KML", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Glass.Ink)
        Spacer(Modifier.height(12.dp))
        Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            for (t in Templates.examples) {
                Row(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(Color(0x66FFFFFF))
                        .clickable { onPick(t) }.padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(t.nameAr, fontSize = 15.sp, color = Glass.Ink, modifier = Modifier.weight(1f))
                    Text("${t.itemCount}", fontSize = 13.sp, color = Glass.InkSoft)
                }
            }
            DialogButton("New empty project", primary = true, onClick = { onPick(Templates.empty) }, modifier = Modifier.fillMaxWidth())
        }
    }
}

@Composable
fun ClearAllDialog(onConfirm: () -> Unit, onDismiss: () -> Unit) {
    GlassDialog(onDismiss) {
        Text("Clear all…", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Glass.Ink)
        Spacer(Modifier.height(8.dp))
        Text("Remove every unit from the room? (Undo is available.)", fontSize = 14.sp, color = Glass.InkSoft)
        Spacer(Modifier.height(16.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            DialogButton("Cancel", false, onDismiss)
            DialogButton("Clear all", true, onConfirm)
        }
    }
}

/** Room size dialog. Values shown in the project unit; stored in cm. */
@Composable
fun SizesDialog(design: Design, onApply: (Double, Double, Double) -> Unit, onDismiss: () -> Unit) {
    val factor = when (design.unit) { LengthUnit.CM -> 1.0; LengthUnit.MM -> 10.0; LengthUnit.INCH -> 1 / 2.54 }
    val suffix = when (design.unit) { LengthUnit.CM -> "cm"; LengthUnit.MM -> "mm"; LengthUnit.INCH -> "in" }
    fun show(cm: Double): String = "%.1f".format(java.util.Locale.US, cm * factor).removeSuffix(".0")
    var w by remember { mutableStateOf(show(design.roomW)) }
    var d by remember { mutableStateOf(show(design.roomD)) }
    var h by remember { mutableStateOf(show(design.roomH)) }
    GlassDialog(onDismiss) {
        Text("Sizes", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Glass.Ink)
        Spacer(Modifier.height(10.dp))
        val kb = KeyboardOptions(keyboardType = KeyboardType.Decimal)
        OutlinedTextField(w, { w = it }, label = { Text("Width ($suffix)") }, singleLine = true, keyboardOptions = kb, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(d, { d = it }, label = { Text("Depth ($suffix)") }, singleLine = true, keyboardOptions = kb, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(h, { h = it }, label = { Text("Height ($suffix)") }, singleLine = true, keyboardOptions = kb, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(16.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            DialogButton("Cancel", false, onDismiss)
            DialogButton("OK", true, {
                val nw = (w.toDoubleOrNull() ?: design.roomW * factor) / factor
                val nd = (d.toDoubleOrNull() ?: design.roomD * factor) / factor
                val nh = (h.toDoubleOrNull() ?: design.roomH * factor) / factor
                onApply(nw.coerceIn(100.0, 2000.0), nd.coerceIn(100.0, 2000.0), nh.coerceIn(200.0, 600.0))
            })
        }
    }
}
