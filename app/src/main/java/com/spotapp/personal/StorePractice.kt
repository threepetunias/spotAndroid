package com.spotapp.personal

// Yoga, Pilates and stretching: classes, your own asanas, flows, and what you did in a session.

private const val ID_MAX = 1_000_000_000L

// ----- classes -----
fun Store.listClasses(): List<PracticeClass> = q.map("SELECT id, name FROM classes ORDER BY name COLLATE NOCASE") { PracticeClass(it.long(0), it.str(1)) }

fun Store.saveClass(id: Long?, name: String): Long {
    val n = cleanText(name, "Class name", 1, Limits.CLASS_NAME)
    val dup = q.first("SELECT id FROM classes WHERE name = ? COLLATE NOCASE", n) { it.long(0) }
    if (dup != null && dup != id) throw InputError("A class with that name already exists.")
    if (id != null) {
        val i = cleanInt(id, "Class", 1, ID_MAX)
        q.exec("UPDATE classes SET name = ? WHERE id = ?", n, i)
        return i
    }
    if (q.count("SELECT COUNT(*) FROM classes") >= Limits.MAX_CLASSES) throw InputError("At most ${Limits.MAX_CLASSES} classes.")
    return q.insert("INSERT INTO classes (name) VALUES (?)", n)
}

// Sessions that used the class keep their other details and just lose the class name.
fun Store.deleteClass(id: Long) {
    q.exec("DELETE FROM classes WHERE id = ?", cleanInt(id, "Class", 1, ID_MAX))
}

// ----- your own asanas, and hiding built-in ones -----
fun Store.listMyAsanas(): List<Asana> =
    q.map("SELECT id, name, grp, sides FROM asanas ORDER BY name COLLATE NOCASE") { Asana(it.long(0), it.str(1), it.str(2), it.long(3) == 1L) }

private val BUILT_IN_NAMES: Set<String> = BUILT_IN_ASANAS.map { it.name.lowercase() }.toSet()

fun Store.saveAsana(id: Long?, name: String, group: String = "Mine", sides: Boolean = false): Long {
    val n = cleanText(name, "Asana name", 1, Limits.ASANA)
    val g = cleanOneOf(group, "Group", ASANA_GROUPS)
    val dup = q.first("SELECT id FROM asanas WHERE name = ? COLLATE NOCASE", n) { it.long(0) }
    // One you added before it became built in can still be changed.
    if (n.lowercase() in BUILT_IN_NAMES && !(dup != null && dup == id)) throw InputError("That asana is already in the built-in list.")
    if (dup != null && dup != id) throw InputError("You already added an asana with that name.")
    val s = if (sides) 1 else 0
    if (id != null) {
        val i = cleanInt(id, "Asana", 1, ID_MAX)
        q.exec("UPDATE asanas SET name = ?, grp = ?, sides = ? WHERE id = ?", n, g, s, i)
        return i
    }
    if (q.count("SELECT COUNT(*) FROM asanas") >= Limits.MAX_ASANAS) throw InputError("At most ${Limits.MAX_ASANAS} of your own asanas.")
    return q.insert("INSERT INTO asanas (name, grp, sides) VALUES (?, ?, ?)", n, g, s)
}

fun Store.deleteAsana(id: Long) {
    q.exec("DELETE FROM asanas WHERE id = ?", cleanInt(id, "Asana", 1, ID_MAX))
}

fun Store.listHiddenAsanas(): List<String> = q.map("SELECT name FROM asana_hidden ORDER BY name COLLATE NOCASE") { it.str(0) }

fun Store.setAsanaHidden(name: String, hidden: Boolean) {
    val n = cleanText(name, "Asana name", 1, Limits.ASANA)
    if (n.lowercase() !in BUILT_IN_NAMES) throw InputError("Only built-in asanas can be hidden.")
    if (hidden) q.exec("INSERT OR IGNORE INTO asana_hidden (name) VALUES (?)", n) else q.exec("DELETE FROM asana_hidden WHERE name = ?", n)
}

