# Spec 01 — Architecture & Module Bootstrap

> 이슈: #11 [1.2] NIA 멀티모듈 + libs.versions.toml
> 작성일: 2026-05-21

## 목표

Pincock 앱을 **Now in Android(NIA) 스타일 다중 모듈**로 부트스트랩한다. 모든 후속 feature 작업이 이 모듈 트리 위에서 일관된 의존 규칙을 따르게 한다.

## 왜

- **변경 격리** — 디자인시스템·데이터·기능을 분리하면 한 곳 수정이 전체 빌드를 깨지 않는다.
- **빌드 캐시** — Gradle이 모듈별로 캐싱해 incremental 빌드 속도 ↑.
- **테스트 용이** — feature 모듈은 model/data만 의존하므로 fake 주입이 쉬워진다.
- **NIA 검증된 패턴** — Google이 운영하는 레퍼런스 앱과 동형이라 외부 협업자/AI agent의 학습 곡선 ↓.

## 모듈 트리 (13개)

```
:app                       ← Hilt Application, MainActivity, NavHost
:core
  :designsystem            ← PincockTheme · 토큰 · 콕이 마스코트
  :ui                      ← 공용 Composable (TopBar, Chip, Card, 일러스트 …)
  :model                   ← User · Group · Session · Stage · Place · Memory · Vote
  :data                    ← Repository 인터페이스 + Fake 구현
  :common                  ← Result wrapper, dispatcher, 공통 상수
:feature
  :splash                  ← 1화면
  :auth                    ← 소셜 로그인 placeholder
  :home                    ← Home A/B + EmptyHome
  :session                 ← SessionCreate · WhenA/B · StagesA/B · PlaceAdd · ConfirmedA/B
  :archive                 ← Folders / Timeline
  :memory                  ← Story / Stats
  :viral                   ← KakaoShare · IGStory
```

## 의존 규칙 (방향 단일)

```
:app ─────────► :feature:* ──► :core:designsystem
                            ─► :core:ui ──► :core:designsystem
                            ─► :core:data ─► :core:model ─► :core:common
                            ─► :core:common

:core:designsystem ─► :core:common   (선택)
:core:ui          ─► :core:designsystem + :core:model
:core:data        ─► :core:model + :core:common
:core:model       ─► :core:common
```

- **feature → feature 의존 금지** — 화면 간 이동은 `:app` 의 NavHost가 중재.
- **`:core:designsystem` 은 leaf** — `:core:common` 외에는 의존 없음.

## libs.versions.toml 추가분

기존: AGP 8.13.2 · Kotlin 2.0.21 · Compose BOM 2024.09.00 유지.

| 카테고리 | 추가 | 버전 |
|---|---|---|
| Plugins | `android-library`, `hilt`, `kotlin-serialization`, `kotlin-jvm` | (AGP/Kotlin/Hilt 버전 매칭) |
| Compose | `material-icons-extended`, `foundation`, `runtime` | (BOM 관리) |
| Lifecycle | `lifecycle-viewmodel-compose`, `lifecycle-runtime-compose` | 2.10.0 |
| Navigation | `androidx-navigation-compose` | 2.8.4+ |
| Serialization | `kotlinx-serialization-json` | 1.7.3 |
| Hilt | `hilt-android`, `hilt-compiler`, `hilt-navigation-compose` | 2.52 |
| Coil | `coil-compose`, `coil-network-okhttp` | 3.0.4 |
| Datastore | `datastore-preferences` | 1.1.1 |
| Splashscreen | `androidx-core-splashscreen` | 1.0.1 |
| Test | `kotlinx-coroutines-test`, `turbine`, `truth` | (각자 latest stable) |

## settings.gradle.kts

13개 `include` 라인 추가. `dependencyResolutionManagement.repositoriesMode` 는 `FAIL_ON_PROJECT_REPOS` 유지 (기존 그대로).

## 루트 build.gradle.kts

추가 plugin alias (모두 `apply false`):
- `libs.plugins.android.library`
- `libs.plugins.hilt`
- `libs.plugins.kotlin.serialization`

## 모듈 build.gradle.kts 템플릿

