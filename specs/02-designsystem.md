# Spec 02 — :core:designsystem

> 이슈: #12 [1.3] :core:designsystem — tokens · Pretendard/Caveat · 콕이 마스코트
> 작성일: 2026-05-26

## 목표

`pin/project/ui/tokens.css` 의 모든 토큰을 Compose Material 3 `ColorScheme` + `Typography` + `Shapes` 로 1:1 매핑. Pretendard / Caveat 폰트 + 콕이 마스코트 8무드를 모듈 자산으로 흡수. 모든 feature 화면이 이 한 곳을 import.

## 컬러 토큰 매핑 (CSS → Compose)

`tokens.css` 의 `--p-*` 변수가 진실. light/dark 두 셋.

### Material3 ColorScheme 매핑

| CSS 토큰 | light | dark | M3 슬롯 |
|---|---|---|---|
| `--p-bg` | `#FBF6EE` | `#15110E` | `background`, `surface` |
| `--p-bg-2` | `#F4ECDD` | `#1C1612` | `surfaceContainerLow` |
| `--p-surface` | `#FFFFFF` | `#221A17` | `surfaceContainer` |
| `--p-surface-warm` | `#FFF0DC` | `#2C201A` | `surfaceContainerHigh` |
| `--p-surface-soft` | `#FFF7E9` | `#261D18` | `surfaceContainerHighest` |
| `--p-primary` | `#A78BFA` | `#C9B6FF` | `primary` |
| `--p-primary-fg` | `#FFFFFF` | `#1A1230` | `onPrimary` |
| `--p-primary-tint` | `#EDE5FF` | `#2A1F4A` | `primaryContainer`, `onPrimaryContainer` (inv.) |
| `--p-primary-pre` | `#7C4DC4` | `#DCCCFF` | `inversePrimary` |
| `--p-accent` | `#FFD400` | `#FFD400` | `secondary` |
| `--p-accent-tint` | `#FFF2B3` | `#3A2E14` | `secondaryContainer` |
| `--p-ink` | `#221A14` | `#FFF1E1` | `onBackground`, `onSurface` |
| `--p-ink-2` | `#6E5D52` | `#B3A095` | `onSurfaceVariant` |
| `--p-ink-3` | `#A89B91` | `#7A6A60` | `outline` |
| `--p-line` | `#EEE3D2` | `#2E2520` | `outlineVariant` |
| `--p-line-2` | `#E2D4BD` | `#3B2F28` | (확장: `lineStrong`) |
| `--p-danger` | `#D14A3A` | `#F37061` | `error` |
| `--p-danger-tint` | `#FCE3DF` | `#3A1F1A` | `errorContainer` |

### 확장 토큰 (M3 슬롯 부족 — `PincockColors` data class로)

| 토큰 | light | dark |
|---|---|---|
| `success` | `#2D9A6E` | `#5BC495` |
| `successTint` | `#DDF0E5` | `#1B3328` |
| `infoTint` | `#E3EDF8` | `#1F2A38` |
| `overlay` | `rgba(34,26,20,0.45)` | `rgba(0,0,0,0.6)` |
| `shadowPop` | `0 8px 24px rgba(167,139,250,0.30)` | 다크 ver. |
| `illustrationPalettes` | `tokens.css`의 6가지 그룹/장소 팔레트 |

→ `CompositionLocal<PincockColors>` 로 노출. `LocalPincockColors.current.success` 식 사용.

## 타이포 매핑

기본 `FontFamily`: Pretendard (4 weights — 400/500/700/800).
액센트 `FontFamily`: Caveat (Bold).

| `tokens.css` | M3 슬롯 | 크기/굵기 |
|---|---|---|
| `h1` 28sp / 800 / -0.02em | `displaySmall` | 28sp / Bold(or ExtraBold) |
| `h2` 20sp / 700 | `headlineSmall` | 20sp / Bold |
| `h3` 16sp / 700 | `titleMedium` | 16sp / Bold |
| body 15sp / 400 | `bodyMedium` | 15sp / Regular |
| small 13sp / 400 (muted) | `bodySmall` | 13sp |
| xs 11sp (muted) | `labelSmall` | 11sp |
| `hand` 핸드라이팅 | `PincockTypography.handAccent` (확장) | Caveat 20sp / primary 색 |

`letterSpacing` 기본 `-0.005em` ≈ `(-0.075).sp` (15sp 기준).

## Shape 매핑

| `tokens.css` | dp |
|---|---|
| `--r-sm` 10px | `extraSmall` 10dp |
| `--r-md` 14px | `small` 14dp |
| `--r-lg` 20px | `medium` 20dp |
| `--r-xl` 26px | `large` 26dp |
| `--r-pill` 999px | `extraLarge` = `CircleShape` (별도 상수) |

## 폰트 자산

