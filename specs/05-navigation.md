# Spec 05 — :app 셸 + Navigation

> 이슈: #15 [1.6] :app 셸 + Navigation
> 작성일: 2026-05-26

## 목표

`:app` 모듈을 진짜 앱의 셸로 다시 짠다.
- Hilt Application
- MainActivity (edge-to-edge + system splash → Compose host)
- type-safe `@Serializable` Route
- single `PincockNavHost` at app root
- `MainScaffold` = Pincock theme + bottom bar (4 tabs)
- 기존 디폴트 잔재(`ui/theme/*`, Greeting) 정리

이게 닫히면 빈 4탭 Scaffold가 에뮬레이터에서 동작 — 모든 후속 feature 작업이 NavHost 안에 화면을 꽂아 넣기만 하면 된다.

## 패키지 구조

```
app/src/main/kotlin/com/kms/pincock/
  PincockApplication.kt
  MainActivity.kt                    (Java→Kotlin srcDir로 이주)
  navigation/
    Routes.kt                         @Serializable route 13개
    PincockNavHost.kt                 NavHost — composable<Route> 호출
    MainScaffold.kt                   Scaffold + BottomBar + NavHost
    NavigatorExt.kt                   helpers: navigateSingleTopTo, popToHome
```

기존 `app/src/main/java/com/kms/pincock/MainActivity.kt` + `ui/theme/*` 는 삭제. `srcDirs` 추가 없이 그냥 `kotlin/`으로 옮긴다 (AGP가 `kotlin/` 도 기본 인식).

## Routes (`navigation/Routes.kt`)

```kotlin
import kotlinx.serialization.Serializable

@Serializable data object SplashRoute
@Serializable data object HomeRoute
@Serializable data object EmptyHomeRoute
@Serializable data class GroupDetailRoute(val groupId: String)

@Serializable data object SessionCreateRoute
@Serializable data class WhenRoute(val sessionId: String)
@Serializable data class SessionRoute(val sessionId: String)         // Stages A (tabbed)
@Serializable data class SessionFlowRoute(val sessionId: String)     // Stages B (timeline)
@Serializable data class ConfirmedRoute(val sessionId: String, val stageId: String)

@Serializable data object ArchiveRoute
@Serializable data class MemoryRoute(val memoryId: String)

@Serializable data object MeRoute

@Serializable data class ShareCardRoute(val sessionId: String)       // viral 카톡
@Serializable data class StoryExportRoute(val groupId: String)       // IG 9:16
```

총 14개 (의도된 13 + `MeRoute` 추가).

## 탭 매핑

```kotlin
data class TabRoute(val tab: PincockTab, val rootRoute: Any)
val MainTabs = listOf(
    TabRoute(PincockTab.HOME,    HomeRoute),
    TabRoute(PincockTab.PIN,     SessionCreateRoute),
    TabRoute(PincockTab.ARCHIVE, ArchiveRoute),
    TabRoute(PincockTab.ME,      MeRoute),
)
```

NavController의 current backStackEntry → 가장 가까운 `TabRoute.rootRoute`를 매칭해 `active` 결정.

## PincockNavHost

```kotlin
@Composable
fun PincockNavHost(
    navController: NavHostController,
    modifier: Modifier = Modifier,
) {
    NavHost(navController, startDestination = SplashRoute, modifier = modifier) {
        composable<SplashRoute> { SplashPlaceholder(...) }
        composable<HomeRoute> { HomePlaceholder(...) }
        composable<EmptyHomeRoute> { EmptyHomePlaceholder(...) }
        composable<GroupDetailRoute> { backStack ->
            val args = backStack.toRoute<GroupDetailRoute>()
            GroupDetailPlaceholder(args.groupId)
        }
        // … 모든 13개 라우트
    }
}
```

이번 이슈에선 **모든 화면이 placeholder** — `feature/*` 모듈은 아직 비어있다. 각 placeholder는 `Surface { Text("Splash") }` 정도로 단순. 그래도 PincockTheme + PincockTopBar + PincockBottomBar (홈/세션/아카이브/나 탭) 까지는 살아있어야 함.

## MainScaffold

```kotlin
@Composable
fun MainScaffold() {
    val navController = rememberNavController()
    val backStack by navController.currentBackStackEntryAsState()
    val showBottomBar = backStack?.destination?.shouldShowBottomBar() ?: true
    val activeTab = backStack?.destination?.toActiveTab() ?: PincockTab.HOME

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                PincockBottomBar(active = activeTab, onTabClick = { tab ->
                    navController.navigateToTab(tab)
                })
            }
        },
    ) { padding ->
        PincockNavHost(
            navController = navController,
            modifier = Modifier.fillMaxSize().padding(padding),
        )
    }
}
```

