# Trạng thái hiện tại của dự án (Current Status)

- **Branch đang kiểm tra:** `docs/course-requirements` (đã merge `fix/gameview-performance` + `demo`)
- **Đối chiếu theo:** [specs/over-view.md](over-view.md) và [docs/course-requirements .md](../docs/course-requirements%20.md)

---

## 1. Tổng quan tiến độ theo `specs/over-view.md`

| Nhóm | Hoàn thành | Partial | Chưa làm |
|---|---|---|---|
| **Cấu hình Android (SDK)** | 3 | 1 | 0 |
| **Tech Stack** | 4 | 1 | 0 |
| **MVP (Phase 1)** | 6 | 0 | 0 |
| **Phase 2** | 0 | 2 | 2 |

> **Kết luận ngắn:** Toàn bộ **MVP (Phase 1)** của `specs/over-view.md` đã chạy được hoàn chỉnh; một phần **Phase 2** (SFX + nút bật/tắt âm thanh, tăng tốc độ camera theo điểm) đã tích hợp sẵn.

---

## 2. Đối chiếu theo `docs/course-requirements .md` (F01 – F13)

> **Giải thích trạng thái mới:**
> - **`Improvable` (`[+]`)**: Task **đã xong phần cốt lõi & chạy ổn** trên bản demo, không bắt buộc làm lại; nhưng có thể nâng cấp tốt hơn với chi phí ước lượng bên dưới (kèm phương án **cost bằng hoặc thấp hơn** so với viết lại theo docs gốc).
> - **`Partial` (`[~]`)**: Mới xong một phần (chỉ đáp ứng MVP, còn thiếu phần lõi của feature).

| ID | Feature | Trạng thái | Đã có trong source | Có thể làm tốt hơn & Cost (Tối ưu / Đầy đủ) |
|---|---|---|---|---|
| **F01** | Game core thuần Kotlin + unit test | **Improvable** (`[+]`) | `GameEngine.kt` + `game/model/` thuần Kotlin (lưới 9 cột, di chuyển 4 hướng, chặn cây, va chạm xe, gỗ/rơi nước, `bestRow`, `GameEvent`, `GameEngineResponsivenessTest`) | **Thấp (~1–2h):** giữ `GameEngine`, chỉ thêm `Random(seed)` + JUnit test va chạm/nước/lùi.<br>**Đầy đủ (~3–5h):** tách `World`/`CollisionDetector`, fixed timestep, `ScoreChanged`/`CoinCollected`. |
| **F02** | Sinh map vô hạn, camera, hazard, độ khó | **Improvable** (`[+]`) | Sinh/dọn làn vô hạn (`ensureLanes`), camera tự cuộn + chết khi tụt lại, gỗ chở gà, cây không chặn 2 hàng liên tiếp, camera tăng tốc theo `bestRow` | **Thấp (~1–2h):** thêm `Random(seed)` test đường đi + scale tốc độ xe theo `bestRow` ngay trong `GameEngine`.<br>**Đầy đủ (~4–8h):** `DifficultyConfig`, Object Pool, Coin, Tàu hỏa, Đại bàng. |
| **F03** | Game loop + Renderer (`SurfaceView` + `Canvas`) | **Improvable** (`[+]`) | `GameView` (`SurfaceView` trong `AndroidView`) có `GameThread` ~60fps, quản lý `surfaceCreated`/`surfaceDestroyed`, ngủ khi pause, cache màu (`COLOR_*`) | **Thấp (~1–2h):** giữ `SurfaceView`, chỉ thêm fixed timestep accumulator hoặc FPS debug overlay.<br>**Đầy đủ (~5–8h):** sprite atlas + animation, tách HUD/GameOver ra Compose. |
| **F04** | Isometric rendering | **Hoãn** (`[ ]`) | Đang vẽ 2D top-down vuông trên lưới | Hoãn (chi phí art + depth sorting rất cao). |
| **F05** | `GameViewModel` + `UiState` + Event (UDF) | **Chưa làm** (`[ ]`) | State đang giữ trong `MainActivity` (`Screen`, `soundOn`) và `GameView`/`GameEngine` | **Vừa (~3–4h):** thêm `GameViewModel`, `StateFlow<GameUiState>`, `GameUiEvent`, test ViewModel. |
| **F06** | Navigation + Adaptive UI | **Chưa làm** (`[ ]`) | Chuyển màn hình bằng `when (screen)` trong `MainActivity` + `BackHandler` | **Vừa (~2–3h):** thêm `NavHost`, routes (Shop/Settings/HighScores), `WindowSizeClass`. |
| **F07** | Main Menu + Game Over popup | **Improvable** (`[+]`) | `StartScreen` Compose (`Best`, `Play`, `Sound`), `PauseMenu` Compose, overlay `Game Over` (`Score`, `Best`/`New best!`, `Tap to restart`) trên `Canvas` | **Thấp (~1–1.5h):** chuyển `Game Over` sang `GameOverDialog` Compose + tách `strings.xml` + `@Preview`.<br>**Đầy đủ (~3–4h):** thêm nút `Skin Shop`/`High Scores`/`Settings`, hình đại diện gà. |
| **F08** | Skin Shop + Theme + Animation | **Chưa làm** (`[ ]`) | Có `ui/theme/` mặc định từ template Compose | **Cao (~6–10h):** Skin Shop, `Skin` model, mua/chọn skin, theme retro, animation nhảy/mở khóa. |
| **F09** | Lưu trữ cục bộ (Room + DataStore), coin, skin | **Partial** (`[~]`) | `HighScoreStore` và `SoundManager` lưu `high_score`, `sound_on` qua `SharedPreferences` | **Thấp (~1–2h):** migrate sang `DataStore` cho settings/coin.<br>**Đầy đủ (~3–5h):** thêm Room (`GameRecord`, `UnlockedSkin`) + migration. |
| **F10** | Leaderboard online | **Chưa làm** (`[ ]`) | Không có | **Cao (~6–8h):** Retrofit, API, Repository, màn hình Leaderboard. |
| **F11** | Daily Reward, thông báo, sao lưu | **Chưa làm** (`[ ]`) | Chỉ có `android:allowBackup="true"` mặc định trong `AndroidManifest.xml` | **Vừa (~3–5h):** Daily Reward, `WorkManager`, `NotificationChannel`, `POST_NOTIFICATIONS`. |
| **F12** | Audio + xử lý lifecycle | **Improvable** (`[+]`) | `SoundManager` (`SoundPool` cho `hop`/`hit`/`splash`, lưu `sound_on`, `release()`), `onPause()` tự pause game + dừng `GameThread`, `SurfaceHolder` lifecycle | **Thấp (~1–1.5h):** thêm `AudioFocus` + 1 track nhạc nền loop gắn vào `SoundManager`.<br>**Đầy đủ (~2–4h):** `MediaPlayer`/`ExoPlayer` + slider âm lượng + test lifecycle nâng cao. |
| **F13** | Dependency Injection (Hilt) | **Chưa làm** (`[ ]`) | Khởi tạo thủ công trong `MainActivity` và `GameView` | **Vừa (~2–4h):** Hilt hoặc `AppContainer` tập trung. |

