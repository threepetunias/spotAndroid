package com.spotapp.personal

// Resistance bands: set up once in Settings, picked on each set of a resistance band exercise.

fun Store.listBands(): List<Band> =
    q.map("SELECT id, name, color, weight FROM bands ORDER BY weight, name COLLATE NOCASE") { Band(it.long(0), it.str(1), it.str(2), it.dbl(3)) }

// The name is what identifies the band (a color word, a number, "Red short"). A color and a weight are optional.
fun Store.saveBand(id: Long?, name: String, color: String, weight: Double): Long {
    val n = cleanText(name, "Band name", 1, Limits.BAND)
    val co = cleanBandColor(color)
    val w = cleanNum(weight, "Band weight", 0.0, Limits.MAX_BAND_WEIGHT)
    val dup = q.first("SELECT id FROM bands WHERE name = ? COLLATE NOCASE", n) { it.long(0) }
    if (dup != null && dup != id) throw InputError("A band with that name already exists.")
    if (id != null) {
        val i = cleanInt(id, "Band", 1, 1_000_000_000)
        q.exec("UPDATE bands SET name = ?, color = ?, weight = ? WHERE id = ?", n, co, w, i)
        return i
    }
    if (q.count("SELECT COUNT(*) FROM bands") >= Limits.MAX_BANDS) throw InputError("At most ${Limits.MAX_BANDS} bands.")
    return q.insert("INSERT INTO bands (name, color, weight) VALUES (?, ?, ?)", n, co, w)
}

// Sets that used the band keep their numbers and just lose the band name.
fun Store.deleteBand(id: Long) {
    q.exec("DELETE FROM bands WHERE id = ?", cleanInt(id, "Band", 1, 1_000_000_000))
}
