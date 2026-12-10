import com.spotapp.personal.*

var passed = 0
var failed = 0
fun check(name: String, ok: Boolean) { if (ok) passed++ else { failed++; println("FAIL: $name") } }
fun rejects(name: String, block: () -> Unit) {
    try { block(); failed++; println("FAIL (not rejected): $name") } catch (e: InputError) { passed++ }
}
fun <T> eq(name: String, a: T, b: T) { if (a == b) passed++ else { failed++; println("FAIL: $name  got=$a want=$b") } }

fun v5(): MutableMap<String, Any?> = linkedMapOf(
    "app" to "spot", "version" to 5L,
    "locations" to listOf(linkedMapOf("id" to 1L, "name" to "Gym A", "icon" to "gym", "color" to "#0F5E5C")),
    "workout_types" to listOf(linkedMapOf("id" to 1L, "name" to "Strength", "icon" to "barbell")),
    "exercises" to listOf(linkedMapOf("id" to 1L, "name" to "Bench", "icon" to "", "equipment" to "machine", "movement" to "push", "cues" to "Chest up\nSlow down", "archived" to 0L, "link" to "")),
    "exercise_body_parts" to listOf(linkedMapOf("exercise_id" to 1L, "part" to "chest")),
    "ex_tags" to listOf(linkedMapOf("id" to 1L, "name" to "Warm-up")),
    "exercise_ex_tags" to listOf(linkedMapOf("exercise_id" to 1L, "tag_id" to 1L)),
    "exercise_locations" to listOf(linkedMapOf("exercise_id" to 1L, "location_id" to 1L, "machine" to "Chest press")),
    "workouts" to listOf(linkedMapOf("id" to 1L, "title" to "Thu 5 Nov · Gym A", "day" to "2026-11-05", "done" to 1L, "note" to "", "location_id" to 1L, "type_id" to 1L)),
    "workout_exercises" to listOf(linkedMapOf("id" to 1L, "workout_id" to 1L, "exercise_id" to 1L, "position" to 0L, "status" to "done", "note" to "", "location_id" to null)),
    "sets" to listOf(linkedMapOf("id" to 1L, "we_id" to 1L, "position" to 0L, "weight" to 42.5, "reps" to 10L, "done" to 1L)),
    "tags" to listOf(
        linkedMapOf("id" to 1L, "name" to "Health", "kind" to "health", "parent_id" to null),
        linkedMapOf("id" to 2L, "name" to "Knee", "kind" to "health", "parent_id" to 1L),
        linkedMapOf("id" to 3L, "name" to "Left knee", "kind" to "health", "parent_id" to 2L),
    ),
    "tag_links" to listOf(linkedMapOf("id" to 1L, "tag_id" to 3L, "workout_id" to 1L, "we_id" to null, "severity" to 2L)),
    "settings" to linkedMapOf("theme" to "evening", "palette" to "moss", "onboarded" to "1", "bpArms" to "#112233", "widgetOrder" to "fun,today,garden,balance,week", "voice" to "nope"),
)
fun parse(m: Map<String, Any?>) = parseBackup(Json.write(m))
@Suppress("UNCHECKED_CAST")
fun mut(m: MutableMap<String, Any?>, key: String, f: (MutableMap<String, Any?>) -> Unit): MutableMap<String, Any?> {
    val rows = (m[key] as List<Map<String, Any?>>).map { LinkedHashMap(it) as MutableMap<String, Any?> }
    f(rows[0]); m[key] = rows; return m
}

// A version 7 file: the version 5 file with everything that came in with versions 6 and 7.
fun v7(): MutableMap<String, Any?> {
    val m = v5()
    m["version"] = 7L
    mut(m, "exercises") { it["start_mode"] = ""; it["tracks"] = ""; it["other_label"] = ""; it["sides"] = 1L }
    mut(m, "sets") { it["intensity"] = 0.0; it["incline"] = 0.0; it["minutes"] = 0.0; it["distance"] = 0.0; it["other"] = 0.0; it["side"] = "L"; it["band_id"] = 1L }
    m["bands"] = listOf(linkedMapOf("id" to 1L, "name" to "Red", "color" to "#B35C6B", "weight" to 15.0))
    return m
}

