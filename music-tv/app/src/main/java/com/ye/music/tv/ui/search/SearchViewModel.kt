package com.ye.music.tv.ui.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ye.music.tv.core.UiState
import com.ye.music.tv.data.local.SearchHistoryDao
import com.ye.music.tv.data.local.SearchHistoryEntity
import com.ye.music.tv.domain.model.SearchResult
import com.ye.music.tv.domain.repository.MusicSearchRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class SearchViewModel(
    private val repository: MusicSearchRepository,
    private val historyDao: SearchHistoryDao
) : ViewModel() {
    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query.asStateFlow()

    private val _state = MutableStateFlow<UiState<SearchResult>>(UiState.Idle)
    val state: StateFlow<UiState<SearchResult>> = _state.asStateFlow()

    val recentSearches = historyDao.observeRecent()
    private var searchJob: Job? = null
    private var activeKeyword: String = ""

    fun onQueryChanged(value: String) { _query.value = value }

    fun submitSearch() {
        val keyword = _query.value.trim()
        if (keyword.isEmpty()) {
            _state.value = UiState.Empty("请输入歌名或歌手")
            return
        }
        searchJob?.cancel()
        activeKeyword = keyword
        searchJob = viewModelScope.launch {
            _state.value = UiState.Loading
            historyDao.save(SearchHistoryEntity(keyword))
            when (val result = repository.search(keyword)) {
                is com.ye.music.tv.core.AppResult.Success ->
                    _state.value = if (result.data.songs.isEmpty()) UiState.Empty("没有找到可直接播放的开放音源") else UiState.Content(result.data)
                is com.ye.music.tv.core.AppResult.Failure -> _state.value = UiState.Error(result.error)
            }
        }
    }

    fun loadNextPage() {
        val current = (_state.value as? UiState.Content<SearchResult>)?.data ?: return
        val next = current.nextPage?.toIntOrNull() ?: return
        val keyword = activeKeyword
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            when (val result = repository.search(keyword, next)) {
                is com.ye.music.tv.core.AppResult.Success ->
                    _state.value = UiState.Content(current.copy(songs = current.songs + result.data.songs, nextPage = result.data.nextPage))
                is com.ye.music.tv.core.AppResult.Failure -> _state.value = UiState.Error(result.error)
            }
        }
    }

    fun clearHistory() = viewModelScope.launch { historyDao.clear() }
    fun searchAgain(keyword: String) { _query.value = keyword; submitSearch() }
}