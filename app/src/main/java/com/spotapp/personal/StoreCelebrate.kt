package com.spotapp.personal

// Celebrate: coins are finished workouts; goals count workouts or minutes in a week, a month or a year.

fun Store.coinsBetween(from: String, to: String): Long =
    q.first("SELECT COUNT(*) FROM workouts WHERE done = 1 AND day >= ? AND day <= ?", from, to) { it.long(0) } ?: 0L

// Minutes written down on finished workouts between two days.
fun Store.minutesBetween(from: String, to: String): Long {
    val m = q.first(
        "SELECT SUM(s.minutes) FROM sets s JOIN workout_exercises e ON e.id = s.we_id JOIN workouts w ON w.id = e.workout_id " +
            "WHERE w.done = 1 AND s.done = 1 AND w.day >= ? AND w.day <= ?",
        from, to,
    ) { if (it.isNull(0)) 0.0 else it.dbl(0) } ?: 0.0
    return Math.round(m)
}

fun Store.countFor(kind: String, from: String, to: String): Long = if (kind == "minutes") minutesBetween(from, to) else coinsBetween(from, to)

fun Store.listGoals(): List<Goal> =
    q.map("SELECT id, kind, period, target FROM goals ORDER BY id") { Goal(it.long(0), it.str(1), it.str(2), it.long(3)) }
        .filter { it.kind in GOAL_KINDS && it.period in GOAL_PERIODS }

fun Store.saveGoal(id: Long?, kind: String, period: String, target: Long): Long {
    val k = cleanOneOf(kind, "Goal kind", GOAL_KINDS)
    val p = cleanOneOf(period, "Goal period", GOAL_PERIODS)
    val t = cleanInt(target, "Goal target", 1, Limits.MAX_GOAL_TARGET)
    if (id != null) {
        val i = cleanInt(id, "Goal", 1, 1_000_000_000)
        q.exec("UPDATE goals SET kind = ?, period = ?, target = ? WHERE id = ?", k, p, t, i)
        return i
    }
    if (q.count("SELECT COUNT(*) FROM goals") >= Limits.MAX_GOALS) throw InputError("At most ${Limits.MAX_GOALS} goals.")
    return q.insert("INSERT INTO goals (kind, period, target) VALUES (?, ?, ?)", k, p, t)
}

fun Store.deleteGoal(id: Long) {
    q.exec("DELETE FROM goals WHERE id = ?", cleanInt(id, "Goal", 1, 1_000_000_000))
}

// Where each goal stands now. For weekly goals also: how many weeks in a row (counting back from the last full week,
// plus this week when it is already met) reached the target.
fun Store.goalProgress(goals: List<Goal>, today: String = todayStr()): List<GoalProgress> = goals.map { g ->
    val r = periodRange(goalPeriod(g.period), 0, today)
    val current = countFor(g.kind, r.from, r.to)
    var weeks = 0
    if (g.period == "week") {
        if (current >= g.target) weeks += 1
        var off = -1
        while (off >= -104) {
            val w = periodRange(Period.WEEK, off, today)
            if (countFor(g.kind, w.from, w.to) >= g.target) weeks += 1 else break
            off -= 1
        }
    }
    GoalProgress(g, current, r.from, r.to, weeks)
}

// The coins for the jar: finished workouts this calendar year.
fun Store.coinsThisYear(today: String = todayStr()): Long {
    val r = periodRange(Period.YEAR, 0, today)
    return coinsBetween(r.from, r.to)
}
