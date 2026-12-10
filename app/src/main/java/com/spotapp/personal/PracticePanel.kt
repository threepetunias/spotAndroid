package com.spotapp.personal

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private class PracticeData(val p: Practice, val classes: List<PracticeClass>, val flows: List<Flow>, val lib: List<LibraryAsana>)

private enum class PSheet { NONE, CLASS, ASANAS, FLOWS }

// Yoga, Pilates and stretching: log just minutes and a class, or list the asanas and flows you did.
// The minutes are the normal "Time" row above. Everything here belongs to this one exercise in this workout.
@Composable
fun PracticePanel(weId: Long) {
    val app = LocalApp.current
    val c = colors()
    val st = load("practice", weId) { PracticeData(getPractice(weId), listClasses(), listFlows(), libraryAsanas()) }
    var sheet by remember { mutableStateOf(PSheet.NONE) }
    val picked = remember { mutableStateMapOf<String, Boolean>() }
    val sides = remember { mutableStateMapOf<String, Boolean>() }
    var query by remember { mutableStateOf("") }
    var group by remember { mutableStateOf("All") }
    val open = remember { mutableStateMapOf<Long, Boolean>() }

    fun closeSheet() { sheet = PSheet.NONE; picked.clear(); sides.clear(); query = ""; group = "All" }
    val d = (st as? Load.Ready)?.value ?: return
    val p = d.p
    val cls = d.classes.firstOrNull { it.id == p.classId }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Caption("How to log it")
            ChipRows {
                Chip("Just log it", !p.listMode, { app.write({ setPracticeListMode(weId, false) }) })
                Chip("List asanas", p.listMode, { app.write({ setPracticeListMode(weId, true) }) })
            }
        }
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Caption("Class")
            Row(
                Modifier.fillMaxWidth().heightIn(min = 50.dp).clip(RoundedCornerShape(14.dp)).background(c.card).border(1.5.dp, c.edge, RoundedCornerShape(14.dp))
                    .clickable(role = Role.Button, onClickLabel = "Choose a class") { sheet = PSheet.CLASS }
                    .semantics { contentDescription = "Class: ${cls?.name ?: "None"}. Tap to choose." }.padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(cls?.name ?: "None", Modifier.weight(1f), color = c.ink, fontSize = 17.sp)
                SpotIcon("down", c.muted, 18.dp)
            }
        }

        if (p.listMode) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Caption("What I did")
                if (p.asanas.isEmpty()) Text("Nothing listed yet.", color = c.muted, fontSize = 16.sp)
                for (a in p.asanas) {
                    Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(c.card).padding(horizontal = 14.dp, vertical = 8.dp)) {
                        Row(Modifier.fillMaxWidth().heightIn(min = 44.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Column(Modifier.weight(1f)) {
                                Text(a.name, color = c.ink, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                                val sub = if (a.flow) "Flow · ${a.members.size} asanas" else if (a.sides) "Left · Right" else ""
                                if (sub.isNotEmpty()) Text(sub, color = c.muted, fontSize = 14.sp)
                            }
                            if (a.flow) Chip(if (open[a.id] == true) "Hide" else "Show", false, { open[a.id] = open[a.id] != true })
                            CircleBtn("close", "Remove ${a.name}", { app.write({ removeWeAsana(a.id) }) }, size = 44.dp, bg = androidx.compose.ui.graphics.Color.Transparent, iconSize = 20.dp)
                        }
                        if (a.flow && open[a.id] == true) Text(a.members.joinToString(", "), color = c.muted, fontSize = 15.sp, lineHeight = 21.sp, modifier = Modifier.padding(bottom = 6.dp))
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    BigBtn("+ Add asanas", { sheet = PSheet.ASANAS }, Modifier.weight(1f), secondary = true)
                    BigBtn("+ Add a flow", { sheet = PSheet.FLOWS }, Modifier.weight(1f), secondary = true)
                }
            }
        } else {
            Text("Just the minutes and class are saved. Choose List asanas to write down what you did.", color = c.muted, fontSize = 15.sp)
        }
    }

    if (sheet == PSheet.CLASS) SpotSheet("Class", onClose = { closeSheet() }) {
        Column(Modifier.heightIn(max = 360.dp).verticalScroll(rememberScrollState())) {
            SheetRow("close", "None") { closeSheet(); app.write({ setPracticeClass(weId, null) }) }
            for (k in d.classes) SheetRow("check", k.name) { closeSheet(); app.write({ setPracticeClass(weId, k.id) }) }
            SheetRow("cog", "Add or change classes in Settings") { closeSheet(); app.goSettings(Route.Page("asanas")) }
        }
    }

    if (sheet == PSheet.ASANAS) SpotSheet("Add asanas", onClose = { closeSheet() }) {
        Field("Search asanas", query, { query = it }, max = 40, placeholder = "Search asanas (try warrior)")
        val groups = listOf("All") + d.lib.map { it.group }.distinct()
        Box(Modifier.padding(top = 8.dp)) { ChipRows { for (g in groups) Chip(g, group == g, { group = g }) } }
        val q = query.trim().lowercase()
        val shown = d.lib.filter { (group == "All" || it.group == group) && (q.isEmpty() || it.name.lowercase().contains(q) || it.sanskrit.lowercase().contains(q)) }
        val chosen = picked.filter { it.value }.keys.toList()
        Column(Modifier.padding(top = 8.dp).heightIn(max = 300.dp).verticalScroll(rememberScrollState())) {
            if (shown.isEmpty()) Text("No asana matches. Add your own in Settings.", color = c.muted, fontSize = 16.sp, modifier = Modifier.padding(vertical = 12.dp))
            for (a in shown) {
                val on = picked[a.name] == true
                Row(Modifier.fillMaxWidth().heightIn(min = 52.dp), verticalAlignment = Alignment.CenterVertically) {
                    Row(
                        Modifier.weight(1f).heightIn(min = 52.dp).clickable(role = Role.Checkbox, onClickLabel = a.name) { picked[a.name] = !on },
                        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Box(
                            Modifier.size(26.dp).clip(RoundedCornerShape(7.dp)).background(if (on) c.accent else c.card).border(2.dp, if (on) c.accent else c.edge, RoundedCornerShape(7.dp)),
                            contentAlignment = Alignment.Center,
                        ) { if (on) SpotIcon("check", c.onAccent, 16.dp) }
                        Column(Modifier.weight(1f)) {
                            Text(a.name, color = c.ink, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                            Text(listOf(if (a.mine) "Yours" else "", a.sanskrit, a.group).filter { it.isNotEmpty() }.joinToString(" · "), color = c.muted, fontSize = 13.sp)
                        }
                    }
                    if (on) Chip("L + R", sides[a.name] ?: a.sides, { sides[a.name] = !(sides[a.name] ?: a.sides) })
                }
            }
        }
        Row(Modifier.padding(top = 10.dp)) {
            BigBtn(if (chosen.isEmpty()) "Add" else "Add ${chosen.size}", {
                val items = chosen.map { n -> n to (sides[n] ?: d.lib.firstOrNull { it.name == n }?.sides ?: false) }
                closeSheet()
                app.write({ addWeAsanas(weId, items) })
            }, Modifier.weight(1f), enabled = chosen.isNotEmpty())
        }
    }

    if (sheet == PSheet.FLOWS) SpotSheet("Add a flow", onClose = { closeSheet() }) {
        Column(Modifier.heightIn(max = 360.dp).verticalScroll(rememberScrollState())) {
            if (d.flows.isEmpty()) Text("You have no flows yet. Make one in Settings.", color = c.muted, fontSize = 16.sp, modifier = Modifier.padding(vertical = 8.dp))
            for (f in d.flows) SheetRow("list", "${f.name} · ${f.items.size} asanas") { closeSheet(); app.write({ addWeFlow(weId, f.id) }) }
            SheetRow("cog", "Make or change flows in Settings") { closeSheet(); app.goSettings(Route.Page("asanas")) }
        }
    }
}
