package com.spotapp.personal

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private class PracticeLists(val flows: List<Flow>, val mine: List<Asana>, val classes: List<PracticeClass>, val lib: List<LibraryAsana>)

private enum class Panel { NONE, FLOW, ASANA, CLASS, BUILT_IN }

// Settings, Exercises, Asanas, flows and classes. Yoga, Pilates and stretching use these.
@Composable
fun AsanasPage() {
    val app = LocalApp.current
    val c = colors()
    val st = load("practice-lists") { PracticeLists(listFlows(), listMyAsanas(), listClasses(), libraryAsanas(true)) }
    var panel by remember { mutableStateOf(Panel.NONE) }
    var editId by remember { mutableStateOf<Long?>(null) }
    var name by remember { mutableStateOf("") }
    var group by remember { mutableStateOf("Mine") }
    var sides by remember { mutableStateOf(false) }
    val items = remember { mutableStateListOf<String>() }
    var query by remember { mutableStateOf("") }
    var picking by remember { mutableStateOf(false) }

    fun close() { panel = Panel.NONE; picking = false; editId = null; name = ""; group = "Mine"; sides = false; items.clear(); query = "" }
    fun openFlow(f: Flow?) { panel = Panel.FLOW; editId = f?.id; name = f?.name ?: ""; items.clear(); items.addAll(f?.items ?: emptyList()) }
    fun openAsana(a: Asana?) { panel = Panel.ASANA; editId = a?.id; name = a?.name ?: ""; group = a?.group ?: "Mine"; sides = a?.sides ?: false }
    fun openClass(k: PracticeClass?) { panel = Panel.CLASS; editId = k?.id; name = k?.name ?: "" }
    fun move(i: Int, d: Int) {
        val j = i + d
        if (j < 0 || j >= items.size) return
        val t = items[i]; items[i] = items[j]; items[j] = t
    }
    fun confirmDelete(what: String, run: () -> Unit) = app.ask("Delete this $what?", "Sessions you already logged keep what they had.", "Delete", true, run)

    SPage("Asanas, flows and classes") {
        Intro("For yoga, Pilates and stretching. Everything stays on this phone.")
        Loaded(st) { d ->
            @Composable
            fun section(title: String, empty: String, rows: List<Triple<String, String?, () -> Unit>>, addLabel: String, onAdd: () -> Unit) {
                Column(Modifier.padding(top = 22.dp)) {
                    Caption(title)
                    if (rows.isEmpty()) Text(empty, color = c.muted, fontSize = 16.sp, modifier = Modifier.padding(top = 6.dp))
                    rows.forEachIndexed { i, r ->
                        if (i > 0) Divider()
                        ListRow(r.first, sub = r.second, onClick = r.third, right = { SpotIcon("more", c.muted, 20.dp) })
                    }
                    Row(Modifier.padding(top = 8.dp)) { BigBtn(addLabel, onAdd, Modifier.weight(1f), secondary = true) }
                }
            }
            section("Your flows", "No flows yet. A flow is a saved list of asanas, like Sun Flow.",
                d.flows.map { f -> Triple(f.name, "${f.items.size} asanas", { openFlow(f) }) }, "+ New flow") { openFlow(null) }
            section("Your own asanas", "None yet. Asanas you add show up in the A to Z list with the built-in ones.",
                d.mine.map { a -> Triple(a.name, a.group + if (a.sides) " · left and right" else "", { openAsana(a) }) }, "+ Add an asana") { openAsana(null) }
            section("Your classes", "None yet. Add the classes you go to, then pick one when you log yoga or Pilates.",
                d.classes.map { k -> Triple(k.name, null, { openClass(k) }) }, "+ Add a class") { openClass(null) }
            val builtIn = d.lib.filter { !it.mine }
            val hiddenCount = builtIn.count { it.hidden }
            Column(Modifier.padding(top = 22.dp, bottom = 24.dp)) {
                Caption("Built-in asanas")
                ListRow("${builtIn.size} included", sub = if (hiddenCount > 0) "$hiddenCount hidden" else "Hide any you never use", onClick = { panel = Panel.BUILT_IN }, right = { SpotIcon("more", c.muted, 20.dp) })
            }
        }
    }

    val lists = (st as? Load.Ready)?.value

    if (panel == Panel.FLOW && !picking) SpotSheet(if (editId != null) "Edit flow" else "New flow", onClose = { close() }) {
        Field("Name", name, { name = it }, max = Limits.FLOW, placeholder = "Sun Flow")
        Text("Asanas, in order", color = c.ink, fontSize = 16.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 14.dp))
        Column(Modifier.heightIn(max = 220.dp).verticalScroll(rememberScrollState())) {
            if (items.isEmpty()) Text("Nothing added yet.", color = c.muted, fontSize = 15.sp, modifier = Modifier.padding(vertical = 8.dp))
            items.forEachIndexed { i, n ->
                Row(Modifier.fillMaxWidth().heightIn(min = 48.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("${i + 1}. $n", Modifier.weight(1f), color = c.ink, fontSize = 16.sp)
                    CircleBtn("up", "Move $n up", { move(i, -1) }, size = 44.dp, bg = androidx.compose.ui.graphics.Color.Transparent, iconSize = 18.dp)
                    CircleBtn("down", "Move $n down", { move(i, 1) }, size = 44.dp, bg = androidx.compose.ui.graphics.Color.Transparent, iconSize = 18.dp)
                    CircleBtn("close", "Remove $n", { items.removeAt(i) }, size = 44.dp, bg = androidx.compose.ui.graphics.Color.Transparent, iconSize = 18.dp)
                }
            }
        }
        Row(Modifier.padding(top = 8.dp)) { BigBtn("+ Add asanas", { picking = true }, Modifier.weight(1f), secondary = true) }
        Row(Modifier.padding(top = 10.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            BigBtn("Save", { val id = editId; val list = items.toList(); app.write({ saveFlow(id, name, list) }, then = { close() }) }, Modifier.weight(1f), enabled = name.trim().isNotEmpty())
            if (editId != null) BigBtn("Delete", { val id = editId!!; confirmDelete("flow") { app.write({ deleteFlow(id) }, then = { close() }) } }, Modifier.weight(1f), secondary = true)
        }
    }

    if (panel == Panel.FLOW && picking) SpotSheet("Pick asanas", onClose = { picking = false }) {
        Field("Search asanas", query, { query = it }, max = 40, placeholder = "Search asanas")
        val q = query.trim().lowercase()
        val list = (lists?.lib ?: emptyList()).filter { !it.hidden && (q.isEmpty() || it.name.lowercase().contains(q)) }.take(80)
        Column(Modifier.heightIn(max = 320.dp).verticalScroll(rememberScrollState())) {
            for (a in list) ListRow(a.name, sub = if (a.mine) "Yours" else a.group, onClick = { if (items.size < Limits.MAX_FLOW_ITEMS) items.add(a.name) }, right = { SpotIcon("plus", c.ink, 20.dp) })
        }
        Row(Modifier.padding(top = 10.dp)) { BigBtn("Done (${items.size} in the flow)", { picking = false }, Modifier.weight(1f)) }
    }

    if (panel == Panel.ASANA) SpotSheet(if (editId != null) "Edit asana" else "New asana", onClose = { close() }) {
        Field("Name", name, { name = it }, max = Limits.ASANA, placeholder = "Hamstring stretch")
        Column(Modifier.padding(top = 14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Caption("Group")
            ChipRows { for (g in ASANA_GROUPS) Chip(g, group == g, { group = g }) }
            ChipRows { Chip("Left and right", sides, { sides = !sides }) }
        }
        Row(Modifier.padding(top = 14.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            BigBtn("Save", { val id = editId; app.write({ saveAsana(id, name, group, sides) }, then = { close() }) }, Modifier.weight(1f), enabled = name.trim().isNotEmpty())
            if (editId != null) BigBtn("Delete", { val id = editId!!; confirmDelete("asana") { app.write({ deleteAsana(id) }, then = { close() }) } }, Modifier.weight(1f), secondary = true)
        }
    }

    if (panel == Panel.CLASS) SpotSheet(if (editId != null) "Edit class" else "New class", onClose = { close() }) {
        Field("Name", name, { name = it }, max = Limits.CLASS_NAME, placeholder = "Tuesday Vinyasa")
        Row(Modifier.padding(top = 14.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            BigBtn("Save", { val id = editId; app.write({ saveClass(id, name) }, then = { close() }) }, Modifier.weight(1f), enabled = name.trim().isNotEmpty())
            if (editId != null) BigBtn("Delete", { val id = editId!!; confirmDelete("class") { app.write({ deleteClass(id) }, then = { close() }) } }, Modifier.weight(1f), secondary = true)
        }
    }

    if (panel == Panel.BUILT_IN) SpotSheet("Built-in asanas", onClose = { close() }) {
        Text("Tap one to hide it from your lists, or to bring it back.", color = c.muted, fontSize = 15.sp, modifier = Modifier.padding(bottom = 6.dp))
        Column(Modifier.heightIn(max = 400.dp).verticalScroll(rememberScrollState())) {
            for (a in (lists?.lib ?: emptyList()).filter { !it.mine }) {
                ListRow(a.name, sub = if (a.hidden) "Hidden" else a.group, onClick = { app.write({ setAsanaHidden(a.name, !a.hidden) }) }, right = {
                    Text(if (a.hidden) "Show" else "Hide", color = if (a.hidden) c.accentText else c.muted, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                })
            }
        }
    }
}