---

## 3. Chi tiết source hiện có

- **Core & Model (`game/`):** [`GameEngine.kt`](../app/src/main/java/com/example/crossychicken/game/GameEngine.kt), [`Lane.kt`](../app/src/main/java/com/example/crossychicken/game/model/Lane.kt), [`Car.kt`](../app/src/main/java/com/example/crossychicken/game/model/Car.kt), [`WoodLog.kt`](../app/src/main/java/com/example/crossychicken/game/model/WoodLog.kt).
- **Render & Input:** [`GameView.kt`](../app/src/main/java/com/example/crossychicken/game/GameView.kt) (`SurfaceView` + `Canvas`, tap/swipe, khóa nhịp 60fps, cache màu).
- **Activity & Compose UI:** [`MainActivity.kt`](../app/src/main/java/com/example/crossychicken/MainActivity.kt) (`StartScreen`, nút `II`, `PauseMenu`, `BackHandler`, phím `WASD`/mũi tên, `onPause`/`onResume`).
- **Data & Audio:** [`HighScoreStore.kt`](../app/src/main/java/com/example/crossychicken/data/HighScoreStore.kt), [`SoundManager.kt`](../app/src/main/java/com/example/crossychicken/data/SoundManager.kt), `res/raw/{hop,hit,splash}.wav`.
- **Tests & Bug docs:** [`GameEngineResponsivenessTest.kt`](../app/src/test/java/com/example/crossychicken/GameEngineResponsivenessTest.kt) (3/3 pass), [`DelayBugRegressionTest.kt`](../app/src/androidTest/java/com/example/crossychicken/DelayBugRegressionTest.kt) (4/4 pass), `bug/delay/` (3 bug đã fix trên nhánh, `touch-action-up-delay` đang Open).