### Pretendard (orioncactus/pretendard, OFL)
Static 4 weights:
- `Pretendard-Regular.ttf` (400)
- `Pretendard-Medium.ttf` (500)
- `Pretendard-Bold.ttf` (700)
- `Pretendard-ExtraBold.ttf` (800)

다운로드: `https://github.com/orioncactus/pretendard/raw/main/packages/pretendard/dist/public/static/`

Compose 리소스명: `res/font/pretendard_regular.ttf` 등 (lowercase, snake_case 규칙).

### Caveat (Google Fonts, OFL)
- `Caveat-Bold.ttf` (700) — `hand` 액센트만 쓰므로 이거 하나면 충분.

다운로드: `https://raw.githubusercontent.com/google/fonts/main/ofl/caveat/Caveat-Bold.ttf`

## 마스코트 자산

`/tmp/design_extract/pin/project/ui/koki/*.png` (8장) → `core/designsystem/src/main/res/drawable-nodpi/`

| 원본 | Compose 리소스 |
|---|---|
| `happy.png` | `koki_happy.png` |
| `excited.png` | `koki_excited.png` |
| `thinking.png` | `koki_thinking.png` |
| `sleepy.png` | `koki_sleepy.png` |
| `sleeping.png` | `koki_sleeping.png` |
| `shy.png` | `koki_shy.png` |
| `party.png` | `koki_party.png` |
| `hero.png` | `koki_hero.png` |

`peck` 무드는 별도 자산 없음 — `happy` 또는 `excited` 재사용 (spec엔 정의해두되, 디자인 캔버스에서도 PNG가 없으니 fallback).

## API

```kotlin
package com.kms.pincock.core.designsystem.theme

@Immutable
data class PincockColors(
    val success: Color, val successTint: Color,
    val infoTint: Color, val overlay: Color,
    val shadowPop: Color,
    val warmSurface: Color, val softSurface: Color,
    val lineStrong: Color,
    val illustrationPalettes: List<Pair<Color, Color>>,
)
val LocalPincockColors = staticCompositionLocalOf<PincockColors> { error("not provided") }

@Immutable
data class PincockTypographyExt(
    val handAccent: TextStyle,
    val numTabular: TextStyle,
)
val LocalPincockTypography = staticCompositionLocalOf<PincockTypographyExt> { error("not provided") }

object PincockTheme {
    val colors: PincockColors @Composable get() = LocalPincockColors.current
    val typo: PincockTypographyExt @Composable get() = LocalPincockTypography.current
}

@Composable
fun PincockTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
)
```

```kotlin
package com.kms.pincock.core.designsystem.component

enum class KokiMood { HAPPY, EXCITED, THINKING, SLEEPY, SLEEPING, SHY, PARTY, HERO, PECK }

@Composable
fun PincockMascot(
    mood: KokiMood,
    modifier: Modifier = Modifier,
    contentDescription: String? = "콕이",
)
```

## 작업 순서

1. `LICENSE.md` (루트) — OFL 표기
2. `core/designsystem/src/main/res/font/` — Pretendard 4 + Caveat 1 다운로드
3. `core/designsystem/src/main/res/drawable-nodpi/` — 콕이 8장 복사
4. `core/designsystem/src/main/kotlin/.../theme/Color.kt` — light/dark `ColorScheme` + `PincockColors`
5. `…/theme/Typography.kt` — Material `Typography` + `PincockTypographyExt`
6. `…/theme/Shape.kt`
7. `…/theme/Theme.kt` — `PincockTheme` composable + CompositionLocal providers
8. `…/component/PincockMascot.kt` + 8무드 Preview
9. `./gradlew :core:designsystem:assembleDebug` 검증
10. 커밋 + push + close #12

## Edge cases

- **dynamicColor OFF** — Pincock은 브랜드 색 고정. M3 dynamic color (Android 12+ Material You)는 비활성.
- **다크모드 contrast** — 일부 색은 단순 inversion이 아니라 별도 dark hex 정의됨 (tokens.css `[data-theme=dark]`).
- **Caveat 한글** — Caveat은 라틴 only. 한글 텍스트에 `hand` 스타일 적용하면 fallback 됨. 디자인에서는 "꽂힌 추억", "안녕!", "다음 약속" 같은 한글 hand 라벨이 있으므로 우리는 Pretendard로 fallback 처리.
- **Variable font 위험** — 정적 .ttf로 가서 안전.
- **PNG 라이선스** — koki/* 는 디자인 핸드오프 번들에 포함된 자산. cacaocoffee 소유로 가정.

## 검증

```bash
./gradlew :core:designsystem:assembleDebug
```

추가로 Android Studio Preview 에서:
- `MascotPreview` 화면이 8무드 모두 렌더링
- `ThemePreview` 가 light/dark 둘 다 깨지지 않음