data class LibraryAsana(val name: String, val group: String, val sanskrit: String, val mine: Boolean, val sides: Boolean, val hidden: Boolean)

// The A to Z list: the built-in asanas (minus hidden ones unless asked) and your own, together.
fun mergeLibrary(mine: List<Asana>, hidden: List<String>, includeHidden: Boolean = false): List<LibraryAsana> {
    val hid = hidden.map { it.lowercase() }.toSet()
    val own = mine.map { it.name.lowercase() }.toSet()
    val out = ArrayList<LibraryAsana>()
    for (a in BUILT_IN_ASANAS) {
        if (a.name.lowercase() in own) continue // yours wins, so it is listed once
        val isHidden = a.name.lowercase() in hid
        if (isHidden && !includeHidden) continue
        out.add(LibraryAsana(a.name, a.group, a.sanskrit, mine = false, sides = false, hidden = isHidden))
    }
    for (m in mine) out.add(LibraryAsana(m.name, m.group, "", mine = true, sides = m.sides, hidden = false))
    return out.sortedWith(compareBy(String.CASE_INSENSITIVE_ORDER) { it.name })
}

fun Store.libraryAsanas(includeHidden: Boolean = false): List<LibraryAsana> = mergeLibrary(listMyAsanas(), listHiddenAsanas(), includeHidden)

// ----- flows (named lists of asanas, like "Sun Flow") -----
fun Store.listFlows(): List<Flow> {
    val flows = q.map("SELECT id, name FROM flows ORDER BY name COLLATE NOCASE") { it.long(0) to it.str(1) }
    val items = q.map("SELECT flow_id, name FROM flow_items ORDER BY position, id") { it.long(0) to it.str(1) }
    return flows.map { (id, name) -> Flow(id, name, items.filter { it.first == id }.map { it.second }) }
}

fun Store.saveFlow(id: Long?, name: String, items: List<String>): Long {
    val n = cleanText(name, "Flow name", 1, Limits.FLOW)
    if (items.size > Limits.MAX_FLOW_ITEMS) throw InputError("At most ${Limits.MAX_FLOW_ITEMS} asanas in a flow.")
    val clean = items.map { cleanText(it, "Asana name", 1, Limits.ASANA) }
    return q.tx {
        val dup = q.first("SELECT id FROM flows WHERE name = ? COLLATE NOCASE", n) { it.long(0) }
        if (dup != null && dup != id) throw InputError("A flow with that name already exists.")
        val fid: Long
        if (id != null) {
            fid = cleanInt(id, "Flow", 1, ID_MAX)
            q.exec("UPDATE flows SET name = ? WHERE id = ?", n, fid)
            q.exec("DELETE FROM flow_items WHERE flow_id = ?", fid)
        } else {
            if (q.count("SELECT COUNT(*) FROM flows") >= Limits.MAX_FLOWS) throw InputError("At most ${Limits.MAX_FLOWS} flows.")
            fid = q.insert("INSERT INTO flows (name) VALUES (?)", n)
        }
        for ((pos, it) in clean.withIndex()) q.exec("INSERT INTO flow_items (flow_id, position, name) VALUES (?, ?, ?)", fid, pos, it)
        fid
    }
}

fun Store.deleteFlow(id: Long) {
    q.exec("DELETE FROM flows WHERE id = ?", cleanInt(id, "Flow", 1, ID_MAX))
}

// ----- what you did in one yoga, Pilates or stretching session -----
private fun Store.requireWe(weId: Long): Long {
    val id = cleanInt(weId, "Exercise", 1, ID_MAX)
    if (q.first("SELECT id FROM workout_exercises WHERE id = ?", id) { 1 } == null) throw InputError("That exercise is not in this workout.")
    return id
}

