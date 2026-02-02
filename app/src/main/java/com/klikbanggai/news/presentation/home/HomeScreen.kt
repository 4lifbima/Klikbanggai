package com.klikbanggai.news.presentation.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.pulltorefresh.PullToRefreshContainer
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.klikbanggai.news.presentation.common.ErrorState
import com.klikbanggai.news.presentation.common.NewsCardCompactShimmer
import com.klikbanggai.news.presentation.common.NewsCardShimmer
import com.klikbanggai.news.presentation.components.CategoryChipOutlined
import com.klikbanggai.news.presentation.components.NewsAppBar
import com.klikbanggai.news.presentation.components.NewsCard
import com.klikbanggai.news.presentation.components.NewsCardCompact

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onPostClick: (Int) -> Unit,
    onSearchClick: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()
    val listState = rememberLazyListState()
    val pullToRefreshState = rememberPullToRefreshState()

    // Detect when to load more
    val shouldLoadMore by remember {
        derivedStateOf {
            val lastVisibleItem = listState.layoutInfo.visibleItemsInfo.lastOrNull()
            lastVisibleItem != null &&
                lastVisibleItem.index >= listState.layoutInfo.totalItemsCount - 3 &&
                !uiState.isLoadingMore &&
                uiState.hasMorePages &&
                !uiState.isLoading
        }
    }

    LaunchedEffect(shouldLoadMore) {
        if (shouldLoadMore) {
            viewModel.loadMorePosts()
        }
    }

    Scaffold(
        modifier = modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            NewsAppBar(
                title = "KlikBanggai",
                onSearchClick = onSearchClick,
                scrollBehavior = scrollBehavior
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .nestedScroll(pullToRefreshState.nestedScrollConnection)
        ) {
            when {
                uiState.isLoading && uiState.posts.isEmpty() -> {
                    LoadingContent()
                }
                uiState.error != null && uiState.posts.isEmpty() -> {
                    ErrorState(
                        message = uiState.error ?: "Terjadi kesalahan",
                        onRetry = { viewModel.loadPosts() }
                    )
                }
                else -> {
                    LazyColumn(
                        state = listState,
                        contentPadding = PaddingValues(bottom = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        // Categories
                        if (uiState.categories.isNotEmpty()) {
                            item(key = "categories") {
                                Column {
                                    Text(
                                        text = "Kategori",
                                        style = MaterialTheme.typography.titleMedium,
                                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                                    )

                                    LazyRow(
                                        contentPadding = PaddingValues(horizontal = 16.dp),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        item {
                                            CategoryChipOutlined(
                                                category = "Semua",
                                                isSelected = uiState.selectedCategory == null,
                                                onClick = { viewModel.selectCategory(null) }
                                            )
                                        }
                                        items(uiState.categories, key = { it.id }) { category ->
                                            CategoryChipOutlined(
                                                category = category.name,
                                                isSelected = uiState.selectedCategory?.id == category.id,
                                                onClick = { viewModel.selectCategory(category) }
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // Section title
                        item(key = "section_title") {
                            Text(
                                text = uiState.selectedCategory?.name ?: "Berita Terbaru",
                                style = MaterialTheme.typography.titleMedium,
                                modifier = Modifier.padding(horizontal = 16.dp)
                            )
                        }

                        // Featured post (first post as large card)
                        if (uiState.posts.isNotEmpty()) {
                            item(key = "featured_${uiState.posts.first().id}") {
                                NewsCard(
                                    post = uiState.posts.first(),
                                    onClick = { onPostClick(uiState.posts.first().id) },
                                    onBookmarkClick = { viewModel.toggleBookmark(uiState.posts.first()) },
                                    modifier = Modifier.padding(horizontal = 16.dp)
                                )
                            }
                        }

                        // Other posts as compact cards
                        if (uiState.posts.size > 1) {
                            itemsIndexed(
                                items = uiState.posts.drop(1),
                                key = { _, post -> post.id }
                            ) { _, post ->
                                NewsCardCompact(
                                    post = post,
                                    onClick = { onPostClick(post.id) },
                                    onBookmarkClick = { viewModel.toggleBookmark(post) },
                                    modifier = Modifier.padding(horizontal = 16.dp)
                                )
                            }
                        }

                        // Loading more indicator
                        if (uiState.isLoadingMore) {
                            item(key = "loading_more") {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.padding(8.dp),
                                        strokeWidth = 2.dp
                                    )
                                }
                            }
                        }
                    }
                }
            }
            
            if (pullToRefreshState.isRefreshing) {
                LaunchedEffect(true) {
                    viewModel.refresh()
                }
            }
            
            // Sync state: if uiState is NOT refreshing, stop the pull refresh indicator
            LaunchedEffect(uiState.isRefreshing) {
                if (!uiState.isRefreshing) {
                    pullToRefreshState.endRefresh()
                } else {
                    pullToRefreshState.startRefresh()
                }
            }

            PullToRefreshContainer(
                state = pullToRefreshState,
                modifier = Modifier.align(Alignment.TopCenter)
            )
        }
    }
}

@Composable
private fun LoadingContent() {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item { NewsCardShimmer() }
        items(3) { NewsCardCompactShimmer() }
    }
}
