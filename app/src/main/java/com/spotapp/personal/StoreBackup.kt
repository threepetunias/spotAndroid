package com.spotapp.personal

import java.time.Instant

// Backup and restore. The file is the same shape the iPhone app makes (version 8), so it moves between phones.

private fun Store.table(sql: String, vararg names: String): List<Map<String, Any?>> =
    q.map(sql) { c ->
        val m = LinkedHashMap<String, Any?>()
        for ((i, n) in names.withIndex()) {
            m[n] = if (c.isNull(i)) null else when (c.getType(i)) {
                android.database.Cursor.FIELD_TYPE_INTEGER -> c.getLong(i)
                android.database.Cursor.FIELD_TYPE_FLOAT -> c.getDouble(i)
                else -> c.getString(i)
            }
        }
        m
    }

fun Store.exportAll(): String {
    val data = linkedMapOf<String, Any?>(
        "app" to "spot",
        "version" to BACKUP_VERSION.toLong(),
        "exportedAt" to Instant.now().toString(),
        "locations" to table("SELECT id, name, icon, color FROM locations ORDER BY id", "id", "name", "icon", "color"),
        "workout_types" to table("SELECT id, name, icon FROM workout_types ORDER BY id", "id", "name", "icon"),
        "exercises" to table(
            "SELECT id, name, icon, equipment, movement, cues, archived, link, start_mode, tracks, other_label, sides FROM exercises ORDER BY id",
            "id", "name", "icon", "equipment", "movement", "cues", "archived", "link", "start_mode", "tracks", "other_label", "sides",
        ),
        "bands" to table("SELECT id, name, color, weight FROM bands ORDER BY id", "id", "name", "color", "weight"),
        "exercise_body_parts" to table("SELECT exercise_id, part FROM exercise_body_parts ORDER BY exercise_id, part", "exercise_id", "part"),
        "ex_tags" to table("SELECT id, name FROM ex_tags ORDER BY id", "id", "name"),
        "exercise_ex_tags" to table("SELECT exercise_id, tag_id FROM exercise_ex_tags ORDER BY exercise_id, tag_id", "exercise_id", "tag_id"),
        "exercise_locations" to table(
            "SELECT exercise_id, location_id, machine FROM exercise_locations ORDER BY exercise_id, location_id",
            "exercise_id", "location_id", "machine",
        ),
        "workouts" to table(
            "SELECT id, title, day, done, note, location_id, type_id, name FROM workouts ORDER BY id",
            "id", "title", "day", "done", "note", "location_id", "type_id", "name",
        ),
        "workout_exercises" to table(
            "SELECT id, workout_id, exercise_id, position, status, note, location_id FROM workout_exercises ORDER BY id",
            "id", "workout_id", "exercise_id", "position", "status", "note", "location_id",
        ),
        "sets" to table(
            "SELECT id, we_id, position, weight, reps, intensity, incline, minutes, distance, other, side, band_id, done FROM sets ORDER BY id",
            "id", "we_id", "position", "weight", "reps", "intensity", "incline", "minutes", "distance", "other", "side", "band_id", "done",
        ),
        "tags" to table("SELECT id, name, kind, parent_id FROM tags ORDER BY id", "id", "name", "kind", "parent_id"),
        "tag_links" to table(
            "SELECT id, tag_id, workout_id, we_id, severity FROM tag_links ORDER BY id",
            "id", "tag_id", "workout_id", "we_id", "severity",
        ),
        "goals" to table("SELECT id, kind, period, target FROM goals ORDER BY id", "id", "kind", "period", "target"),
        "classes" to table("SELECT id, name FROM classes ORDER BY id", "id", "name"),
        "asanas" to table("SELECT id, name, grp, sides FROM asanas ORDER BY id", "id", "name", "grp", "sides"),
        "asana_hidden" to table("SELECT name FROM asana_hidden ORDER BY name", "name"),
        "flows" to table("SELECT id, name FROM flows ORDER BY id", "id", "name"),
        "flow_items" to table("SELECT flow_id, position, name FROM flow_items ORDER BY flow_id, position, id", "flow_id", "position", "name"),
        "we_practice" to table("SELECT we_id, class_id, list_mode FROM we_practice ORDER BY we_id", "we_id", "class_id", "list_mode"),
        "we_asanas" to table("SELECT id, we_id, position, name, sides, flow, members FROM we_asanas ORDER BY id", "id", "we_id", "position", "name", "sides", "flow", "members"),
        "settings" to getSettings(),
    )
    return Json.write(data)
}

class Restored(val workouts: Int, val exercises: Int)

