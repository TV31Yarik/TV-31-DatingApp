package com.example.datingapp.app

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Style
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Style
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.datingapp.features.chat.presentation.ChatScreen
import com.example.datingapp.features.discovery.presentation.DiscoveryScreen
import com.example.datingapp.features.matches.presentation.MatchesScreen
import com.example.datingapp.features.profile.domain.UserProfile
import com.example.datingapp.features.profile.presentation.EditProfileScreen
import com.example.datingapp.features.profile.presentation.ProfileScreen

private data class Tab(val route: String, val label: String, val icon: ImageVector, val selectedIcon: ImageVector)

private val tabs = listOf(
    Tab(Routes.DISCOVERY, "Анкети", Icons.Outlined.Style, Icons.Filled.Style),
    Tab(Routes.MATCHES, "Матчі", Icons.Outlined.FavoriteBorder, Icons.Filled.Favorite),
    Tab(Routes.PROFILE, "Профіль", Icons.Outlined.Person, Icons.Filled.Person),
)

@Composable
fun MainNavHost(me: UserProfile) {
    val nav = rememberNavController()
    val backStack by nav.currentBackStackEntryAsState()
    val route = backStack?.destination?.route
    val myUid = me.uid

    Scaffold(
        bottomBar = {
            if (tabs.any { it.route == route }) {
                NavigationBar {
                    tabs.forEach { tab ->
                        val selected = tab.route == route
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                nav.navigate(tab.route) {
                                    popUpTo(nav.graph.findStartDestination().id) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(if (selected) tab.selectedIcon else tab.icon, contentDescription = null) },
                            label = { Text(tab.label) },
                        )
                    }
                }
            }
        },
    ) { padding ->
        NavHost(
            navController = nav,
            startDestination = Routes.DISCOVERY,
            modifier = Modifier.padding(padding),
        ) {
            composable(Routes.DISCOVERY) {
                DiscoveryScreen(myUid = myUid, onOpenChat = { nav.navigate(Routes.chat(it)) })
            }
            composable(Routes.MATCHES) {
                MatchesScreen(myUid = myUid, onOpenChat = { nav.navigate(Routes.chat(it)) })
            }
            composable(Routes.PROFILE) {
                ProfileScreen(profile = me, onEdit = { nav.navigate(Routes.EDIT_PROFILE) })
            }
            composable(Routes.EDIT_PROFILE) {
                EditProfileScreen(onBack = { nav.popBackStack() })
            }
            composable(
                route = Routes.CHAT,
                arguments = listOf(navArgument(Routes.MATCH_ID_ARG) { type = NavType.StringType }),
            ) { entry ->
                val matchId = entry.arguments?.getString(Routes.MATCH_ID_ARG) ?: return@composable
                ChatScreen(matchId = matchId, myUid = myUid, onBack = { nav.popBackStack() })
            }
        }
    }
}
