package com.spotapp.personal

import java.time.LocalDate

// Celebrate: one gold coin for every finished workout, plus goals. Pure helpers (no database), so they are easy to test.

val GOAL_KIND_LABELS = mapOf("workouts" to "Workouts", "minutes" to "Minutes")
val GOAL_PERIOD_LABELS = mapOf("week" to "Each week", "month" to "Each month", "year" to "This year")

fun goalPeriod(period: String): Period = when (period) {
    "week" -> Period.WEEK
    "month" -> Period.MONTH
    else -> Period.YEAR
}

fun goalTitle(g: Goal): String {
    val what = if (g.kind == "minutes") "${g.target} minutes" else if (g.target == 1L) "1 workout" else "${g.target} workouts"
    return when (g.period) {
        "week" -> "$what a week"
        "month" -> "$what a month"
        else -> "$what this year"
    }
}

data class GoalProgress(val goal: Goal, val current: Long, val from: String, val to: String, val weeksInARow: Int)

private val MONTH_NAMES = listOf("January", "February", "March", "April", "May", "June", "July", "August", "September", "October", "November", "December")

// A short line about pace for a year goal, such as "On pace to reach it in October". Empty when it does not apply.
fun paceLine(p: GoalProgress, today: String = todayStr()): String {
    if (p.goal.period != "year") return ""
    if (p.current >= p.goal.target) return "Done. Well done!"
    val now = LocalDate.parse(today)
    val days = maxOf(1L, java.time.temporal.ChronoUnit.DAYS.between(LocalDate.of(now.year, 1, 1), now) + 1)
    if (p.current <= 0) return "${p.goal.target} to go."
    val perDay = p.current.toDouble() / days
    val need = p.goal.target - p.current
    val daysLeft = Math.ceil(need / perDay).toLong()
    val whenDay = now.plusDays(daysLeft)
    if (whenDay.year != now.year) return "$need to go. At this pace it carries into next year."
    return "$need to go. On pace to reach it in ${MONTH_NAMES[whenDay.monthValue - 1]}."
}
