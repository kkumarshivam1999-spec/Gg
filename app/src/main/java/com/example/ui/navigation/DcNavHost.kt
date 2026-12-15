package com.example.ui.navigation

import android.net.Uri
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Checkroom
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Checkroom
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ui.screens.CharacterDetailScreen
import com.example.ui.screens.CostumeVaultScreen
import com.example.ui.screens.ExploreArchiveScreen
import com.example.ui.screens.HomeVaultScreen
import com.example.ui.screens.SavedVaultScreen
import com.example.ui.viewmodel.DcVaultViewModel

object NavRoutes {
    const val VAULT = "vault"
    const val EXPLORE = "explore"
    const val COSTUMES = "costumes"
    const val SAVED = "saved"
    const val DETAIL = "character/{characterKey}"

    fun characterDetail(idOrTitle: String): String {
        return "character/${Uri.encode(idOrTitle)}"
    }
}

private enum class TopDestination(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
) {
    VAULT(NavRoutes.VAULT, "Vault", Icons.Filled.Shield, Icons.Outlined.Shield, "nav_vault"),
    EXPLORE(NavRoutes.EXPLORE, "200K+ Index", Icons.Filled.Explore, Icons.Outlined.Explore, "nav_explore"),
    COSTUMES(NavRoutes.COSTUMES, "Suits", Icons.Filled.Checkroom, Icons.Outlined.Checkroom, "nav_costumes"),
    SAVED(NavRoutes.SAVED, "Saved", Icons.Filled.Bookmark, Icons.Outlined.BookmarkBorder, "nav_saved")
}

@Composable
fun DcNavHost(viewModel: DcVaultViewModel) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination
    val isTopLevel = TopDestination.entries.any { dest ->
        currentDestination?.hierarchy?.any { it.route == dest.route } == true
    }

    val homeState by viewModel.homeState.collectAsStateWithLifecycle()
    val exploreState by viewModel.exploreState.collectAsStateWithLifecycle()
    val costumeState by viewModel.costumeState.collectAsStateWithLifecycle()
    val detailState by viewModel.detailState.collectAsStateWithLifecycle()
    val savedCharacters by viewModel.savedCharacters.collectAsStateWithLifecycle()
    val savedCostumes by viewModel.savedCostumes.collectAsStateWithLifecycle()
    val recentCharacters by viewModel.recentCharacters.collectAsStateWithLifecycle()

    val savedCostumeIds = savedCostumes.map { it.id }.toSet()

    val navigateToTab: (String) -> Unit = { route ->
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    val openCharacter: (String) -> Unit = { key ->
        navController.navigate(NavRoutes.characterDetail(key))
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            bottomBar = {
                if (isTopLevel && !useRail) {
                    NavigationBar(
                        windowInsets = WindowInsets.navigationBars,
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        TopDestination.entries.forEach { dest ->
                            val selected = currentDestination?.hierarchy?.any { it.route == dest.route } == true
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateToTab(dest.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = dest.label
                                    )
                                },
                                label = { Text(dest.label, style = MaterialTheme.typography.labelSmall) },
                                modifier = Modifier.testTag(dest.testTag)
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (isTopLevel && useRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        TopDestination.entries.forEach { dest ->
                            val selected = currentDestination?.hierarchy?.any { it.route == dest.route } == true
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateToTab(dest.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = dest.label
                                    )
                                },
                                label = { Text(dest.label, style = MaterialTheme.typography.labelSmall) },
                                modifier = Modifier.testTag(dest.testTag)
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    NavHost(
                        navController = navController,
                        startDestination = NavRoutes.VAULT,
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 920.dp)
                    ) {
                        composable(NavRoutes.VAULT) {
                            HomeVaultScreen(
                                state = homeState,
                                onSelectAlignment = viewModel::selectHomeAlignmentFilter,
                                onOpenCharacter = openCharacter,
                                onOpenExplore = { navigateToTab(NavRoutes.EXPLORE) },
                                onOpenCostumeVault = { navigateToTab(NavRoutes.COSTUMES) },
                                onLoadMoreMultiverse = { viewModel.loadMoreHomeMultiverse(reset = false) },
                                onSelectCostume = { costume -> openCharacter(costume.characterId) }
                            )
                        }

                        composable(NavRoutes.EXPLORE) {
                            ExploreArchiveScreen(
                                state = exploreState,
                                onSearchChanged = viewModel::onExploreSearchChanged,
                                onSubmitSearch = viewModel::submitExploreSearchNow,
                                onSelectCategory = viewModel::selectExploreCategory,
                                onLoadMore = viewModel::loadMoreExploreResults,
                                onOpenCharacter = openCharacter
                            )
                        }

                        composable(NavRoutes.COSTUMES) {
                            CostumeVaultScreen(
                                state = costumeState,
                                savedCostumeIds = savedCostumeIds,
                                onSelectEra = viewModel::selectCostumeEra,
                                onSelectCharacterFilter = viewModel::selectCostumeCharacterFilter,
                                onSearchChanged = viewModel::updateCostumeSearch,
                                onToggleSaveCostume = viewModel::toggleSaveCostume,
                                onOpenCharacter = openCharacter
                            )
                        }

                        composable(NavRoutes.SAVED) {
                            SavedVaultScreen(
                                savedCharacters = savedCharacters,
                                savedCostumes = savedCostumes,
                                recentCharacters = recentCharacters,
                                onOpenCharacter = openCharacter,
                                onRemoveCharacter = viewModel::removeSavedCharacter,
                                onRemoveCostume = viewModel::removeSavedCostume,
                                onClearRecent = viewModel::clearRecentHistory
                            )
                        }

                        composable(
                            route = NavRoutes.DETAIL,
                            arguments = listOf(navArgument("characterKey") { type = NavType.StringType })
                        ) { entry ->
                            val encodedKey = entry.arguments?.getString("characterKey").orEmpty()
                            val decodedKey = Uri.decode(encodedKey)

                            LaunchedEffect(decodedKey) {
                                viewModel.loadCharacterDossier(decodedKey)
                            }

                            val detailCharId = (detailState as? com.example.ui.viewmodel.DetailUiState.Ready)?.dossier?.character?.id
                            val isSaved = savedCharacters.any {
                                it.id == decodedKey || it.wikiTitle == decodedKey || (detailCharId != null && it.id == detailCharId)
                            }

                            CharacterDetailScreen(
                                state = detailState,
                                isCharacterSaved = isSaved,
                                savedCostumeIds = savedCostumeIds,
                                onBack = { navController.popBackStack() },
                                onToggleSaveCharacter = viewModel::toggleSaveCharacter,
                                onToggleSaveCostume = viewModel::toggleSaveCostume,
                                onOpenCharacter = openCharacter
                            )
                        }
                    }
                }
            }
        }
    }
}
