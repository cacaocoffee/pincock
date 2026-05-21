# 핀콕 (Pincock)

> **단톡방 잡담 없는, 약속만 위한 비공개 핀보드 앱**

지도에 **핀**을 **콕** 찌르듯 장소를 등록하고, 흩어진 의견을 **콕** 집어 빠르게 약속을 정하는 모바일 앱.

## Stack

- **Kotlin** + **Jetpack Compose** + **Material 3**
- **Hilt** (DI) · **Navigation Compose (type-safe)** · **Coil 3** · **kotlinx.serialization**
- **NIA(Now in Android)** 멀티모듈 구조 참고
- min SDK 24 · target/compile SDK 36

## 구조

```
app/                          # NavHost + Application + MainActivity
core/
  designsystem/               # PincockTheme · 토큰 · 콕이 마스코트
  ui/                         # 공용 Composable (TopBar, Chip, Card …)
  model/                      # Group · Session · Stage · Place · Memory
  data/                       # Repository + Fake 구현
  common/
feature/
  splash/ · home/ · session/ · archive/ · memory/ · viral/ · auth/
```

## 개발 방식

SPEC 기반. 각 Phase는 `specs/NN-*.md` 를 먼저 작성 → 그 spec에 맞춰 구현.

## 캐릭터

**콕이** — 노란 병아리, 핀-레드 부리. 8가지 무드 (happy / excited / thinking / sleepy / sleeping / shy / party / hero).
