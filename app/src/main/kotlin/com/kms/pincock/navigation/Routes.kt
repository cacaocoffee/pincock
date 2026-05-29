package com.kms.pincock.navigation

import com.kms.pincock.core.ui.component.PincockTab
import kotlinx.serialization.Serializable

/* ---------- top-level destinations -------------------------------------- */

@Serializable data object SplashRoute
@Serializable data object LoginRoute
@Serializable data object HomeRoute
@Serializable data object EmptyHomeRoute
@Serializable data class GroupDetailRoute(val groupId: String)

@Serializable data object SessionCreateRoute
@Serializable data class WhenRoute(val sessionId: String)
@Serializable data class SessionRoute(val sessionId: String)
@Serializable data class SessionFlowRoute(val sessionId: String)
@Serializable data class ConfirmedRoute(val sessionId: String, val stageId: String)

@Serializable data object ArchiveRoute
@Serializable data class MemoryRoute(val memoryId: String)

@Serializable data object MeRoute

@Serializable data class ShareCardRoute(val sessionId: String)
@Serializable data class StoryExportRoute(val groupId: String)

/* ---------- bottom-bar tab ↔ route binding ------------------------------ */

data class TabRoute(val tab: PincockTab, val rootRoute: Any, val routeName: String)

val MainTabs: List<TabRoute> = listOf(
    TabRoute(PincockTab.HOME, HomeRoute, HomeRoute::class.qualifiedName!!),
    TabRoute(PincockTab.PIN, SessionCreateRoute, SessionCreateRoute::class.qualifiedName!!),
    TabRoute(PincockTab.ARCHIVE, ArchiveRoute, ArchiveRoute::class.qualifiedName!!),
    TabRoute(PincockTab.ME, MeRoute, MeRoute::class.qualifiedName!!),
)

/** Routes that should *hide* the floating bottom bar (full-screen flows). */
val FullscreenRouteNames: Set<String> = setOf(
    SplashRoute::class.qualifiedName!!,
    LoginRoute::class.qualifiedName!!,
    ConfirmedRoute::class.qualifiedName!!,
    MemoryRoute::class.qualifiedName!!,
    ShareCardRoute::class.qualifiedName!!,
    StoryExportRoute::class.qualifiedName!!,
    EmptyHomeRoute::class.qualifiedName!!,
    // Immersive session-flow steps hide the bottom bar. SessionCreateRoute is
    // intentionally excluded: it is the PIN tab root and must keep the bar.
    WhenRoute::class.qualifiedName!!,
    SessionRoute::class.qualifiedName!!,
    SessionFlowRoute::class.qualifiedName!!,
)
