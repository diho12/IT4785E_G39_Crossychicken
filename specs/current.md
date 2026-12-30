# Trạng thái hiện tại của dự án (Current Status)

- **Branch đang kiểm tra:** `main` (đã merge đến `feat/pixel-art`)
- **Cập nhật lần cuối:** 2026-12-27
- **Đối chiếu theo:** [specs/over-view.md](over-view.md) và [docs/course-requirements .md](../docs/course-requirements%20.md)

---

## 1. Tổng quan tiến độ theo `specs/over-view.md`

| Nhóm | Hoàn thành | Partial | Chưa làm |
|---|---|---|---|
| **Cấu hình Android (SDK)** | 4 | 0 | 0 |
| **Tech Stack** | 4 | 1 | 0 |
| **MVP (Phase 1)** | 6 | 0 | 0 |
| **Phase 2** | 2 | 2 | 0 |

> **Kết luận ngắn:** Toàn bộ **MVP (Phase 1)** đã xong. Ở **Phase 2**, xu, chọn/mở khoá gà và âm thanh (gồm nhạc nền) đã xong; animation/độ khó xong một phần; địa hình mới (làn cao tốc, 3 bản đồ) xong một phần.

---

## 2. Đối chiếu theo `docs/course-requirements .md` (F01 – F13)

> **Giải thích trạng thái mới:**
> - **`Improvable` (`[+]`)**: Task **đã xong phần cốt lõi & chạy ổn** trên bản demo, không bắt buộc làm lại; nhưng có thể nâng cấp tốt hơn với chi phí ước lượng bên dưới (kèm phương án **cost bằng hoặc thấp hơn** so với viết lại theo docs gốc).
> - **`Partial` (`[~]`)**: Mới xong một phần (chỉ đáp ứng MVP, còn thiếu phần lõi của feature).

| ID | Feature | Trạng thái | Đã có trong source | Có thể làm tốt hơn & Cost (Tối ưu / Đầy đủ) |
|---|---|---|---|---|
| **F01** | Game core thuần Kotlin + unit test | **Improvable** (`[+]`) | `GameEngine.kt` + `game/model/` thuần Kotlin (lưới 9 cột, di chuyển 4 hướng, chặn cây, va chạm xe, gỗ/rơi nước, xu, `bestRow`, `GameEvent`, `DeathCause`), nhận `Random(seed)`; 7 file unit test cho engine | **Thấp (~1–2h):** test không cộng điểm khi lùi, đứng trên gỗ, biên map; fixed timestep. |
| **F02** | Sinh map vô hạn, camera, hazard, độ khó | **Improvable** (`[+]`) | Sinh/dọn làn vô hạn (`ensureLanes`), camera tự cuộn + tăng tốc theo `bestRow`, sông cạnh nhau chảy ngược chiều, 5 loại xe, mật độ xe khác nhau theo làn (khoảng cách x1, x1.5, x2), làn cao tốc có cảnh báo `!` và tiếng rồ ga, xu trên cỏ (thêm 1 xu mỗi đoạn cho mỗi 50 điểm) | **Thấp (~1–2h):** scale tốc độ xe theo `bestRow`.<br>**Đầy đủ (~4–8h):** `DifficultyConfig`, Object Pool, Tàu hỏa, Đại bàng. |
| **F03** | Game loop + Renderer (`SurfaceView` + `Canvas`) | **Improvable** (`[+]`) | `GameView` (`SurfaceView` trong `AndroidView`) có `GameThread` ~60fps; `GameRenderer` vẽ theo lớp, `GameSprites` nạp sprite pixel 16px/ô; hoạt ảnh xu quay và 2 hoạt ảnh chết | **Thấp (~1–2h):** fixed timestep hoặc FPS debug overlay, đo FPS trên máy thật. |
| **F04** | Isometric rendering | **Hoãn** (`[ ]`) | Đang vẽ 2D top-down vuông trên lưới | Hoãn (chi phí art + depth sorting rất cao). |
| **F05** | `GameViewModel` + `UiState` + Event (UDF) | **Partial** (`[~]`) | `GameViewModel` giữ `StateFlow<GameUiState>` (`screen`, `soundOn`, `musicOn`, `bestScore`, `coins`, `skin`, `ownedSkins`) và sở hữu `GameEngine`; `GameViewModelTest` | **Còn lại:** đưa điểm và trạng thái `Game Over` vào `GameUiState`; `GameUiEvent` (hiện UI gọi thẳng hàm của ViewModel). |
| **F06** | Navigation + Adaptive UI | **Chưa làm** (`[ ]`) | Chuyển màn hình bằng `when (uiState.screen)` trong `CrossyChickenApp` + `BackHandler` | **Vừa (~2–3h):** thêm `NavHost`, routes (Shop/Settings/HighScores), `WindowSizeClass`. |
| **F07** | Main Menu + Game Over popup | **Improvable** (`[+]`) | `StartScreen` (điểm cao, xu, `Play`, `Customize`, `Settings`), `CustomizeScreen`, `SettingsDialog` và `PauseMenu` dùng Compose, có `@Preview` và `strings.xml`; `Game Over` vẽ trên `Canvas` | **Thấp (dưới ~1–1.5h):** chuyển `Game Over` sang `GameOverDialog` Compose. |
| **F08** | Skin Shop + Theme + Animation | **Improvable** (`[+]`) | 5 chú gà mở khoá bằng xu (Classic miễn phí, Cocoa 50, Midnight 75, Blossom 100, Golden 400), hộp thoại xác nhận, chọn 1 trong 3 bản đồ, theme pixel sáng/tối, nút lún khi bấm, xe chạy ở màn hình bắt đầu | **Thấp:** hoạt ảnh khi mở khoá, chỉnh giá sau khi chơi thử. |
| **F09** | Lưu trữ cục bộ (Room + DataStore), coin, skin | **Partial** (`[~]`) | `HighScoreStore`, `SoundSettingsStore`, `CoinStore`, `ChickenSkinStore`, `GameMapStore` lưu qua `DataStore`; mua gà là một giao dịch; dữ liệu `SharedPreferences` cũ được tự động migrate | **Còn lại (~3–5h):** Room (`GameRecord`) và màn hình High Scores. |
| **F10** | Leaderboard online | **Chưa làm** (`[ ]`) | Không có | **Cao (~6–8h):** Retrofit, API, Repository, màn hình Leaderboard. |
| **F11** | Daily Reward, thông báo, sao lưu | **Chưa làm** (`[ ]`) | Chỉ có `android:allowBackup="true"` mặc định trong `AndroidManifest.xml` | **Vừa (~3–5h):** Daily Reward, `WorkManager`, `NotificationChannel`, `POST_NOTIFICATIONS`. |
| **F12** | Audio + xử lý lifecycle | **Improvable** (`[+]`) | `SoundManager` (`SoundPool` cho `hop`/`hit`/`splash`/`coin`/`rev`, `release()`; `sound_on`, `music_on` lưu qua `SoundSettingsStore`), `MusicPlayer` (`MediaPlayer`, 2 bản nhạc loop, `AudioFocus`), `onPause()` tự pause game + dừng `GameThread`, `SurfaceHolder` lifecycle | **Thấp (~1h):** slider âm lượng.<br>**Đầy đủ (~2–3h):** test lifecycle nâng cao trên máy thật. |
| **F13** | Dependency Injection (Hilt) | **Improvable** (`[+]`) | `AppContainer` thủ công, tạo trong `CrossyChickenApplication`; `GameViewModel` nhận repository qua constructor | **Tuỳ chọn (~2–4h):** chuyển sang Hilt khi có nhiều Repository/ViewModel/Worker hơn. |

