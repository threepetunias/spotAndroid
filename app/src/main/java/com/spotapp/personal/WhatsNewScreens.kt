package com.spotapp.personal

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// One numbered update with its list of changes.
@Composable
private fun UpdateBlock(u: WhatsNewUpdate) {
    val c = colors()
    Column(Modifier.padding(top = 12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("Update ${u.n}", Modifier.semantics { heading() }, color = c.ink, fontFamily = Serif, fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Text(u.date, color = c.muted, fontSize = 14.sp)
        for (i in u.items) Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(i.title, color = c.ink, fontSize = 17.sp, fontWeight = FontWeight.Bold)
            Text(i.text, color = c.muted, fontSize = 16.sp, lineHeight = 22.sp)
        }
    }
}

// Settings, About, What's new: every update, newest first.
@Composable
fun WhatsNewPage() {
    val c = colors()
    SPage("What's new") {
        Intro("Spot shows each update once when it arrives. Every update is kept here.")
        for (u in WHATS_NEW_UPDATES) UpdateBlock(u)
        Text("Everything before Update 15 came with the first version of Spot.", color = c.muted, fontSize = 15.sp, modifier = Modifier.padding(top = 20.dp, bottom = 24.dp))
    }
}

// Shown once on Home after an update: only the updates newer than the last one seen.
@Composable
fun WhatsNewDialog() {
    val app = LocalApp.current
    val c = colors()
    val seen = parseSeen(app.settings["seenUpdate"] ?: "0")
    var hidden by remember { mutableStateOf(false) }
    // A new install sees the welcome first, which marks the current update as seen.
    val list = if (app.settings["onboarded"] == "1") unseenUpdates(seen) else emptyList()
    if (list.isEmpty() || hidden) return
    fun dismiss(thenOpen: Boolean) {
        hidden = true
        app.setSetting("seenUpdate", CURRENT_UPDATE.toString()) { if (thenOpen) app.goSettings(Route.Page("whats-new")) }
    }
    AlertDialog(
        onDismissRequest = { dismiss(false) },
        containerColor = c.bg,
        title = { Text("What's new in Update $CURRENT_UPDATE", color = c.ink, fontFamily = Serif, fontWeight = FontWeight.Bold) },
        text = {
            Column(Modifier.fillMaxWidth().heightIn(max = 420.dp).verticalScroll(rememberScrollState())) {
                for (u in list) UpdateBlock(u)
            }
        },
        confirmButton = { TextButton({ dismiss(false) }, Modifier.heightIn(min = 48.dp)) { Text("Got it", color = c.accentText, fontWeight = FontWeight.Bold, fontSize = 16.sp) } },
        dismissButton = { TextButton({ dismiss(true) }, Modifier.heightIn(min = 48.dp)) { Text("See all updates", color = c.ink, fontSize = 16.sp) } },
    )
}
