package com.kms.pincock.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import com.kms.pincock.feature.archive.ArchiveScreen
import com.kms.pincock.feature.auth.LoginScreen
import com.kms.pincock.feature.home.EmptyHomeScreen
import com.kms.pincock.feature.home.GroupDetailScreen
import com.kms.pincock.feature.home.HomeScreen
import com.kms.pincock.feature.memory.MemoryScreen
import com.kms.pincock.feature.session.ConfirmedScreen
import com.kms.pincock.feature.session.SessionCreateScreen
import com.kms.pincock.feature.session.StagesAScreen
import com.kms.pincock.feature.session.StagesBScreen
import com.kms.pincock.feature.session.WhenScreen
import com.kms.pincock.feature.splash.SplashScreen
import com.kms.pincock.feature.viral.IGStoryScreen
import com.kms.pincock.feature.viral.KakaoShareScreen
import com.kms.pincock.me.MeScreen

/** Single root NavHost wiring every destination to its real feature screen. */
@Composable
fun PincockNavHost(
    navController: NavHostController,
    modifier: Modifier = Modifier,
) {
    NavHost(
        navController = navController,
        startDestination = SplashRoute,
        modifier = modifier,
    ) {
        composable<SplashRoute> {
            val gateViewModel: AppGateViewModel = hiltViewModel()
            val currentUser by gateViewModel.currentUser.collectAsStateWithLifecycle()
            SplashScreen(
                onFinish = {
                    val destination: Any = if (currentUser == null) LoginRoute else HomeRoute
                    navController.navigate(destination) {
                        popUpTo(SplashRoute) { inclusive = true }
                    }
                },
            )
        }
        composable<LoginRoute> {
            LoginScreen(
                onLoggedIn = {
                    navController.navigate(HomeRoute) {
                        popUpTo(LoginRoute) { inclusive = true }
                    }
                },
            )
        }
        composable<HomeRoute> {
            HomeScreen(
                onOpenGroup = { groupId -> navController.navigate(GroupDetailRoute(groupId)) },
                onOpenSession = { sessionId -> navController.navigate(SessionRoute(sessionId)) },
                onCreateGroup = { navController.navigate(SessionCreateRoute) },
            )
        }
        composable<EmptyHomeRoute> {
            EmptyHomeScreen(onCreateGroup = { navController.navigate(SessionCreateRoute) })
        }
        composable<GroupDetailRoute> {
            GroupDetailScreen(
                onBack = { navController.popBackStack() },
                onOpenSession = { sessionId -> navController.navigate(SessionRoute(sessionId)) },
                onCreateSession = { navController.navigate(SessionCreateRoute) },
            )
        }

        composable<SessionCreateRoute> {
            SessionCreateScreen(
                onSessionCreated = { sessionId -> navController.navigate(WhenRoute(sessionId)) },
                onBack = { navController.popBackStack() },
            )
        }
        composable<WhenRoute> { entry ->
            val args = entry.toRoute<WhenRoute>()
            WhenScreen(
                sessionId = args.sessionId,
                onConfirmed = { navController.navigate(SessionRoute(args.sessionId)) },
                onBack = { navController.popBackStack() },
            )
        }
        composable<SessionRoute> { entry ->
            val args = entry.toRoute<SessionRoute>()
            StagesAScreen(
                sessionId = args.sessionId,
                onBack = { navController.popBackStack() },
                onConfirm = { sessionId, stageId ->
                    navController.navigate(ConfirmedRoute(sessionId, stageId))
                },
                onAddPlace = { navController.navigate(SessionFlowRoute(args.sessionId)) },
            )
        }
        composable<SessionFlowRoute> { entry ->
            val args = entry.toRoute<SessionFlowRoute>()
            StagesBScreen(
                sessionId = args.sessionId,
                onBack = { navController.popBackStack() },
            )
        }
        composable<ConfirmedRoute> { entry ->
            val args = entry.toRoute<ConfirmedRoute>()
            ConfirmedScreen(
                sessionId = args.sessionId,
                stageId = args.stageId,
                onBack = { navController.popBackStack() },
                onShare = { navController.navigate(ShareCardRoute(args.sessionId)) },
            )
        }

        composable<ArchiveRoute> {
            ArchiveScreen(onOpenMemory = { memoryId -> navController.navigate(MemoryRoute(memoryId)) })
        }
        composable<MemoryRoute> { entry ->
            val args = entry.toRoute<MemoryRoute>()
            MemoryScreen(
                memoryId = args.memoryId,
                onBack = { navController.popBackStack() },
                onShare = { groupId -> navController.navigate(StoryExportRoute(groupId)) },
            )
        }

        composable<MeRoute> {
            MeScreen(
                onSignedOut = {
                    navController.navigate(LoginRoute) {
                        popUpTo(navController.graph.findStartDestination().id) { inclusive = true }
                    }
                },
            )
        }

        composable<ShareCardRoute> { entry ->
            val args = entry.toRoute<ShareCardRoute>()
            KakaoShareScreen(
                sessionId = args.sessionId,
                onBack = { navController.popBackStack() },
            )
        }
        composable<StoryExportRoute> { entry ->
            val args = entry.toRoute<StoryExportRoute>()
            IGStoryScreen(
                groupId = args.groupId,
                onBack = { navController.popBackStack() },
            )
        }
    }
}