---

## 3. Chi tiết source hiện có

- **Core & Model (`game/`):** [`GameEngine.kt`](../app/src/main/java/com/example/crossychicken/game/GameEngine.kt) và [`game/model/`](../app/src/main/java/com/example/crossychicken/game/model) (`Lane`, `Car`, `VehicleType`, `WoodLog`, `ChickenSkin`, `GameMap`).
- **Render & Input:** [`GameView.kt`](../app/src/main/java/com/example/crossychicken/game/GameView.kt) (luồng game, tap/swipe, điểm, Game Over), [`GameRenderer.kt`](../app/src/main/java/com/example/crossychicken/game/GameRenderer.kt) (vẽ thế giới và hoạt ảnh chết), [`GameSprites.kt`](../app/src/main/java/com/example/crossychicken/game/GameSprites.kt) (nạp sprite).
- **Activity:** [`MainActivity.kt`](../app/src/main/java/com/example/crossychicken/MainActivity.kt) (nối `GameView` với `GameViewModel`, phím `WASD`/mũi tên, `onPause`/`onResume`).
- **State & Compose UI (`ui/`):** [`GameViewModel.kt`](../app/src/main/java/com/example/crossychicken/ui/GameViewModel.kt), [`GameUiState.kt`](../app/src/main/java/com/example/crossychicken/ui/GameUiState.kt), [`CrossyChickenApp.kt`](../app/src/main/java/com/example/crossychicken/ui/CrossyChickenApp.kt) (chọn màn hình, `BackHandler`), [`StartScreen.kt`](../app/src/main/java/com/example/crossychicken/ui/StartScreen.kt), [`CustomizeScreen.kt`](../app/src/main/java/com/example/crossychicken/ui/CustomizeScreen.kt), [`PauseMenu.kt`](../app/src/main/java/com/example/crossychicken/ui/PauseMenu.kt), [`components/`](../app/src/main/java/com/example/crossychicken/ui/components), [`theme/`](../app/src/main/java/com/example/crossychicken/ui/theme).
- **DI:** [`CrossyChickenApplication.kt`](../app/src/main/java/com/example/crossychicken/CrossyChickenApplication.kt), [`AppContainer.kt`](../app/src/main/java/com/example/crossychicken/data/AppContainer.kt).
- **Data & Audio ([`data/`](../app/src/main/java/com/example/crossychicken/data)):** `HighScoreStore`, `SoundSettingsStore`, `CoinStore`, `ChickenSkinStore`, `GameMapStore`, `UserPreferencesDataStore` (DataStore + migrate dữ liệu cũ), `SoundManager`, `MusicPlayer`; `res/raw/{hop,hit,splash,coin,rev}.wav`, `res/raw/music_{menu,game}.ogg`.
- **Unit test ([`test/`](../app/src/test/java/com/example/crossychicken)):** engine (`game/`), ViewModel (`ui/`), lưu trữ (`data/`), chạy bằng `./gradlew testDebugUnitTest`.
- **Test trên máy/emulator:** [`DelayBugRegressionTest.kt`](../app/src/androidTest/java/com/example/crossychicken/DelayBugRegressionTest.kt), [`CustomizeScreenTest.kt`](../app/src/androidTest/java/com/example/crossychicken/CustomizeScreenTest.kt).
- **Bug docs:** `bug/delay/` (3 bug đã fix trong `main`, `touch-action-up-delay` đang Open).
- **Asset:** nguồn và giấy phép trong [`licenses/`](../licenses).
