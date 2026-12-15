# Trạng thái hiện tại của dự án (Current Status)

- **Branch đang kiểm tra:** `fix/gameview-performance` (dựa trên `demo`)
- **Đối chiếu theo:** [specs/over-view.md](over-view.md)

---

## 1. Tổng quan tiến độ

| Nhóm | Hoàn thành | Partial | Chưa làm |
|---|---|---|---|
| **Cấu hình Android (SDK)** | 3 | 1 | 0 |
| **Tech Stack** | 4 | 1 | 0 |
| **MVP (Phase 1)** | 6 | 0 | 0 |
| **Phase 2** | 0 | 2 | 2 |

> **Kết luận ngắn:** Toàn bộ **MVP (Phase 1)** đã chạy được hoàn chỉnh; một phần **Phase 2** (SFX + nút bật/tắt âm thanh, tăng tốc độ camera theo điểm) cũng đã được tích hợp sẵn.

---

## 2. Chi tiết đã làm (Done)

### Gameplay & Engine (`game/`)
- **Lưới 2D (`GameEngine.cols = 9`):** Chia màn hình theo ô vuông (`cellSize = width / 9`), sinh làn đường vô hạn phía trước và dọn các làn đã khuất phía sau camera (`GameEngine.kt`).
- **3 loại làn đường (`Lane.kt`):**
  - `GRASS`: nền cỏ xen kẽ 2 màu, có cây (`obstacles`) ở tối đa 1–4 cột và tránh đặt cây ở 2 hàng liên tiếp để đảm bảo luôn có đường đi.
  - `ROAD`: xe (`Car`) chạy 2 chiều với vận tốc và độ dài ngẫu nhiên; kiểm tra va chạm `hitByCar()`.
  - `RIVER`: khúc gỗ (`WoodLog`) trôi 2 chiều; kiểm tra đứng trên gỗ và kéo nhân vật trôi theo (`riverKills()`), rơi xuống nước hoặc trôi khỏi màn hình sẽ thua.
- **Điều khiển & Camera:**
  - Chạm để tiến lên, vuốt 4 hướng (`GameView.onTouchEvent`) và hỗ trợ phím `WASD` / mũi tên (`MainActivity.onKeyDown`).
  - Camera tự cuộn (`cameraRow`) sau bước tiến đầu tiên và bám theo `bestRow - 3`; tụt khỏi camera sẽ thua.
- **Tối ưu vòng lặp render (nhánh `fix/gameview-performance`):** Khóa nhịp ~60fps, ngủ khi pause, kiểm tra vòng đời `Surface` và cache mã màu.

### UI, Lưu trữ & Âm thanh (`MainActivity.kt`, `data/`)
- **Compose UI:** Màn hình `StartScreen` (Best score, nút `Play`, nút `Sound: On/Off`), nút Pause (`II`), và `PauseMenu` (`Resume`, `Restart`, `Sound: On/Off`, `Main Menu`), kèm `BackHandler` và tự động pause trong `onPause()`.
- **Canvas HUD & Game Over:** Hiển thị `Score` / `Best` góc trên trái và lớp phủ `Game Over` + `Tap to restart` trực tiếp trên `Canvas`.
- **Persistence (`HighScoreStore.kt`, `SoundManager.kt`):** Lưu `high_score` và `sound_on` cục bộ bằng `SharedPreferences("crossy_chicken")`.
- **Âm thanh (`SoundManager.kt`):** Phát 3 hiệu ứng `hop.wav`, `hit.wav`, `splash.wav` qua `SoundPool`.

### Kiểm thử & Tài liệu Bug
- Unit test: `GameEngineResponsivenessTest.kt` (3/3 unit tests pass).
- Instrumented test: `DelayBugRegressionTest.kt` (4/4 instrumented tests pass trên `emulator-5554`).
- Tài liệu bug độ trễ tại `bug/delay/`.

---

## 3. Các mục Partial (làm dở / lệch spec)

1. **`targetSdk` / `compileSdk` (`app/build.gradle.kts`):** Spec ghi `35`, source hiện cấu hình `37`.
2. **UI bằng Jetpack Compose:** `StartScreen` và `PauseMenu` đã dùng Compose, nhưng **HUD điểm số** và **màn hình Game Over** vẫn đang vẽ trực tiếp bằng `Canvas` trong `GameView.draw()`.
3. **Âm thanh Phase 2:** Đã có SFX (`hop`, `hit`, `splash`) + nút bật/tắt âm thanh, **chưa có nhạc nền (BGM)**.
4. **Animation & Độ khó theo điểm số:**
   - Camera cuộn nhanh dần theo `bestRow` (`min(1.2f, 0.4f + bestRow * 0.005f)`).
   - **Chưa có** animation nhảy/va chạm (nhân vật, xe, khúc gỗ vẫn là hình chữ nhật placeholder).
   - **Chưa có** tăng tốc độ xe hoặc độ khó sinh làn theo điểm số.

---

## 4. Các mục chưa làm (Todo)

- **Coins & Skin:** Thu thập xu trên bản đồ và màn hình chọn/mở khóa skin nhân vật.
- **Địa hình & hiệu ứng mới:** Đường ray tàu hỏa (xe lửa), hiệu ứng thời tiết / ngày-đêm.
- **Bug open còn ghi nhận:** [`bug/delay/touch-action-up-delay.md`](../bug/delay/touch-action-up-delay.md) (`onTouchEvent` xử lý swipe ở `ACTION_UP` thay vì `ACTION_MOVE`).