fun main() {
    // ---- validate
    eq("trim", cleanText("  hi ", "X", 1, 5), "hi")
    rejects("empty") { cleanText("  ", "X", 1, 5) }
    rejects("long") { cleanText("abcdef", "X", 1, 5) }
    rejects("ctrl") { cleanText("a\u0001b", "X", 1, 5) }
    rejects("newline when not allowed") { cleanText("a\nb", "X", 1, 5) }
    eq("newline allowed", cleanText("a\nb", "X", 1, 5, true), "a\nb")
    rejects("not text") { cleanText(5L, "X", 1, 5) }
    eq("optional empty", cleanOptionalText(null, "X", 5), "")
    eq("int", cleanInt(5.0, "X", 0, 10), 5L)
    rejects("int frac") { cleanInt(5.5, "X", 0, 10) }
    rejects("int range") { cleanInt(11L, "X", 0, 10) }
    rejects("int nan") { cleanInt(Double.NaN, "X", 0, 10) }
    rejects("num inf") { cleanNum(Double.POSITIVE_INFINITY, "X", 0.0, 10.0) }
    rejects("oneOf") { cleanOneOf("z", "X", listOf("a", "b")) }
    eq("day ok", cleanDay("2026-11-09"), "2026-11-09")
    rejects("day bad") { cleanDay("2026-02-30") }
    rejects("day shape") { cleanDay("2026-2-3") }
    rejects("day range") { cleanDay("1999-01-01") }
    eq("param id", paramId("42"), 42L)
    rejects("param id bad") { paramId("4x") }
    rejects("param id zero") { paramId("0") }
    rejects("param id null") { paramId(null) }
    eq("param or null", paramIdOrNull("abc"), null)
    eq("parseTyped", parseTyped("12,5"), 12.5)
    eq("parseTyped bad", parseTyped("1e5"), null)
    eq("parseTyped dot", parseTyped("."), null)
    eq("link ok", cleanLink("https://example.com/a"), "https://example.com/a")
    rejects("link js") { cleanLink("javascript:alert(1)") }
    rejects("link file") { cleanLink("file:///etc/passwd") }
    rejects("link nodot") { cleanLink("http://localhost") }
    eq("link empty", cleanLink(""), "")
    eq("hex", cleanHex("#aabbcc"), "#AABBCC")
    rejects("hex bad") { cleanHex("red") }

    // ---- dates
    eq("titleDay", titleDay("2026-11-05"), "Thu 5 Nov")
    eq("monthName", monthName(2026, 10), "Nov 2026")
    eq("addDays", addDays("2026-11-30", 1), "2026-12-01")

    // ---- json
    eq("json round", Json.parse(Json.write(linkedMapOf("a" to listOf(1L, 2.5, "x\n\"y", null, true)))), linkedMapOf("a" to listOf(1L, 2.5, "x\n\"y", null, true)) as Any?)
    for (bad in listOf("{", "[1,]", "{\"a\":1,}", "{\"a\":1}x", "'a'", "{\"a\":1,\"a\":2}", "01", "1.", "\"\\q\"", "nul", "")) {
        try { Json.parse(bad); failed++; println("FAIL json accepted: $bad") } catch (e: JsonError) { passed++ }
    }
    try { Json.parse("[".repeat(100) + "]".repeat(100)); failed++; println("FAIL deep") } catch (e: JsonError) { passed++ }
    eq("json unicode", Json.parse("\"\\u00e9\""), "é" as Any?)

    // ---- backup v5
    val b = parse(v5())
    eq("b exercises", b.exercises.size, 1)
    eq("b equipment", b.exercises[0].equipment, "machine")
    eq("b cues", b.exercises[0].cues, "Chest up\nSlow down")
    eq("b sets weight", b.sets[0].weight, 42.5)
    eq("b link severity", b.links[0].severity, 2)
    eq("b we loc null", b.wes[0].locationId, null)
    eq("b settings theme", b.settings["theme"], "evening")
    eq("b settings palette", b.settings["palette"], "moss")
    eq("b settings no onboarded", b.settings.containsKey("onboarded"), false)
    eq("b settings color", b.settings["bpArms"], "#112233")
    eq("b settings order", b.settings["widgetOrder"], "fun,today,garden,balance,week")
    eq("b settings invalid dropped", b.settings.containsKey("voice"), false)
    eq("insert order", tagInsertOrder(b.tags.reversed()).map { it.id }, listOf(1L, 2L, 3L))
    rejects("not json") { parseBackup("hello") }
    rejects("empty") { parseBackup("") }
    rejects("array") { parseBackup("[]") }
    rejects("other app") { parse(v5().also { it["app"] = "tend" }) }
    rejects("version 6") { parse(v5().also { it["version"] = 6L }) }
    rejects("version text") { parse(v5().also { it["version"] = "5" }) }
    rejects("missing sets") { parse(v5().also { it.remove("sets") }) }
    rejects("big weight") { parse(mut(v5(), "sets") { it["weight"] = 99999.0 }) }
    rejects("neg reps") { parse(mut(v5(), "sets") { it["reps"] = -1L }) }
    rejects("frac reps") { parse(mut(v5(), "sets") { it["reps"] = 1.5 }) }
    rejects("bad day") { parse(mut(v5(), "workouts") { it["day"] = "2026-13-01" }) }
    rejects("bad status") { parse(mut(v5(), "workout_exercises") { it["status"] = "x" }) }
    rejects("orphan set") { parse(mut(v5(), "sets") { it["we_id"] = 9L }) }
    rejects("orphan we") { parse(mut(v5(), "workout_exercises") { it["workout_id"] = 9L }) }
    rejects("orphan loc") { parse(mut(v5(), "workouts") { it["location_id"] = 9L }) }
    rejects("we loc orphan") { parse(mut(v5(), "workout_exercises") { it["location_id"] = 9L }) }
    rejects("bad link") { parse(mut(v5(), "exercises") { it["link"] = "javascript:1" }) }
    rejects("link not text") { parse(mut(v5(), "exercises") { it["link"] = 5L }) }
    rejects("bad part") { parse(mut(v5(), "exercise_body_parts") { it["part"] = "tail" }) }
    rejects("bad icon") { parse(mut(v5(), "exercises") { it["icon"] = "../x" }) }
    rejects("bad place icon") { parse(mut(v5(), "locations") { it["icon"] = "castle" }) }
    rejects("bad place color") { parse(mut(v5(), "locations") { it["color"] = "#123456" }) }
    rejects("push w/o equipment") { parse(mut(v5(), "exercises") { it["equipment"] = "" }) }
    rejects("ctrl in name") { parse(mut(v5(), "exercises") { it["name"] = "a\u0000b" }) }
    rejects("link to group") { parse(mut(v5(), "tag_links") { it["tag_id"] = 1L }) }
    rejects("link both") { parse(mut(v5(), "tag_links") { it["we_id"] = 1L }) }
    rejects("link neither") { parse(mut(v5(), "tag_links") { it["workout_id"] = null }) }
    rejects("severity 6") { parse(mut(v5(), "tag_links") { it["severity"] = 6L }) }
    rejects("dup exercise ids") {
        val m = v5(); @Suppress("UNCHECKED_CAST") val l = m["exercises"] as List<Map<String, Any?>>; m["exercises"] = l + l; parse(m)
    }
    rejects("tag kind mismatch") {
        val m = v5(); @Suppress("UNCHECKED_CAST") val l = (m["tags"] as List<Map<String, Any?>>).map { LinkedHashMap(it) }
        l[1]["kind"] = "general"; m["tags"] = l; parse(m)
    }
    rejects("tag loop") {
        val m = v5(); @Suppress("UNCHECKED_CAST") val l = (m["tags"] as List<Map<String, Any?>>).map { LinkedHashMap(it) }
        l[0]["parent_id"] = 3L; m["tags"] = l; parse(m)
    }
    rejects("too deep tags") {
        val m = v5(); @Suppress("UNCHECKED_CAST") val l = (m["tags"] as List<Map<String, Any?>>).map { LinkedHashMap(it) }.toMutableList()
        l.add(linkedMapOf("id" to 4L, "name" to "Deep", "kind" to "health", "parent_id" to 3L)); m["tags"] = l; parse(m)
    }
    rejects("dup tag names") {
        val m = v5(); @Suppress("UNCHECKED_CAST") val l = (m["tags"] as List<Map<String, Any?>>).map { LinkedHashMap(it) }
        l[1]["name"] = "HEALTH"; m["tags"] = l; parse(m)
    }
    rejects("dup location names") {
        val m = v5(); @Suppress("UNCHECKED_CAST") val l = (m["locations"] as List<Map<String, Any?>>).map { LinkedHashMap(it) }.toMutableList()
        l.add(linkedMapOf("id" to 2L, "name" to "gym a", "icon" to "gym", "color" to "")); m["locations"] = l; parse(m)
    }
    rejects("dup body part") {
        val m = v5(); @Suppress("UNCHECKED_CAST") val l = m["exercise_body_parts"] as List<Map<String, Any?>>; m["exercise_body_parts"] = l + l; parse(m)
    }
    rejects("too large") { parseBackup("x".repeat(Limits.MAX_BACKUP_BYTES + 1)) }

    // ---- older backups
    val v1: Map<String, Any?> = linkedMapOf(
        "app" to "spot", "version" to 1L,
        "exercises" to listOf(
            linkedMapOf("id" to 1L, "name" to "Press", "machine" to "M1", "gym" to "Home Gym", "cues" to "", "archived" to 0L),
            linkedMapOf("id" to 2L, "name" to "Curl", "machine" to "", "gym" to "home gym", "cues" to "", "archived" to 0L),
            linkedMapOf("id" to 3L, "name" to "Run", "machine" to "", "gym" to "", "cues" to "", "archived" to 0L),
        ),
        "workouts" to listOf(linkedMapOf("id" to 1L, "title" to "W", "day" to "2025-01-02", "done" to 0L, "note" to "")),
        "workout_exercises" to listOf(linkedMapOf("id" to 1L, "workout_id" to 1L, "exercise_id" to 1L, "position" to 0L, "status" to "todo", "note" to "")),
        "sets" to listOf(linkedMapOf("id" to 1L, "we_id" to 1L, "position" to 0L, "weight" to 10L, "reps" to 5L, "done" to 0L)),
        "tags" to listOf(
            linkedMapOf("id" to 1L, "name" to "Sore", "kind" to "health"),
            linkedMapOf("id" to 2L, "name" to "Notes", "kind" to "general"),
        ),
        "tag_links" to listOf(linkedMapOf("id" to 1L, "tag_id" to 1L, "workout_id" to 1L, "we_id" to null, "severity" to 3L)),
    )
    val o1 = parse(v1)
    eq("v1 locations", o1.locations.size, 1)
    eq("v1 location name", o1.locations[0].name, "Home Gym")
    eq("v1 location icon", o1.locations[0].icon, "home")
    eq("v1 exloc", o1.exLocs.size, 2)
    eq("v1 equipment machine", o1.exercises[0].equipment, "machine")
    eq("v1 equipment none", o1.exercises[2].equipment, "")
    eq("v1 tag groups", o1.tags.map { it.name }.sorted(), listOf("Health", "Notes", "Notes 2", "Sore"))
    eq("v1 sore under health", o1.tags.first { it.name == "Sore" }.parentId, o1.tags.first { it.name == "Health" }.id)
    eq("v1 types empty", o1.types.size, 0)
    val o3 = parse(linkedMapOf<String, Any?>("app" to "spot", "version" to 3L) + v1.filterKeys { it !in listOf("app", "version") }.let { m ->
        m.toMutableMap().also { it["locations"] = emptyList<Any?>(); it["workout_types"] = emptyList<Any?>(); it["exercise_locations"] = emptyList<Any?>()
            it["exercises"] = listOf(linkedMapOf("id" to 1L, "name" to "Press", "icon" to "", "equipment" to "cable", "cues" to "", "archived" to 0L))
            it["tags"] = listOf(linkedMapOf("id" to 1L, "name" to "Parent", "kind" to "health", "parent_id" to null), linkedMapOf("id" to 2L, "name" to "Child", "kind" to "health", "parent_id" to 1L))
            it["tag_links"] = listOf(linkedMapOf("id" to 1L, "tag_id" to 2L, "workout_id" to 1L, "we_id" to null, "severity" to null))
            it["workouts"] = listOf(linkedMapOf("id" to 1L, "title" to "W", "day" to "2025-01-02", "done" to 0L, "note" to "", "location_id" to null, "type_id" to null))
            it["workout_exercises"] = listOf(linkedMapOf("id" to 1L, "workout_id" to 1L, "exercise_id" to 1L, "position" to 0L, "status" to "todo", "note" to "", "location_id" to null))
        }
    })
    eq("v3 keeps tree", o3.tags.size, 2)
    eq("v3 movement empty", o3.exercises[0].movement, "")

    // ---- stats
    eq("week range", periodRange(Period.WEEK, 0, "2026-11-09"), DayRange("2026-11-09", "2026-11-15"))
    eq("week range sunday", periodRange(Period.WEEK, 0, "2026-11-15"), DayRange("2026-11-09", "2026-11-15"))
    eq("week prev", periodRange(Period.WEEK, -1, "2026-11-09"), DayRange("2026-11-02", "2026-11-08"))
    eq("month range", periodRange(Period.MONTH, 0, "2026-11-09"), DayRange("2026-11-01", "2026-11-30"))
    eq("month prev jan", periodRange(Period.MONTH, -1, "2026-01-15"), DayRange("2025-12-01", "2025-12-31"))
    eq("feb leap", periodRange(Period.MONTH, 0, "2028-02-10"), DayRange("2028-02-01", "2028-02-29"))
    eq("year range", periodRange(Period.YEAR, 0, "2026-11-09"), DayRange("2026-01-01", "2026-12-31"))
    eq("all range from", periodRange(Period.ALL, 0, "2026-11-09").from, "2000-01-01")
    eq("bloom", listOf(0, 1, 3, 4, 9, 10).map { bloomLevel(it) }, listOf(0, 1, 1, 2, 2, 3))
    eq("tip none", balanceTip(0, 0).pushPct, 50)
    eq("tip even", balanceTip(5, 5).title, "Nicely balanced")
    eq("tip push", balanceTip(8, 2).title, "Leaning push")
    eq("tip pull", balanceTip(2, 8).title, "Leaning pull")
    eq("tip edge 60", balanceTip(3, 2).title, "Nicely balanced")
    val f0 = funCompare(5.0, "lb")
    eq("fun start", f0.label, "a good start"); eq("fun start progress", f0.progress, 0.25)
    val f1 = funCompare(100.0, "lb")
    eq("fun dogs", f1.label, "golden retrievers"); eq("fun count", f1.count, 1.4)
    eq("fun kg", funCompare(120.0, "kg").label, "refrigerators")
    eq("fun big", funCompare(48000.0, "lb").count, 2.0)
    eq("streak none", streakWeeks(emptyList(), "2026-11-09"), 0)
    val wk = listOf("2026-11-02", "2026-11-03", "2026-11-05", "2026-10-26", "2026-10-27", "2026-10-30", "2026-10-19", "2026-10-20")
    eq("streak 2 weeks, this week open", streakWeeks(wk, "2026-11-09"), 2)
    eq("streak counts current", streakWeeks(wk + listOf("2026-11-09", "2026-11-10", "2026-11-11"), "2026-11-11"), 3)
    eq("streak dup days", streakWeeks(listOf("2026-11-02", "2026-11-02", "2026-11-02"), "2026-11-09"), 0)
    eq("percent", enoughForPercent(4), false)
    eq("percentOf zero", percentOf(1, 0), 0)

    // ---- snapshot
    fun item(s: String, n: String, vararg d: Boolean) = WorkoutLikeItem(s, n, d.toList())
    val w = WorkoutLike(7, "Thu 5 Nov", false, "Gym A", listOf(item("done", "Squat", true, true), item("todo", "Bench", true, false, false), item("todo", "Row", false)))
    eq("today", todayInfo(w), TodayInfo(7, "Thu 5 Nov", "Gym A", 1, 3, false))
    eq("progress", progressInfo(w), ProgressInfo(7, "Thu 5 Nov", "Bench", "Set 2 of 3", "Row", 1, 3))
    eq("started", hasStarted(w), true)
    eq("not started", hasStarted(WorkoutLike(1, "x", false, "", listOf(item("todo", "A", false)))), false)
    eq("finished no progress", progressInfo(WorkoutLike(1, "x", true, "", listOf(item("done", "A", true)))), null)
    eq("empty no progress", progressInfo(WorkoutLike(1, "x", false, "", emptyList())), null)
    eq("all done", progressInfo(WorkoutLike(1, "x", false, "", listOf(item("done", "A", true))))?.exercise, "All exercises done")
    eq("null workout", progressInfo(null), null)
    eq("last set clamp", progressInfo(WorkoutLike(1, "x", false, "", listOf(item("todo", "A", true, true))))?.setText, "Set 2 of 2")
    val wd = weekDays("2026-11-09", listOf(TrainedDay("2026-11-10", "", "#112233", ""), TrainedDay("2026-11-12", "", "", "")))
    eq("weekdays letters", wd.map { it.label }.joinToString(""), "MTWTFSS")
    eq("weekdays trained", wd.map { it.trained }, listOf(false, true, false, true, false, false, false))
    eq("weekdays color", wd[1].color, "#112233"); eq("weekdays default", wd[3].color, "#0F5E5C")
    eq("record", recordInfo(PrRow(1, "Bench", "", 42.5, 8, "2026-11-05", null, "Gym A", "lb")), RecordInfo("42.5 lb", "Bench", "Nov 5 · Gym A"))
    eq("fun info", funInfo(funCompare(5.0, "lb"), "lb", "month").headline, "A good start")
    eq("fun info eyebrow", funInfo(funCompare(100.0, "lb"), "lb", "week").eyebrow, "This week you lifted")

    // ---- drag order / log groups / format / voice
    val hs = listOf(50f, 50f, 50f)
    eq("target stay", targetIndex(hs, 1, 0f), 1); eq("target down", targetIndex(hs, 0, 60f), 1); eq("target up", targetIndex(hs, 2, -120f), 0)
    eq("target past end", targetIndex(hs, 0, 999f), 2); eq("target empty", targetIndex(emptyList(), 0, 5f), 0)
    eq("move down", moveKey(listOf("a", "b", "c"), 0, 1), listOf("b", "a", "c")); eq("move off end", moveKey(listOf("a", "b"), 1, 1), null)
    eq("same order", sameOrder(listOf("a"), listOf("a")), true)
    val g = groupByMonth(listOf("2026-11-05", "2026-11-01", "2026-10-30", "2026-11-02")) { it }
    eq("groups", g.map { it.month to it.items.size }, listOf("Nov 2026" to 2, "Oct 2026" to 1, "Nov 2026" to 1))
    eq("open newest", isMonthOpen(false, emptyMap(), "Nov 2026", 0), true); eq("closed old", isMonthOpen(false, emptyMap(), "Oct 2026", 1), false)
    eq("chosen wins", isMonthOpen(false, mapOf("Oct 2026" to true), "Oct 2026", 1), true); eq("searching opens", isMonthOpen(true, emptyMap(), "Oct 2026", 3), true)
    eq("num int", num(5.0), "5"); eq("num frac", num(2.456), "2.46")
    eq("summarize", summarize(listOf(SetLite(60.0, 10), SetLite(60.0, 10), SetLite(55.0, 8)), "lb"), "60 × 10, 10 · 55 × 8 lb")
    eq("summarize empty", summarize(emptyList()), "No sets")
    eq("finish one", finishLine("gentle", 1, 1), "Nicely done. 1 set across 1 exercise, logged.")
    eq("sample callout", sampleLine("callout"), "Done. 9 sets across 3 exercises. That is what you did today.")
    eq("guess icon", guessPlaceIcon("My Home"), "home"); eq("guess default", guessPlaceIcon("Iron Works"), "gym")
    eq("card order default", readCardOrder("x,y"), HOME_WIDGETS); eq("card order ok", readCardOrder("fun,today,garden,balance,week")[0], "fun")
    eq("card order dup", readCardOrder("today,today,garden,balance,week"), HOME_WIDGETS)
    eq("setting valid", validSettingValue("palette", "gold"), true); eq("setting invalid", validSettingValue("palette", "neon"), false)
    eq("setting unknown key", validSettingValue("bogus", "on"), false); eq("setting color", validSettingValue("bpCore", "#abcdef"), true)
    eq("settings all have defaults", SETTING_KEYS.all { SETTING_DEFAULTS.containsKey(it) }, true)
    eq("defaults valid", SETTING_KEYS.all { validSettingValue(it, SETTING_DEFAULTS.getValue(it)) }, true)
    eq("push pull", pushPullOn(SETTING_DEFAULTS, "machine"), true); eq("push pull cardio", pushPullOn(SETTING_DEFAULTS, "cardio"), false)

    // ---- set logic (update 15)
    val s60 = SetNums(weight = 60.0, reps = 10); val s65 = SetNums(weight = 65.0, reps = 8)
    eq("plan last", planSets("last", listOf(s60, s65), 4, true), listOf(s60, s65))
    eq("plan last none", planSets("last", emptyList(), 4, true), List(4) { BLANK_SET })
    eq("plan default fills", planSets("default", listOf(s60, s65), 4, true), listOf(s60, s65, s65, s65))
    eq("plan one", planSets("one", listOf(s60, s65), 4, true), listOf(s60))
    eq("plan one none", planSets("one", emptyList(), 4, true), listOf(BLANK_SET))
    eq("plan rounds start as one", planSets("default", emptyList(), 4, false), listOf(BLANK_SET))
    eq("fields weight reps", fieldsFor(listOf("weight", "reps"), "", "lb", 5.0).map { it.key }, listOf("weight", "reps"))
    eq("fields cardio", fieldsFor(listOf("time", "distance", "intensity", "incline"), "", "kg", 1.0).map { it.unit }, listOf("min", "km", "level", "%"))
    eq("fields other label", fieldsFor(listOf("other"), "Laps", "lb", 1.0)[0].label, "Laps"); eq("fields other blank", fieldsFor(listOf("other"), "", "lb", 1.0)[0].label, "Other")
    eq("row word set", rowWord(listOf("weight", "reps")), "set"); eq("row word round", rowWord(listOf("time", "distance")), "round")
    eq("set line classic", setLine(s60, listOf("weight", "reps"), "", "lb"), "60 lb × 10")
    eq("set line cardio", setLine(SetNums(minutes = 30.0, distance = 2.5, intensity = 6.0), listOf("time", "distance", "intensity"), "", "lb"), "30 min · 2.5 mi · level 6")
    eq("with number", withNumber(s60, "reps", 12.0).reps, 12); eq("number of", numberOf(s65, "weight"), 65.0)
    eq("bump no drift", bumped(0.1, 0.1, 100.0, 1) + bumped(0.2, 0.1, 100.0, 1), 0.5)
    eq("bump floor", bumped(0.0, 5.0, 100.0, -1), 0.0); eq("bump ceiling", bumped(99.0, 5.0, 100.0, 1), 100.0)
    eq("move up after last done", moveUpTarget(listOf("done", "todo", "todo", "todo"), 3), 1)
    eq("move up when none done", moveUpTarget(listOf("todo", "todo", "todo"), 2), 0)
    eq("no move when already there", moveUpTarget(listOf("done", "todo", "todo"), 1), null)
    eq("never moves down", moveUpTarget(listOf("todo", "done", "done"), 0), null)
    eq("move bad index", moveUpTarget(listOf("todo"), 5), null)
    eq("move item", moveItem(listOf("a", "b", "c"), 2, 0), listOf("c", "a", "b")); eq("move item bad", moveItem(listOf("a"), 3, 0), listOf("a"))

    val bike = WorkoutLike(1, "t", false, "g", listOf(WorkoutLikeItem("todo", "Bike", listOf(true, false), true)))
    eq("round wording", progressInfo(bike)?.setText, "Round 2 of 2")
    val curl = WorkoutLike(1, "t", false, "g", listOf(WorkoutLikeItem("todo", "Curl", listOf(false))))
    eq("set wording", progressInfo(curl)?.setText, "Set 1 of 1")

    // ---- bands and left and right (update 16)
    val sL = SetNums(weight = 20.0, reps = 10, side = "L", bandId = 3L); val sR = SetNums(weight = 20.0, reps = 10, side = "R", bandId = 3L)
    eq("set line left", setLine(sL, listOf("weight", "reps"), "", "lb"), "20 lb × 10 · Left")
    eq("set line right", setLine(sR, listOf("weight", "reps"), "", "lb"), "20 lb × 10 · Right")
    eq("set line no side", setLine(s60, listOf("weight", "reps"), "", "lb"), "60 lb × 10")
    eq("band label with weight", bandLabel("Red", 15.0, "lb"), "Red · 15 lb"); eq("band label without weight", bandLabel("Red short", 0.0, "lb"), "Red short")
    eq("plan keeps side and band", planSets("last", listOf(sL, sR), 4, true), listOf(sL, sR))
    eq("blank set has no side", BLANK_SET.side, ""); eq("blank set has no band", BLANK_SET.bandId, null)
    eq("describeSets lists sides", describeSets(listOf(SetLite(20.0, 10, sL), SetLite(20.0, 9, sR.copy(reps = 9))), listOf("weight", "reps"), "", "lb"), "20 lb × 10 · Left · 20 lb × 9 · Right")
    eq("describeSets without sides is the short form", describeSets(listOf(SetLite(60.0, 10), SetLite(60.0, 8)), listOf("weight", "reps"), "", "lb"), "60 × 10, 8 lb")
    eq("band exercise starts as reps", defaultTracks("resistance_band"), listOf("reps")); eq("band exercise has no places", needsPlace("resistance_band"), false)
    eq("body weight can choose", hasTrackChoice("body_weight"), true); eq("body weight default", exerciseTracks("body_weight", ""), listOf("weight", "reps"))
    eq("body weight keeps a choice", exerciseTracks("body_weight", "reps,time"), listOf("reps", "time"))
    eq("sides equipment", listOf("body_weight", "free_weights", "machine", "other").all { hasSides(it) }, true)
    eq("no sides for cardio, cable or a band", listOf("cardio", "cardio_open", "cable", "resistance_band", "").none { hasSides(it) }, true)
    val b7 = parse(v7())
    eq("v7 reads sides", b7.exercises[0].sides, 1); eq("v7 reads bands", b7.bands.map { it.name }, listOf("Red"))
    eq("v7 reads a set side and band", b7.sets[0].nums.side to b7.sets[0].nums.bandId, "L" to 1L)
    val b5 = parse(v5())
    eq("v5 file has no bands", b5.bands.size, 0); eq("v5 file has no sides", b5.exercises[0].sides, 0); eq("v5 set has no side", b5.sets[0].nums.side, "")
    rejects("v7: bad side") { parse(mut(v7(), "sets") { it["side"] = "Z" }) }
    rejects("v7: band that is not there") { parse(mut(v7(), "sets") { it["band_id"] = 9L }) }
    rejects("v7: sides on equipment without it") { parse(mut(v7(), "exercises") { it["equipment"] = "cardio_open"; it["movement"] = ""; it["sides"] = 1L }) }
    rejects("v7: sides not 0 or 1") { parse(mut(v7(), "exercises") { it["sides"] = 2L }) }
    rejects("v7: two bands, same name") { parse(v7().also { it["bands"] = listOf(linkedMapOf("id" to 1L, "name" to "Red", "color" to "", "weight" to 0.0), linkedMapOf("id" to 2L, "name" to "RED", "color" to "", "weight" to 0.0)) }) }
    rejects("v7: band weight huge") { parse(mut(v7(), "bands") { it["weight"] = 99999.0 }) }
    rejects("v7: bad band color") { parse(mut(v7(), "bands") { it["color"] = "#123456" }) }
    rejects("v7: bands missing") { parse(v7().also { it.remove("bands") }) }
    rejects("version 10") { parse(v7().also { it["version"] = 10L }) }

    // ---- update 16, part 2: version 8 files, goals, asanas, classes, flows, What's new ----
    fun v8(): MutableMap<String, Any?> {
        val m = v7()
        m["version"] = 8L
        m["exercises"] = listOf(
            linkedMapOf("id" to 1L, "name" to "Bench", "icon" to "", "equipment" to "machine", "movement" to "push", "cues" to "", "archived" to 0L, "link" to "", "start_mode" to "", "tracks" to "", "other_label" to "", "sides" to 1L),
            linkedMapOf("id" to 2L, "name" to "Yoga", "icon" to "yoga", "equipment" to "practice", "movement" to "", "cues" to "", "archived" to 0L, "link" to "", "start_mode" to "", "tracks" to "", "other_label" to "", "sides" to 0L),
        )
        m["workout_exercises"] = (m["workout_exercises"] as List<*>) + listOf(linkedMapOf("id" to 2L, "workout_id" to 1L, "exercise_id" to 2L, "position" to 1L, "status" to "done", "note" to "", "location_id" to null))
        m["goals"] = listOf(linkedMapOf("id" to 1L, "kind" to "workouts", "period" to "year", "target" to 100L))
        m["classes"] = listOf(linkedMapOf("id" to 1L, "name" to "Tuesday Vinyasa"))
        m["asanas"] = listOf(linkedMapOf("id" to 1L, "name" to "Hamstring stretch", "grp" to "Mine", "sides" to 1L))
        m["asana_hidden"] = listOf(linkedMapOf("name" to "Corpse Pose"))
        m["flows"] = listOf(linkedMapOf("id" to 1L, "name" to "Sun Flow"))
        m["flow_items"] = listOf(linkedMapOf("flow_id" to 1L, "position" to 0L, "name" to "Mountain Pose"), linkedMapOf("flow_id" to 1L, "position" to 1L, "name" to "Hamstring stretch"))
        m["we_practice"] = listOf(linkedMapOf("we_id" to 2L, "class_id" to 1L, "list_mode" to 1L))
        m["we_asanas"] = listOf(
            linkedMapOf("id" to 1L, "we_id" to 2L, "position" to 0L, "name" to "Sun Flow", "sides" to 0L, "flow" to 1L, "members" to "Mountain Pose\nHamstring stretch"),
            linkedMapOf("id" to 2L, "we_id" to 2L, "position" to 1L, "name" to "Hamstring stretch", "sides" to 1L, "flow" to 0L, "members" to ""),
        )
        return m
    }
    val b8 = parse(v8())
    eq("v8 reads goals", b8.goals.map { it.target }, listOf(100L)); eq("v8 reads classes", b8.classes.map { it.name }, listOf("Tuesday Vinyasa"))
    eq("v8 reads own asanas", b8.asanas.map { it.name to it.sides }, listOf("Hamstring stretch" to 1)); eq("v8 reads hidden", b8.hidden, listOf("Corpse Pose"))
    eq("v8 reads flows", b8.flows.size to b8.flowItems.size, 1 to 2); eq("v8 reads practice", b8.practice.map { it.classId to it.listMode }, listOf(1L to 1))
    eq("v8 reads session asanas", b8.weAsanas.map { it.flow }, listOf(1, 0)); eq("v8 flow members kept", b8.weAsanas[0].members, "Mountain Pose\nHamstring stretch")
    eq("v7 file has no goals or asanas", parse(v7()).let { listOf(it.goals.size, it.classes.size, it.asanas.size, it.flows.size, it.weAsanas.size) }, listOf(0, 0, 0, 0, 0))
    rejects("v8: bad goal kind") { parse(mut(v8(), "goals") { it["kind"] = "steps" }) }
    rejects("v8: bad goal period") { parse(mut(v8(), "goals") { it["period"] = "day" }) }
    rejects("v8: goal target 0") { parse(mut(v8(), "goals") { it["target"] = 0L }) }
    rejects("v8: goal target huge") { parse(mut(v8(), "goals") { it["target"] = 99999999L }) }
    rejects("v8: two classes, same name") { parse(v8().also { it["classes"] = listOf(linkedMapOf("id" to 1L, "name" to "A"), linkedMapOf("id" to 2L, "name" to "a")) }) }
    rejects("v8: two flows, same name") { parse(v8().also { it["flows"] = listOf(linkedMapOf("id" to 1L, "name" to "A"), linkedMapOf("id" to 2L, "name" to "a")) }) }
    rejects("v8: two asanas, same name") { parse(v8().also { it["asanas"] = listOf(linkedMapOf("id" to 1L, "name" to "A", "grp" to "Mine", "sides" to 0L), linkedMapOf("id" to 2L, "name" to "a", "grp" to "Mine", "sides" to 0L)) }) }
    rejects("v8: bad asana group") { parse(mut(v8(), "asanas") { it["grp"] = "Nope" }) }
    rejects("v8: asana sides 2") { parse(mut(v8(), "asanas") { it["sides"] = 2L }) }
    rejects("v8: flow item for a missing flow") { parse(mut(v8(), "flow_items") { it["flow_id"] = 9L }) }
    rejects("v8: practice for a missing item") { parse(mut(v8(), "we_practice") { it["we_id"] = 9L }) }
    rejects("v8: practice with a missing class") { parse(mut(v8(), "we_practice") { it["class_id"] = 9L }) }
    rejects("v8: session asana for a missing item") { parse(mut(v8(), "we_asanas") { it["we_id"] = 9L }) }
    rejects("v8: session asana flow 2") { parse(mut(v8(), "we_asanas") { it["flow"] = 2L }) }
    rejects("v8: goals missing") { parse(v8().also { it.remove("goals") }) }
    rejects("v8: we_asanas missing") { parse(v8().also { it.remove("we_asanas") }) }
    rejects("v8: practice listed twice") { parse(v8().also { it["we_practice"] = (it["we_practice"] as List<*>) + (it["we_practice"] as List<*>) }) }
    eq("seenUpdate is not restored", parse(v8().also { (it["settings"] as MutableMap<String, Any?>)["seenUpdate"] = "3" }).settings.containsKey("seenUpdate"), false)
    eq("backup version is 9", BACKUP_VERSION, 9)

    // practice equipment
    eq("practice logs time", defaultTracks("practice"), listOf("time")); eq("practice has no places", needsPlace("practice"), false)
    eq("practice has no track choice", hasTrackChoice("practice"), false); eq("practice has no sides", hasSides("practice"), false)
    eq("practice exercise tracks", exerciseTracks("practice", "reps"), listOf("time"))
    rejects("v8: tracks on practice") { parse(mut(v8(), "exercises") { it["tracks"] = "time" }.also { m -> (m["exercises"] as List<MutableMap<String, Any?>>)[1]["tracks"] = "time"; (m["exercises"] as List<MutableMap<String, Any?>>)[0]["tracks"] = "" }) }

    // asana list
    eq("asana names are unique", BUILT_IN_ASANAS.map { it.name.lowercase() }.toSet().size, BUILT_IN_ASANAS.size)
    check("plenty of built-in asanas", BUILT_IN_ASANAS.size >= 180)
    check("every asana group is known", BUILT_IN_ASANAS.all { it.group in ASANA_GROUPS })

    // goals and the jar
    val gY = Goal(1, "workouts", "year", 100); val gW = Goal(2, "workouts", "week", 2); val gM = Goal(3, "minutes", "month", 300)
    eq("goal title year", goalTitle(gY), "100 workouts this year"); eq("goal title week", goalTitle(gW), "2 workouts a week")
    eq("goal title minutes", goalTitle(gM), "300 minutes a month"); eq("goal title one", goalTitle(Goal(4, "workouts", "week", 1)), "1 workout a week")
    eq("week goal has no pace line", paceLine(GoalProgress(gW, 1, "2026-12-07", "2026-12-13", 0), "2026-12-09"), "")
    eq("done year goal", paceLine(GoalProgress(gY, 100, "2026-01-01", "2026-12-31", 0), "2026-12-09"), "Done. Well done!")
    eq("no coins yet", paceLine(GoalProgress(gY, 0, "2026-01-01", "2026-12-31", 0), "2026-12-09"), "100 to go.")
    eq("on pace", paceLine(GoalProgress(gY, 50, "2026-01-01", "2026-12-31", 0), "2026-07-01"), "50 to go. On pace to reach it in December.")
    eq("pace carries over", paceLine(GoalProgress(gY, 5, "2026-01-01", "2026-12-31", 0), "2026-12-01"), "95 to go. At this pace it carries into next year.")

    // What's new
    eq("current update is the newest", CURRENT_UPDATE, WHATS_NEW_UPDATES.maxOf { it.n })
    eq("new install sees every update", unseenUpdates(0).size, WHATS_NEW_UPDATES.size); eq("seen update 15 sees only 16", unseenUpdates(15).map { it.n }, listOf(16))
    eq("seen current sees none", unseenUpdates(CURRENT_UPDATE).size, 0); eq("parse seen", listOf(parseSeen("16"), parseSeen("x"), parseSeen(""), parseSeen("1234")), listOf(16, 0, 0, 0))
    check("every update has items", WHATS_NEW_UPDATES.all { it.items.isNotEmpty() && it.items.all { i -> i.title.isNotEmpty() && i.text.isNotEmpty() } })
    check("update numbers go down by one", WHATS_NEW_UPDATES.zipWithNext().all { (a, b) -> a.n == b.n + 1 })

    println("passed=$passed failed=$failed")
    if (failed > 0) System.exit(1)
}
