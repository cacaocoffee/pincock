# Spec 04 — :core:ui (공용 컴포넌트 키트)

> 이슈: #14 [1.5] :core:ui — 공용 컴포넌트 키트 + 일러스트
> 작성일: 2026-05-26

## 목표

모든 화면이 import해 쓸 재사용 Composable. JSX 디자인 (`components.jsx` 395줄 + `illustrations.jsx` 193줄) 1:1 포팅. 모든 컴포넌트 light/dark `@Preview` 첨부.

## 패키지 구조

```
core/ui/src/main/kotlin/com/kms/pincock/core/ui/
  component/
    PincockTopBar.kt
    PincockBottomBar.kt
    PincockChip.kt
    PincockButton.kt
    PincockCard.kt
    Avatar.kt
    ScreenBody.kt
  illustration/
    GroupBlob.kt
    GroupCover.kt
    PlaceVisual.kt
    MapArt.kt          // includes MapPin
    DotsBg.kt
    Scribble.kt
  preview/
    PreviewSurface.kt  // shared @Preview wrapper
```

## API 명세

### `PincockTopBar`
```kotlin
@Composable fun PincockTopBar(
    title: String? = null,
    onBack: (() -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {},
    kicker: String? = null,
    large: Boolean = false,
    accent: Boolean = false,
)
```
- `large = false` (기본): 한 줄 헤더, title nowrap + ellipsis
- `large = true`: kicker(액센트 라벨) + h1 큰 타이틀
- `accent = true`: kicker가 primary 색

### `PincockBottomBar`
4탭(홈/세션/아카이브/나) FloatingActionBar 스타일. JSX의 floating `.tabbar` 그대로 — 화면 하단 floating pill.

```kotlin
enum class PincockTab(val label: String, val icon: ImageVector) {
    HOME("홈", Icons.Outlined.Home),
    PIN("세션", Icons.Outlined.PushPin),
    ARCHIVE("아카이브", Icons.Outlined.MenuBook),
    ME("나", Icons.Outlined.Person),
}

@Composable fun PincockBottomBar(
    active: PincockTab,
    onTabClick: (PincockTab) -> Unit,
    modifier: Modifier = Modifier,
)
```

### `PincockChip`
```kotlin
enum class ChipTone { DEFAULT, SOLID, PRIMARY, ACCENT, SUCCESS, DANGER }
enum class ChipSize { MD, LG }
@Composable fun PincockChip(
    text: String,
    tone: ChipTone = ChipTone.DEFAULT,
    size: ChipSize = ChipSize.MD,
    leading: (@Composable () -> Unit)? = null,
    modifier: Modifier = Modifier,
)
```
JSX `chip--solid` = 잉크색 배경 / `primary` = primary-tint / `accent` = accent-tint / `success` `danger` 동일 규칙.

### `PincockButton`
```kotlin
enum class BtnVariant { PRIMARY, GHOST, OUTLINE, SOFT, INK, DEFAULT }
enum class BtnSize { SM, MD }
@Composable fun PincockButton(
    text: String,
    onClick: () -> Unit,
    variant: BtnVariant = BtnVariant.DEFAULT,
    size: BtnSize = BtnSize.MD,
    block: Boolean = false,
    leading: (@Composable () -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
    enabled: Boolean = true,
    modifier: Modifier = Modifier,
)

@Composable fun PincockIconButton(
    onClick: () -> Unit,
    variant: BtnVariant = BtnVariant.GHOST,
    content: @Composable () -> Unit,
)
```

JSX `btn--primary`는 `box-shadow: var(--p-shadow-pop)` — Compose는 `Modifier.shadow()` 또는 elevation. 우리는 customShadow 보다는 컬러 elev 시뮬레이션.

### `PincockCard`
```kotlin
enum class CardTone { DEFAULT, WARM, SOFT }
@Composable fun PincockCard(
    tone: CardTone = CardTone.DEFAULT,
    flat: Boolean = false,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
)
```
- `DEFAULT` = surface 흰색 + shadow-1
- `WARM` = surfaceContainerHigh (크림)
- `SOFT` = surfaceContainerHighest
- `flat = true` = shadow 제거, 1dp outline 라인