### Android library 공통 (core/* + feature/*)
```kotlin
plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.android)
}
android {
    namespace = "com.kms.pincock.<area>"
    compileSdk = 36
    defaultConfig { minSdk = 24 }
    compileOptions { sourceCompatibility = JavaVersion.VERSION_11; targetCompatibility = JavaVersion.VERSION_11 }
    kotlinOptions { jvmTarget = "11" }
}
```

### Compose 사용 모듈 (designsystem, ui, feature:*)
추가:
```kotlin
plugins { alias(libs.plugins.kotlin.compose) }
android { buildFeatures { compose = true } }
dependencies {
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    debugImplementation(libs.androidx.compose.ui.tooling)
}
```

### Hilt 사용 모듈 (data, app, feature:*)
```kotlin
plugins { alias(libs.plugins.hilt); id("kotlin-kapt") }
dependencies {
    implementation(libs.hilt.android)
    kapt(libs.hilt.compiler)
}
```

> **참고**: KSP 마이그레이션은 v1.5 이후. 지금은 kapt로 단순화.

### Serialization 사용 모듈 (model)
```kotlin
plugins { alias(libs.plugins.kotlin.serialization) }
dependencies { implementation(libs.kotlinx.serialization.json) }
```

## 핵심 파일

| 경로 | 액션 |
|---|---|
| `gradle/libs.versions.toml` | 확장 (위 추가분) |
| `settings.gradle.kts` | include 13개 추가 |
| `build.gradle.kts` (root) | plugin alias 3개 추가 |
| `app/build.gradle.kts` | feature:* + core:* 의존, kapt + hilt plugin 추가, ui/theme 의존 제거 (designsystem에서 옮길 예정 [1.3]) |
| `core/*/build.gradle.kts` (5개) | 템플릿대로 생성 |
| `feature/*/build.gradle.kts` (7개) | 템플릿대로 생성 |
| `core/*/src/main/AndroidManifest.xml` | 빈 `<manifest/>` (라이브러리는 namespace만) — 실제로는 build.gradle.kts의 `namespace` 만으로 충분, manifest 파일은 생략 가능 |

## 작업 순서

1. `libs.versions.toml` 확장
2. 루트 `build.gradle.kts` plugin alias 추가
3. 디렉터리 생성 (`mkdir -p core/{designsystem,ui,model,data,common}/src/main/kotlin core/.../src/main/kotlin` 등)
4. 각 모듈 `build.gradle.kts` 작성 (템플릿 따라)
5. `settings.gradle.kts` include 갱신
6. `app/build.gradle.kts` 갱신 — feature/core 의존 + hilt + kapt
7. `./gradlew tasks` 검증
8. 커밋 `chore(setup): bootstrap NIA-style 13 modules + extended version catalog` + `Refs #11`
9. push + `gh issue close 11`

## Edge cases / 함정

- **Compose Compiler 충돌** — Kotlin 2.x는 `kotlin-compose` plugin이 BOM과 따로 관리. 모든 Compose 모듈에 `alias(libs.plugins.kotlin.compose)` 명시.
- **kapt + Hilt + JVM target 11** — JVM 11 강제 OK. 단 Hilt 2.52는 Kotlin 2.0 호환 확인됨.
- **빈 모듈 빌드 실패** — Android library 모듈은 최소한 `src/main/AndroidManifest.xml` 또는 `namespace` 설정 필요. `namespace` 만으로 충분 (AGP 8+).
- **`/build` 디렉터리** — 이미 `.gitignore`에 포함.

## 검증

```bash
./gradlew tasks                 # 13개 모듈 인식 확인
./gradlew :app:assembleDebug    # 컴파일 통과 (빈 모듈도 .aar 생성)
```

성공 조건:
- 13개 모듈이 `Project tasks` 섹션에 노출
- `assembleDebug` 가 에러 없이 종료 (Hilt 의존성 추가했어도 `@HiltAndroidApp` 은 다음 이슈에서 추가 — 지금은 단순 모듈 라이브러리 빌드만 검증)

## 후속

이 이슈가 닫히면 다음 차례:
- #12 [1.3] `:core:designsystem` (토큰·폰트·마스코트)
- #13 [1.4] `:core:model + :core:data`
- 두 이슈는 평행 작업 가능.
