package com.spotapp.personal

import java.net.URLEncoder

// Key words for "Tell Tend": the words Tend looks for in a goal's name. Kept as one setting, one per line.
const val TEND_MAX_WORDS = 10
const val TEND_MAX_LENGTH = 40
private val CONTROL = Regex("[\\u0000-\\u001F\\u007F-\\u009F\\u2028\\u2029]")
private val SPACES = Regex("\\s+")
private val DAY = Regex("^[0-9]{4}-[0-9]{2}-[0-9]{2}$")

fun tendWordList(value: String): List<String> = if (value.isEmpty()) emptyList() else value.split("\n")

fun validTendWords(value: String): Boolean {
    val list = tendWordList(value)
    if (list.size > TEND_MAX_WORDS) return false
    if (list.map { it.lowercase() }.toSet().size != list.size) return false
    return list.all { it.length in 1..TEND_MAX_LENGTH && it.trim() == it && !CONTROL.containsMatchIn(it) }
}

fun addTendWord(value: String, typed: String): String {
    val word = typed.replace(SPACES, " ").trim()
    val list = tendWordList(value)
    if (word.isEmpty()) throw InputError("Type a word or phrase.")
    if (word.length > TEND_MAX_LENGTH) throw InputError("Keep it to $TEND_MAX_LENGTH characters or fewer.")
    if (CONTROL.containsMatchIn(word)) throw InputError("That has a character that cannot be used.")
    if (list.any { it.lowercase() == word.lowercase() }) throw InputError("That one is already on the list.")
    if (list.size >= TEND_MAX_WORDS) throw InputError("You can have up to $TEND_MAX_WORDS.")
    return (list + word).joinToString("\n")
}

fun removeTendWord(value: String, word: String): String = tendWordList(value).filter { it != word }.joinToString("\n")

// Only the workout day and the key words go to Tend.
fun tendDoneLink(day: String, value: String): String? {
    val list = tendWordList(value)
    if (!DAY.matches(day) || list.isEmpty() || !validTendWords(value)) return null
    return "tend://completed?source=spot&day=$day" + list.joinToString("") { "&match=" + URLEncoder.encode(it, "UTF-8").replace("+", "%20") }
}