// Checks the whole file first. Nothing is written unless every row passes.
fun Store.importAll(text: String): Restored {
    val d = parseBackup(text)
    q.tx {
        for (t in listOf(
            "we_asanas", "we_practice", "flow_items", "flows", "asana_hidden", "asanas", "classes", "goals",
            "tag_links", "sets", "workout_exercises", "workouts", "tags", "exercise_locations", "exercise_body_parts",
            "exercise_ex_tags", "ex_tags", "exercises", "bands", "locations", "workout_types",
        )) {
            // Fixed table names from this list only.
            q.exec("DELETE FROM $t")
        }
        for (l in d.locations) q.exec("INSERT INTO locations (id, name, icon, color) VALUES (?, ?, ?, ?)", l.id, l.name, l.icon, l.color)
        for (t in d.types) q.exec("INSERT INTO workout_types (id, name, icon) VALUES (?, ?, ?)", t.id, t.name, t.icon)
        for (e in d.exercises) {
            q.exec(
                "INSERT INTO exercises (id, name, icon, equipment, movement, cues, archived, link, start_mode, tracks, other_label, sides) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)",
                e.id, e.name, e.icon, e.equipment, e.movement, e.cues, e.archived, e.link, e.startMode, e.tracks, e.otherLabel, e.sides,
            )
        }
        for (t in d.exTags) q.exec("INSERT INTO ex_tags (id, name) VALUES (?, ?)", t.id, t.name)
        for (r in d.parts) q.exec("INSERT INTO exercise_body_parts (exercise_id, part) VALUES (?, ?)", r.exerciseId, r.part)
        for (r in d.exExTags) q.exec("INSERT INTO exercise_ex_tags (exercise_id, tag_id) VALUES (?, ?)", r.exerciseId, r.tagId)
        for (x in d.exLocs) q.exec("INSERT INTO exercise_locations (exercise_id, location_id, machine) VALUES (?, ?, ?)", x.exerciseId, x.locationId, x.machine)
        for (w in d.workouts) {
            q.exec(
                "INSERT INTO workouts (id, title, day, done, note, location_id, type_id, name) VALUES (?, ?, ?, ?, ?, ?, ?, ?)",
                w.id, w.title, w.day, w.done, w.note, w.locationId, w.typeId, w.name,
            )
        }
        for (r in d.wes) {
            q.exec(
                "INSERT INTO workout_exercises (id, workout_id, exercise_id, position, status, note, location_id) VALUES (?, ?, ?, ?, ?, ?, ?)",
                r.id, r.workoutId, r.exerciseId, r.position, r.status, r.note, r.locationId,
            )
        }
        for (b in d.bands) q.exec("INSERT INTO bands (id, name, color, weight) VALUES (?, ?, ?, ?)", b.id, b.name, b.color, b.weight)
        for (s in d.sets) {
            q.exec(
                "INSERT INTO sets (id, we_id, position, weight, reps, intensity, incline, minutes, distance, other, side, band_id, done) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)",
                s.id, s.weId, s.position, s.weight, s.reps, s.nums.intensity, s.nums.incline, s.nums.minutes, s.nums.distance, s.nums.other, s.nums.side, s.nums.bandId, s.done,
            )
        }
        for (g in d.goals) q.exec("INSERT INTO goals (id, kind, period, target) VALUES (?, ?, ?, ?)", g.id, g.kind, g.period, g.target)
        for (c in d.classes) q.exec("INSERT INTO classes (id, name) VALUES (?, ?)", c.id, c.name)
        for (a in d.asanas) q.exec("INSERT INTO asanas (id, name, grp, sides) VALUES (?, ?, ?, ?)", a.id, a.name, a.group, a.sides)
        for (h in d.hidden) q.exec("INSERT OR IGNORE INTO asana_hidden (name) VALUES (?)", h)
        for (f in d.flows) q.exec("INSERT INTO flows (id, name) VALUES (?, ?)", f.id, f.name)
        for (i in d.flowItems) q.exec("INSERT INTO flow_items (flow_id, position, name) VALUES (?, ?, ?)", i.flowId, i.position, i.name)
        for (r in d.practice) q.exec("INSERT INTO we_practice (we_id, class_id, list_mode) VALUES (?, ?, ?)", r.weId, r.classId, r.listMode)
        for (r in d.weAsanas) q.exec("INSERT INTO we_asanas (id, we_id, position, name, sides, flow, members) VALUES (?, ?, ?, ?, ?, ?, ?)", r.id, r.weId, r.position, r.name, r.sides, r.flow, r.members)
        // groups first so every parent exists before its children
        for (t in tagInsertOrder(d.tags)) q.exec("INSERT INTO tags (id, name, kind, parent_id) VALUES (?, ?, ?, ?)", t.id, t.name, t.kind, t.parentId)
        for (l in d.links) q.exec("INSERT INTO tag_links (id, tag_id, workout_id, we_id, severity) VALUES (?, ?, ?, ?, ?)", l.id, l.tagId, l.workoutId, l.weId, l.severity)
        for ((k, v) in d.settings) q.exec("INSERT OR REPLACE INTO settings (key, value) VALUES (?, ?)", k, v)
    }
    return Restored(d.workouts.size, d.exercises.size)
}
