package com.ye.music.tv.domain.search

/** Small local suggestion helper; does not invent remote catalogue results. */
object SearchSuggestions {
    val popularKeywords = listOf("轻音乐", "流行歌曲", "纯音乐", "经典老歌", "钢琴曲", "粤语歌曲")

    fun filterHistory(history: List<String>, query: String): List<String> =
        history.filter { PinyinMatcher.matches(it, query) }.distinct().take(8)
}