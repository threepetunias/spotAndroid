package com.spotapp.personal

import android.content.Context
import android.content.Intent
import android.net.Uri

// Opens Tend so it can mark a matching goal done. With no key words yet, offers the Settings page instead.
fun tellTend(app: AppState, ctx: Context, day: String) {
    val link = tendDoneLink(day, app.settings["tendWords"] ?: "")
    if (link == null) {
        app.ask("Add a key word first", "Add key words in Settings, Tend.", "Open Settings") { app.goSettings(Route.Page("tend")) }
        return
    }
    try {
        ctx.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(link)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    } catch (e: Exception) {
        app.say("Tend could not be opened", "Make sure Tend is installed on this phone.")
    }
}
