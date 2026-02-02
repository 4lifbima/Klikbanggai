package com.klikbanggai.news.presentation.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.klikbanggai.news.domain.model.Post
import com.klikbanggai.news.domain.repository.NewsRepository
import com.klikbanggai.news.util.Resource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SearchUiState(
    val query: String = "",
    val results: List<Post> = emptyList(),
    val isLoading: Boolean = false,
    val isLoadingMore: Boolean = false,
    val error: String? = null,
    val currentPage: Int = 1,
    val hasMorePages: Boolean = true,
    val hasSearched: Boolean = false
)

@OptIn(FlowPreview::class)
@HiltViewModel
class SearchViewModel @Inject constructor(
    private val repository: NewsRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(SearchUiState())
    val uiState: StateFlow<SearchUiState> = _uiState.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    private var searchJob: Job? = null

    init {
        // Debounced search
        _searchQuery
            .debounce(500)
            .distinctUntilChanged()
            .onEach { query ->
                if (query.isNotBlank()) {
                    performSearch(query)
                } else {
                    _uiState.update {
                        it.copy(
                            results = emptyList(),
                            hasSearched = false,
                            error = null
                        )
                    }
                }
            }
            .launchIn(viewModelScope)
    }

    fun onQueryChange(query: String) {
        _uiState.update { it.copy(query = query) }
        _searchQuery.value = query
    }

    private fun performSearch(query: String) {
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = true,
                    currentPage = 1,
                    hasMorePages = true,
                    hasSearched = true
                )
            }

            repository.searchPosts(
                query = query,
                page = 1,
                perPage = 10
            ).collect { result ->
                when (result) {
                    is Resource.Loading -> {
                        _uiState.update { it.copy(isLoading = true) }
                    }
                    is Resource.Success -> {
                        _uiState.update {
                            it.copy(
                                results = result.data ?: emptyList(),
                                isLoading = false,
                                error = null,
                                hasMorePages = (result.data?.size ?: 0) >= 10
                            )
                        }
                    }
                    is Resource.Error -> {
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                error = result.message
                            )
                        }
                    }
                }
            }
        }
    }

    fun loadMoreResults() {
        if (_uiState.value.isLoadingMore || !_uiState.value.hasMorePages) return

        val query = _uiState.value.query
        if (query.isBlank()) return

        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingMore = true) }

            val nextPage = _uiState.value.currentPage + 1

            repository.searchPosts(
                query = query,
                page = nextPage,
                perPage = 10
            ).collect { result ->
                when (result) {
                    is Resource.Loading -> {
                        // Already set isLoadingMore
                    }
                    is Resource.Success -> {
                        val newResults = result.data ?: emptyList()
                        _uiState.update {
                            it.copy(
                                results = it.results + newResults,
                                isLoadingMore = false,
                                currentPage = nextPage,
                                hasMorePages = newResults.size >= 10
                            )
                        }
                    }
                    is Resource.Error -> {
                        _uiState.update {
                            it.copy(
                                isLoadingMore = false,
                                error = result.message
                            )
                        }
                    }
                }
            }
        }
    }

    fun toggleBookmark(post: Post) {
        viewModelScope.launch {
            repository.toggleBookmark(post)
            _uiState.update { state ->
                state.copy(
                    results = state.results.map {
                        if (it.id == post.id) it.copy(isBookmarked = !it.isBookmarked)
                        else it
                    }
                )
            }
        }
    }

    fun clearSearch() {
        _uiState.update {
            SearchUiState()
        }
        _searchQuery.value = ""
    }
}
