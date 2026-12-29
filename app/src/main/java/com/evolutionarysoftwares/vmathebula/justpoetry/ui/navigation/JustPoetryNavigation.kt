package com.evolutionarysoftwares.vmathebula.justpoetry.ui.navigation

import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfoV2
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffold
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffoldDefaults
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteType
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.evolutionarysoftwares.vmathebula.justpoetry.domain.PoemCollection
import com.evolutionarysoftwares.vmathebula.justpoetry.ui.collection.CollectionRoute
import com.evolutionarysoftwares.vmathebula.justpoetry.ui.film.FilmRoute
import com.evolutionarysoftwares.vmathebula.justpoetry.ui.home.HomeRoute
import com.evolutionarysoftwares.vmathebula.justpoetry.ui.poet.PoetRoute
import com.evolutionarysoftwares.vmathebula.justpoetry.ui.poets.PoetsRoute
import com.evolutionarysoftwares.vmathebula.justpoetry.ui.reader.ReaderRoute
import com.evolutionarysoftwares.vmathebula.justpoetry.ui.saved.SavedRoute
import com.evolutionarysoftwares.vmathebula.justpoetry.ui.search.SearchRoute

/** Tabs sit in a bar on phones and a rail on wider windows, and step aside while reading. */
@Composable
fun JustPoetryNavigation(navController: NavHostController = rememberNavController()) {
    val entry by navController.currentBackStackEntryAsState()
    val currentTab = Tab.entries.find { entry?.destination?.hasRoute(it.destination::class) == true }
    val layoutType = if (entry == null || currentTab != null) {
        NavigationSuiteScaffoldDefaults.calculateFromAdaptiveInfo(currentWindowAdaptiveInfoV2())
    } else {
        NavigationSuiteType.None
    }

    NavigationSuiteScaffold(
        navigationSuiteItems = {
            Tab.entries.forEach { tab ->
                item(
                    selected = tab == currentTab,
                    onClick = { navController.navigateToTab(tab) },
                    icon = { Icon(painterResource(tab.icon), contentDescription = null) },
                    label = { Text(stringResource(tab.label)) },
                )
            }
        },
        layoutType = layoutType,
    ) {
        JustPoetryNavHost(navController)
    }
}

@Composable
private fun JustPoetryNavHost(navController: NavHostController) {
    val openPoem = { id: Long -> navController.navigate(ReaderDestination(id)) }
    val openPoet = { name: String -> navController.navigate(PoetDestination(name)) }
    val openCollection = { collection: PoemCollection ->
        navController.navigate(CollectionDestination(collection))
    }
    val openFilm = { youtubeId: String -> navController.navigate(FilmDestination(youtubeId)) }
    val back: () -> Unit = { navController.popBackStack() }

    NavHost(navController, startDestination = TodayDestination) {
        composable<TodayDestination> { HomeRoute(openPoem, openPoet, openCollection) }
        composable<PoetsDestination> { PoetsRoute(openPoet, openCollection) }
        composable<SearchDestination> { SearchRoute(openPoem, openPoet) }
        composable<SavedDestination> { SavedRoute(openPoem, openPoet) }
        composable<PoetDestination> { PoetRoute(back, openPoem) }
        composable<ReaderDestination> { ReaderRoute(back, openPoet) }
        composable<CollectionDestination> { CollectionRoute(back, openPoem, openFilm) }
        composable<FilmDestination> { FilmRoute(back) }
    }
}

private fun NavHostController.navigateToTab(tab: Tab) = navigate(tab.destination) {
    popUpTo(graph.findStartDestination().id) { saveState = true }
    launchSingleTop = true
    restoreState = true
}
