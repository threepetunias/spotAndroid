package com.spotapp.personal

// What's new: one numbered group per update, newest first. Same wording as the iPhone app (src/whatsNew.ts).
// To add an update: put a new group at the top and CURRENT_UPDATE follows.

class WhatsNewItem(val title: String, val text: String)
class WhatsNewUpdate(val n: Int, val date: String, val items: List<WhatsNewItem>)

val WHATS_NEW_UPDATES: List<WhatsNewUpdate> = listOf(
    WhatsNewUpdate(
        16, "9 Dec 2026",
        listOf(
            WhatsNewItem("Celebrate tab", "A new tab with a jar that fills with gold coins, one for every workout you finish. Set goals like 100 workouts this year or 2 a week and watch them fill."),
            WhatsNewItem("Yoga, Pilates and stretching", "Log just the minutes and class, or list the asanas you did. About 200 asanas are built in, you can add your own, and you can save flows like Sun Flow to add in one tap."),
            WhatsNewItem("Classes", "Add your classes in Settings and pick one from a list when you log yoga or Pilates."),
            WhatsNewItem("Resistance bands", "Resistance band is a new kind of equipment. Set up your own bands (name, color, weight) in Settings, then pick a band on each set."),
            WhatsNewItem("Left and right", "Turn on Left and right for body weight, free weights, machine and other exercises. Tag any set Left, Right or Both, or tap Add L and R to add a matching pair. Each set stays editable."),
            WhatsNewItem("Body weight exercises", "Body weight exercises can now log what you choose (for example time or reps only), like Other does."),
            WhatsNewItem("What’s new", "This page. Spot shows each new update once, and Settings, About, What’s new keeps the history."),
        ),
    ),
    WhatsNewUpdate(
        15, "22 Nov 2026",
        listOf(
            WhatsNewItem("More to log", "Each exercise can log weight, reps, time, distance, intensity, incline or something you name. Cardio is a new kind of equipment."),
            WhatsNewItem("Sets that start the way you like", "Choose how many sets a new exercise starts with, or start from last time."),
            WhatsNewItem("Timer keeps running", "The rest timer keeps counting when you leave the screen and alerts you when it ends."),
            WhatsNewItem("Ghost race", "The PR ghost race is animated. Tap a lane to see the numbers."),
            WhatsNewItem("More body parts", "Heart, mobility and power join the body parts, with their own colors."),
            WhatsNewItem("Move exercises by dragging", "Press and hold the handle on an exercise in your workout and drag it to a new place."),
            WhatsNewItem("Gentler on the battery", "Spot does less work in the background."),
        ),
    ),
)

val CURRENT_UPDATE: Int = WHATS_NEW_UPDATES.first().n

// The updates newer than the last one the person has seen, newest first.
fun unseenUpdates(seen: Int): List<WhatsNewUpdate> = WHATS_NEW_UPDATES.filter { it.n > seen }

fun parseSeen(v: String): Int = if (Regex("^\\d{1,3}$").matches(v)) v.toInt() else 0