### `Avatar` + `AvatarStack`
```kotlin
enum class AvatarSize { SM, MD, LG }
@Composable fun Avatar(
    name: String,
    size: AvatarSize = AvatarSize.MD,
    modifier: Modifier = Modifier,
)

@Composable fun AvatarStack(
    names: List<String>,
    extra: Int = 0,
    size: AvatarSize = AvatarSize.SM,
    modifier: Modifier = Modifier,
)
```
JSX 6색 팔레트 → PincockColors.illustrationPalettes 재사용. 한 글자 이니셜.

### `ScreenBody`
```kotlin
@Composable fun ScreenBody(
    horizontalPadding: Dp = 20.dp,
    bottomPadding: Dp = 100.dp,           // floating tabbar overlap 방지
    scrollState: ScrollState = rememberScrollState(),
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
)
```

### 일러스트 (Canvas 기반)

#### `GroupBlob(seed, emoji, size)`
- 둥근 사각형(radius 18dp) + 우상단 큰 원 + 좌하단 작은 원 (오버레이)
- 8개 팔레트 (PincockColors.illustrationPalettes)
- 중앙 emoji 텍스트 (`size * 0.4` sp)

#### `GroupCover(seed, emoji, height)`
- 가로로 늘어난 카드, 같은 시각 언어. preserveAspectRatio slice 효과는 Canvas draw 사용.

#### `PlaceVisual(emoji, seed, height, width)`
- 정사각/가로 비율 가능. 5개 팔레트. 우상단 큰 원 + 좌하단 작은 원.

#### `MapArt(pins: List<MapPinSpec>, height)`
- 베이지 배경(`#F0E2C5`) + 사주 도로(beige 선) + 강(`#B9D8E8`) + 공원(`#D6E8C2`).
- pins는 `(x, y, n, votes, isTop)` 받음.

```kotlin
data class MapPinSpec(val x: Float, val y: Float, val n: Int, val votes: Int, val isTop: Boolean = false)
```

JSX 좌표는 360x320 viewport 기준. height 변경 시 가로는 ratio 자동.

#### `MapPin` — `MapArt` 내부 helper. 핀 + 말풍선 + stem 삼각형.

#### `DotsBg(color, dotSize, gap)`
- BrushPattern-like. `Modifier.drawBehind {}` 로 타일 그림.

#### `Scribble(color, width)`
- 손글씨 underline. SVG path를 Compose Path로 변환:
  `M2 6 Q15 1 30 6 T 60 6 T 78 5`

## 검증 매트릭스

각 컴포넌트별로:
- [ ] Light Preview
- [ ] Dark Preview
- [ ] 빌드 통과 (`./gradlew :core:ui:assembleDebug`)

## 작업 순서

1. PreviewSurface (light/dark 래퍼)
2. Avatar + AvatarStack (의존 없음)
3. PincockChip
4. PincockButton + PincockIconButton
5. PincockCard
6. PincockTopBar
7. PincockBottomBar
8. ScreenBody
9. 일러스트 6종 (DotsBg → Scribble → PlaceVisual → GroupBlob → GroupCover → MapArt)
10. 빌드 검증 + 커밋

## Edge cases

- **Material 3 Button vs PincockButton** — M3 Button을 쓰면 elevation/shape이 자동. 커스텀이 더 자연스러우니 `Surface` + `Modifier.clickable` 으로 직접 구성.
- **Korean word-break** — `Text` 의 `softWrap = true` + 짧은 줄에 한해 `nowrap`. Compose `Text` 기본 동작이 영문 word-break-keep-all과 다르므로 한국어 한 줄 잘림은 `maxLines = 1, overflow = Ellipsis`로.
- **Floating BottomBar overlap** — `Scaffold` 의 `contentWindowInsets` 처리 대신 `ScreenBody` 의 `bottomPadding = 100.dp` 로 해결.

## 핵심 파일

12 신규 파일 (`component/*.kt` 7 + `illustration/*.kt` 6 + `preview/PreviewSurface.kt` 1 = 14).

## 후속

[1.6] `:app` 셸이 `PincockTopBar` + `PincockBottomBar` + `ScreenBody` 를 조립해 메인 Scaffold를 만든다.
