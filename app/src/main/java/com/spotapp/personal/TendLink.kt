package com.spotapp.personal

import java.net.URLEncoder

// The "Tell Tend" link. Only the workout's day and name are sent.
const val TEND_TITLE_MAX = 200
private val CONTROL = Regex("[\\u0000-\\u001F\\u007F-\\u009F\\u2028\\u2029]")
private val DAY = Regex("^[0-9]{4}-[0-9]{2}-[0-9]{2}$")

// A name that is empty, too long or holds a control character is left out; the day is still sent.
fun tendDoneLink(day: String, name: String): String? {
    if (!DAY.matches(day)) return null
    val base = "tend://completed?source=spot&day=$day"
    val title = name.trim()
    if (title.isEmpty() || title.length > TEND_TITLE_MAX || CONTROL.containsMatchIn(title)) return base
    return base + "&title=" + URLEncoder.encode(title, "UTF-8").replace("+", "%20")
}
