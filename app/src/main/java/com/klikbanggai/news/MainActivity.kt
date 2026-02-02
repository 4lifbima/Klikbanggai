package com.klikbanggai.news

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.klikbanggai.news.presentation.components.BottomNavBar
import com.klikbanggai.news.presentation.navigation.NavGraph
import com.klikbanggai.news.presentation.navigation.Screen
import com.klikbanggai.news.ui.theme.KlikBanggaiTheme
import com.klikbanggai.news.ui.theme.LocalThemeState
import com.klikbanggai.news.ui.theme.ThemeState
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val themeState = remember { ThemeState() }
            val isDarkTheme = if (themeState.useSystemTheme) {
                isSystemInDarkTheme()
            } else {
                themeState.isDarkMode
            }
            
            CompositionLocalProvider(LocalThemeState provides themeState) {
                KlikBanggaiTheme(darkTheme = isDarkTheme) {
                    KlikBanggaiNewsApp()
                }
            }
        }
    }
}

@Composable
fun KlikBanggaiNewsApp() {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    // Determine if bottom nav should be shown
    val showBottomNav = currentRoute in listOf(
        Screen.Home.route,
        Screen.Search.route,
        Screen.Bookmarks.route
    )

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            if (showBottomNav) {
                BottomNavBar(
                    currentRoute = currentRoute,
                    onNavigate = { route ->
                        navController.navigate(route) {
                            // Pop up to the start destination of the graph to
                            // avoid building up a large stack
                            popUpTo(Screen.Home.route) {
                                saveState = true
                            }
                            // Avoid multiple copies of the same destination
                            launchSingleTop = true
                            // Restore state when reselecting a previously selected item
                            restoreState = true
                        }
                    }
                )
            }
        }
    ) { paddingValues ->
        NavGraph(
            navController = navController,
            modifier = Modifier.padding(paddingValues)
        )
    }
}
