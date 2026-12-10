package com.spotapp.personal

import android.content.Context
import android.content.Intent
import android.net.Uri

// Opens Tend with the workout's day and name.
fun tellTend(app: AppState, ctx: Context, day: String, name: String) {
    val link = tendDoneLink(day, name)
    if (link == null) {
        app.say("Could not tell Tend", "This workout has no day that can be sent.")
        return
    }
    try {
        ctx.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(link)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    } catch (e: Exception) {
        app.say("Tend could not be opened", "Make sure Tend is installed on this phone.")
    }
}