`shouldShowBottomBar()` = Splash / GroupDetail / SessionCreate-과 같이 풀스크린에선 숨김 → 디테일 화면들은 `false`. Home/Archive/Me는 `true`.

```kotlin
fun NavController.navigateToTab(tab: PincockTab) {
    val route = MainTabs.first { it.tab == tab }.rootRoute
    navigate(route) {
        popUpTo(graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}
```

## MainActivity

```kotlin
@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PincockTheme {
                MainScaffold()
            }
        }
    }
}
```

## themes.xml

```xml
<style name="Theme.Pincock" parent="Theme.SplashScreen">
    <item name="windowSplashScreenBackground">@color/pincock_bg</item>
    <item name="windowSplashScreenAnimatedIcon">@mipmap/ic_launcher</item>
    <item name="postSplashScreenTheme">@style/Theme.Pincock.Main</item>
</style>
<style name="Theme.Pincock.Main" parent="Theme.Material3.DayNight.NoActionBar"/>
```

`colors.xml`에 `pincock_bg` 추가 (`#FBF6EE`).

## AndroidManifest.xml

```xml
<application
    android:name=".PincockApplication"
    android:theme="@style/Theme.Pincock"
    ...>
    <activity android:name=".MainActivity" android:theme="@style/Theme.Pincock" ...>
```

## 정리할 잔재

삭제:
- `app/src/main/java/com/kms/pincock/ui/theme/Color.kt`
- `app/src/main/java/com/kms/pincock/ui/theme/Theme.kt`
- `app/src/main/java/com/kms/pincock/ui/theme/Type.kt`
- `app/src/main/java/com/kms/pincock/MainActivity.kt` (Kotlin srcDir 새 파일로 대체)
- `app/src/main/java/com/kms/pincock/ExampleInstrumentedTest.kt` (sample, 안 쓰는데 유지해도 OK — YAGNI)
- `app/src/test/java/com/kms/pincock/ExampleUnitTest.kt` 동일

## 검증

```bash
./gradlew :app:assembleDebug                  # 빌드 통과
./gradlew :app:installDebug                   # 실기기/에뮬 설치
# 실행: Splash → Home placeholder → Bottom bar 4탭 클릭으로 라우트 전환
```

## Edge cases

- **type-safe composable** — `androidx.navigation:navigation-compose:2.8+` 의 `composable<RouteType>` API. `import kotlinx.serialization.Serializable` 필수.
- **System splash + Compose start** — `installSplashScreen()` 은 `super.onCreate()` 전에 호출. 끝나면 Compose 트리가 마운트되며 그 안에서 별도 `SplashRoute` 가 추가 1초 보여줄 수도 있음 — 이중 splash 피하려면 `installSplashScreen().setKeepOnScreenCondition { …isLoading }` 패턴. 지금은 단순히 system splash → 바로 Home 라우트로 가도 OK (Compose 내 SplashRoute는 추후 feature/splash 이슈에서 손봄).
- **앞으로 feature 화면이 들어올 자리** — 각 placeholder는 `@Composable fun SplashPlaceholder()` 같은 함수로 만들고, 다음 [2.x] 이슈에서 `import com.kms.pincock.feature.splash.SplashScreen` 으로 교체.
- **BottomBar visibility** — Splash 라우트에선 숨김. detail 라우트(GroupDetail, Memory, Confirmed)에서도 숨김.

## 핵심 파일

- 생성:
  - `app/src/main/kotlin/com/kms/pincock/PincockApplication.kt`
  - `app/src/main/kotlin/com/kms/pincock/MainActivity.kt`
  - `app/src/main/kotlin/com/kms/pincock/navigation/{Routes,PincockNavHost,MainScaffold,NavigatorExt}.kt`
- 수정:
  - `app/src/main/AndroidManifest.xml` (Application name 추가)
  - `app/src/main/res/values/themes.xml` (SplashScreen 부모)
  - `app/src/main/res/values/colors.xml` (`pincock_bg`)
- 삭제:
  - `app/src/main/java/com/kms/pincock/MainActivity.kt`
  - `app/src/main/java/com/kms/pincock/ui/theme/*`

## 후속

[2.x] feature 이슈들이 시작될 때 각 placeholder를 실제 feature Composable로 교체.
