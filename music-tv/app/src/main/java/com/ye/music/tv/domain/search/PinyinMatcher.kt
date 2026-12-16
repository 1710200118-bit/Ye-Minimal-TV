package com.ye.music.tv.domain.search

import net.sourceforge.pinyin4j.PinyinHelper
import java.util.Locale

/** Matches Chinese text by original characters, full pinyin, or pinyin initials. */
object PinyinMatcher {
    fun matches(text: String, query: String): Boolean {
        val key = normalize(query)
        if (key.isBlank()) return true
        val source = normalize(text)
        if (source.contains(key)) return true
        val full = StringBuilder()
        val initials = StringBuilder()
        text.forEach { char ->
            if (char.code in 0x4E00..0x9FFF) {
                val py = PinyinHelper.toHanyuPinyinStringArray(char)?.firstOrNull()
                    ?.substringBefore(' ')?.lowercase(Locale.ROOT)
                if (py != null) {
                    full.append(py)
                    initials.append(py.first())
                }
            } else if (char.isLetterOrDigit()) {
                full.append(char.lowercaseChar())
                initials.append(char.lowercaseChar())
            }
        }
        return full.contains(key) || initials.contains(key)
    }

    private fun normalize(value: String) =
        value.lowercase(Locale.ROOT).filter { it.isLetterOrDigit() }
}