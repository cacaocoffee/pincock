package com.kms.pincock.navigation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import com.kms.pincock.core.designsystem.component.KokiMood
import com.kms.pincock.core.designsystem.component.PincockMascot

/**
 * Single root NavHost. Each destination uses a placeholder until the matching
 * feature module ships its real Screen (issues [2.x]).
 */
@Composable
fun PincockNavHost(
    navController: NavHostController,
    modifier: Modifier = Modifier,
) {
    NavHost(
        navController = navController,
        startDestination = HomeRoute,
        modifier = modifier,
    ) {
        composable<SplashRoute> { Placeholder("Splash · 콕이 등장", showMascot = true) }
        composable<HomeRoute> { Placeholder("홈 · 그룹 리스트") }
        composable<EmptyHomeRoute> { Placeholder("빈 홈 · 첫 그룹 만들기", showMascot = true) }
        composable<GroupDetailRoute> { entry ->
            val args = entry.toRoute<GroupDetailRoute>()
            Placeholder("그룹 상세\n${args.groupId}")
        }

        composable<SessionCreateRoute> { Placeholder("새 세션 만들기") }
        composable<WhenRoute> { entry ->
            val args = entry.toRoute<WhenRoute>()
            Placeholder("언제 만날까?\n${args.sessionId}")
        }
        composable<SessionRoute> { entry ->
            val args = entry.toRoute<SessionRoute>()
            Placeholder("세션 · 차수 탭\n${args.sessionId}")
        }
        composable<SessionFlowRoute> { entry ->
            val args = entry.toRoute<SessionFlowRoute>()
            Placeholder("세션 · 흐름\n${args.sessionId}")
        }
        composable<ConfirmedRoute> { entry ->
            val args = entry.toRoute<ConfirmedRoute>()
            Placeholder("확정!\n${args.sessionId} / ${args.stageId}", showMascot = true)
        }

        composable<ArchiveRoute> { Placeholder("아카이브") }
        composable<MemoryRoute> { entry ->
            val args = entry.toRoute<MemoryRoute>()
            Placeholder("추억\n${args.memoryId}")
        }

        composable<MeRoute> { Placeholder("나 · 설정") }

        composable<ShareCardRoute> { entry ->
            val args = entry.toRoute<ShareCardRoute>()
            Placeholder("카톡 공유 카드\n${args.sessionId}")
        }
        composable<StoryExportRoute> { entry ->
            val args = entry.toRoute<StoryExportRoute>()
            Placeholder("인스타 스토리\n${args.groupId}")
        }
    }
}

@Composable
private fun Placeholder(label: String, showMascot: Boolean = false) {
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background,
    ) {
        Box(contentAlignment = Alignment.Center) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                if (showMascot) {
                    PincockMascot(mood = KokiMood.HAPPY, modifier = Modifier.padding(8.dp))
                }
                Text(
                    text = label,
                    style = MaterialTheme.typography.headlineSmall,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                )
                Text(
                    text = "placeholder · feature 모듈 작업 대기",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}
