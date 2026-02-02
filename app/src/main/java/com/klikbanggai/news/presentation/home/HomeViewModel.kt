package com.klikbanggai.news.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.klikbanggai.news.domain.model.Category
import com.klikbanggai.news.domain.model.Post
import com.klikbanggai.news.domain.repository.NewsRepository
import com.klikbanggai.news.util.Resource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class HomeUiState(
    val posts: List<Post> = emptyList(),
    val categories: List<Category> = emptyList(),
    val selectedCategory: Category? = null,
    val isLoading: Boolean = false,
    val isLoadingMore: Boolean = false,
    val isRefreshing: Boolean = false,
    val error: String? = null,
    val currentPage: Int = 1,
    val hasMorePages: Boolean = true
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val repository: NewsRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        loadCategories()
        loadPosts()
    }

    fun loadPosts(refresh: Boolean = false) {
        viewModelScope.launch {
            if (refresh) {
                _uiState.update { it.copy(isRefreshing = true, currentPage = 1, hasMorePages = true) }
            } else if (_uiState.value.currentPage == 1) {
                _uiState.update { it.copy(isLoading = true) }
            }

            repository.getPosts(
                page = 1,
                perPage = 10,
                categoryId = _uiState.value.selectedCategory?.id
            ).collect { result ->
                when (result) {
                    is Resource.Loading -> {
                        // Already handled above
                    }
                    is Resource.Success -> {
                        _uiState.update {
                            it.copy(
                                posts = result.data ?: emptyList(),
                                isLoading = false,
                                isRefreshing = false,
                                error = null,
                                currentPage = 1,
                                hasMorePages = (result.data?.size ?: 0) >= 10
                            )
                        }
                    }
                    is Resource.Error -> {
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                isRefreshing = false,
                                error = result.message
                            )
                        }
                    }
                }
            }
        }
    }

    fun loadMorePosts() {
        if (_uiState.value.isLoadingMore || !_uiState.value.hasMorePages) return

        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingMore = true) }

            val nextPage = _uiState.value.currentPage + 1

            repository.getPosts(
                page = nextPage,
                perPage = 10,
                categoryId = _uiState.value.selectedCategory?.id
            ).collect { result ->
                when (result) {
                    is Resource.Loading -> {
                        // Already set isLoadingMore
                    }
                    is Resource.Success -> {
                        val newPosts = result.data ?: emptyList()
                        _uiState.update {
                            it.copy(
                                posts = it.posts + newPosts,
                                isLoadingMore = false,
                                currentPage = nextPage,
                                hasMorePages = newPosts.size >= 10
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

    private fun loadCategories() {
        viewModelScope.launch {
            repository.getCategories().collect { result ->
                when (result) {
                    is Resource.Success -> {
                        _uiState.update {
                            it.copy(categories = result.data ?: emptyList())
                        }
                    }
                    else -> { /* Ignore category loading errors */ }
                }
            }
        }
    }

    fun selectCategory(category: Category?) {
        if (_uiState.value.selectedCategory == category) {
            // Deselect if same category is clicked
            _uiState.update { it.copy(selectedCategory = null) }
        } else {
            _uiState.update { it.copy(selectedCategory = category) }
        }
        loadPosts(refresh = true)
    }

    fun toggleBookmark(post: Post) {
        viewModelScope.launch {
            repository.toggleBookmark(post)
            // Update the post in the list
            _uiState.update { state ->
                state.copy(
                    posts = state.posts.map {
                        if (it.id == post.id) it.copy(isBookmarked = !it.isBookmarked)
                        else it
                    }
                )
            }
        }
    }

    fun refresh() {
        loadPosts(refresh = true)
    }

    fun clearError() {
        _uiState.update { it.copy(error = null) }
    }
}