fun Store.getPractice(weId: Long): Practice {
    val id = cleanInt(weId, "Exercise", 1, ID_MAX)
    val p = q.first("SELECT class_id, list_mode FROM we_practice WHERE we_id = ?", id) { it.longOrNull(0) to it.long(1) }
    val rows = q.map("SELECT id, position, name, sides, flow, members FROM we_asanas WHERE we_id = ? ORDER BY position, id", id) {
        WeAsana(it.long(0), it.getInt(1), it.str(2), it.long(3) == 1L, it.long(4) == 1L, it.str(5).let { m -> if (m.isEmpty()) emptyList() else m.split("\n") })
    }
    return Practice(p?.first, p?.second == 1L, rows)
}

private fun Store.ensurePractice(weId: Long) {
    q.exec("INSERT OR IGNORE INTO we_practice (we_id, class_id, list_mode) VALUES (?, NULL, 0)", weId)
}

fun Store.setPracticeClass(weId: Long, classId: Long?) {
    val id = requireWe(weId)
    if (classId != null && q.first("SELECT id FROM classes WHERE id = ?", cleanInt(classId, "Class", 1, ID_MAX)) { 1 } == null) {
        throw InputError("That class no longer exists.")
    }
    ensurePractice(id)
    q.exec("UPDATE we_practice SET class_id = ? WHERE we_id = ?", classId, id)
}

fun Store.setPracticeListMode(weId: Long, on: Boolean) {
    val id = requireWe(weId)
    ensurePractice(id)
    q.exec("UPDATE we_practice SET list_mode = ? WHERE we_id = ?", if (on) 1 else 0, id)
}

private fun Store.nextPos(weId: Long): Pair<Int, Int> {
    val m = q.first("SELECT MAX(position), COUNT(*) FROM we_asanas WHERE we_id = ?", weId) { (if (it.isNull(0)) -1 else it.getInt(0)) to it.getInt(1) }
    return ((m?.first ?: -1) + 1) to (m?.second ?: 0)
}

// Adds asanas to the session. An asana marked "sides" shows "Left · Right".
fun Store.addWeAsanas(weId: Long, items: List<Pair<String, Boolean>>) {
    val id = requireWe(weId)
    q.tx {
        val (pos, count) = nextPos(id)
        if (count + items.size > Limits.MAX_WE_ASANAS) throw InputError("At most ${Limits.MAX_WE_ASANAS} items in one session.")
        var p = pos
        for ((name, sides) in items) {
            val n = cleanText(name, "Asana name", 1, Limits.ASANA)
            q.exec("INSERT INTO we_asanas (we_id, position, name, sides, flow, members) VALUES (?, ?, ?, ?, 0, '')", id, p++, n, if (sides) 1 else 0)
        }
        ensurePractice(id)
        q.exec("UPDATE we_practice SET list_mode = 1 WHERE we_id = ?", id)
    }
}

// Adds a saved flow as one row. Its asanas are copied, so later edits to the flow do not change old sessions.
fun Store.addWeFlow(weId: Long, flowId: Long) {
    val id = requireWe(weId)
    val fid = cleanInt(flowId, "Flow", 1, ID_MAX)
    q.tx {
        val name = q.first("SELECT name FROM flows WHERE id = ?", fid) { it.str(0) } ?: throw InputError("That flow no longer exists.")
        val items = q.map("SELECT name FROM flow_items WHERE flow_id = ? ORDER BY position, id", fid) { it.str(0) }
        val (pos, count) = nextPos(id)
        if (count + 1 > Limits.MAX_WE_ASANAS) throw InputError("At most ${Limits.MAX_WE_ASANAS} items in one session.")
        q.exec("INSERT INTO we_asanas (we_id, position, name, sides, flow, members) VALUES (?, ?, ?, 0, 1, ?)", id, pos, name, items.joinToString("\n"))
        ensurePractice(id)
        q.exec("UPDATE we_practice SET list_mode = 1 WHERE we_id = ?", id)
    }
}

fun Store.removeWeAsana(id: Long) {
    q.exec("DELETE FROM we_asanas WHERE id = ?", cleanInt(id, "Item", 1, ID_MAX))
}
