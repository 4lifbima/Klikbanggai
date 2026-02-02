package com.klikbanggai.news.presentation.navigation

sealed class Screen(val route: String) {
    object Home : Screen("home")
    object Search : Screen("search")
    object Bookmarks : Screen("bookmarks")
    object Detail : Screen("detail/{postId}") {
        fun createRoute(postId: Int) = "detail/$postId"
    }
}
