package com.kamal.kitchen3d.kml.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kamal.kitchen3d.kml.data.Templates
import com.kamal.kitchen3d.kml.quote.CutListEngine
import com.kamal.kitchen3d.kml.quote.QuoteEngine

@Composable
private fun SectionTitle(t: String) {
    Text(t, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Glass.InkSoft, modifier = Modifier.padding(top = 16.dp, bottom = 6.dp))
}

/**
 * Left drawer (glass): project name, new project, examples, quote summary (الديفي: first 8 lines
 * + HT/TVA/TTC) and cut-list summary. The saved-projects list arrives with local saving (Phase 3).
 */
@Composable
fun DrawerPanel(vm: KitchenViewModel, modifier: Modifier = Modifier) {
    val d = vm.design
    val quote = remember(d) { QuoteEngine.compute(d) }
    val cut = remember(d.items, d.handleStyle) { CutListEngine.summary(d) }
    Column(
        modifier.width(panelWidth(0.84f, 340)).fillMaxHeight()
            .glass(RoundedCornerShape(Glass.PanelRadius), strong = true)
            .verticalScroll(rememberScrollState()).padding(18.dp)
    ) {
        Text("Project", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Glass.Ink)
        Spacer(Modifier.height(8.dp))
        BasicTextField(
            value = vm.projectName, onValueChange = { vm.projectName = it }, singleLine = true,
            textStyle = TextStyle(fontSize = 16.sp, color = Glass.Ink),
            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(Color(0x66FFFFFF)).padding(12.dp)
        )
        Spacer(Modifier.height(10.dp))
        Box(
            Modifier.fillMaxWidth().height(44.dp).glassDark(RoundedCornerShape(22.dp))
                .clickable { vm.newProject(); vm.drawerOpen = false; vm.showToast("New project") },
            contentAlignment = Alignment.Center
        ) { Text("New project", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.SemiBold) }

        SectionTitle("Examples")
        for (t in Templates.examples) {
            Row(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).clickable {
                    vm.loadTemplate(t); vm.projectName = t.nameAr; vm.drawerOpen = false
                }.padding(horizontal = 8.dp, vertical = 10.dp)
            ) {
                Text(t.nameAr, fontSize = 15.sp, color = Glass.Ink, modifier = Modifier.weight(1f))
                Text("${t.itemCount}", fontSize = 13.sp, color = Glass.InkSoft)
            }
        }

        SectionTitle("الديفي")
        if (quote.lines.isEmpty()) {
            Text("—", color = Glass.InkSoft)
        } else {
            for (line in quote.lines.take(8)) {
                Row(Modifier.fillMaxWidth().padding(vertical = 3.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("${line.qty}× ${line.label}", fontSize = 12.sp, color = Glass.Ink, modifier = Modifier.weight(1f), maxLines = 2)
                    Text("${line.total}", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = Glass.Ink)
                }
            }
            Box(Modifier.fillMaxWidth().padding(vertical = 6.dp).height(1.dp).background(Glass.Hairline))
            TotalRow("HT", quote.ht)
            if (d.tva) TotalRow("TVA 20%", quote.tva)
            TotalRow("TTC", quote.ttc, bold = true)
        }

        SectionTitle("Cut list")
        Text(
            "Cabinets ${cut.cabinets} · Fronts ${cut.fronts} · Shelves ${cut.shelves}\n" +
                "Boards 244×122: ${cut.boards} (${"%.2f".format(java.util.Locale.US, cut.areaM2)} m², +15%)\n" +
                "Edge band: ${"%.1f".format(java.util.Locale.US, cut.edgeBandM)} m",
            fontSize = 12.sp, color = Glass.Ink
        )
    }
}

@Composable
private fun TotalRow(label: String, value: Int, bold: Boolean = false) {
    Row(Modifier.fillMaxWidth().padding(vertical = 2.dp), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, fontSize = 13.sp, fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal, color = Glass.Ink)
        Text("$value MAD", fontSize = 13.sp, fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal, color = Glass.Ink)
    }
}
