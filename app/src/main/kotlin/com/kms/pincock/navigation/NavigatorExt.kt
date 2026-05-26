package com.kms.pincock.navigation

import androidx.navigation.NavController
import androidx.navigation.NavDestination
import androidx.navigation.NavGraph.Companion.findStartDestination
import com.kms.pincock.core.ui.component.PincockTab

/**
 * Navigate to the root of a tab while preserving back-stack state of the
 * other tabs (NIA pattern).
 */
fun NavController.navigateToTab(tab: PincockTab) {
    val target = MainTabs.first { it.tab == tab }.rootRoute
    navigate(target) {
        popUpTo(graph.findStartDestination().id) {
            saveState = true
            inclusive = false
        }
        launchSingleTop = true
        restoreState = true
    }
}

/** Map current backstack entry to one of the four bottom tabs (default: HOME). */
fun NavDestination?.toActiveTab(): PincockTab {
    val name = this?.route?.substringBefore('?')?.substringBefore('/') ?: return PincockTab.HOME
    return MainTabs.firstOrNull { tabRoute ->
        name == tabRoute.routeName
    }?.tab ?: PincockTab.HOME
}

fun NavDestination?.shouldShowBottomBar(): Boolean {
    val name = this?.route?.substringBefore('?')?.substringBefore('/') ?: return false
    return name !in FullscreenRouteNames
}
