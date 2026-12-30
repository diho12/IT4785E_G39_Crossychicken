# Crossy2D — Project Overview

> **IT4785E - Nhóm 39** | Game arcade 2D dạng lưới (grid-based) trên Android, lấy cảm hứng từ *Crossy Road*.

---

## 1. Cấu hình Android (SDK)

- [x] **Ngôn ngữ:** Kotlin
- [x] **`minSdk`:** 24 (Android 7.0) — phủ hầu hết thiết bị thực tế, tương thích tốt với các thư viện Kotlin/Jetpack hiện đại.
- [x] **`targetSdk` / `compileSdk`:** 37
- [x] **Màn hình:** Dọc (Portrait)

---

## 2. Tech Stack (Đề xuất tối giản)

| Thành phần | Công nghệ đề xuất | Trạng thái | Ghi chú thực tế |
|---|---|---|---|
| **Game Rendering & Loop** | Custom `SurfaceView` + Android `Canvas` | Done | `GameView` chạy vòng lặp ~60fps, vẽ trực tiếp lên `Canvas`. |
| **UI (Menu, HUD, Dialog)** | **Jetpack Compose** *(hoặc XML đơn giản)* | Partial | `StartScreen`, `CustomizeScreen`, nút Pause & `PauseMenu` dùng Compose; HUD điểm & `Game Over` hiện vẽ trên `Canvas` của `GameView`. |
| **Lưu trữ dữ liệu** | `SharedPreferences` (hoặc DataStore) | Done | Điểm cao, âm thanh, xu và gà đã mở lưu qua `DataStore` (tự migrate từ `SharedPreferences`). |
| **Âm thanh** | `SoundPool`, `MediaPlayer` | Done | `SoundManager` dùng `SoundPool` cho SFX (`hop.wav`, `hit.wav`, `splash.wav`, `coin.wav`, `rev.wav`); `MusicPlayer` dùng `MediaPlayer` cho nhạc nền (`music_menu.ogg`, `music_game.ogg`). |
| **Kiến trúc** | Single-Activity + State đơn giản | Done | `MainActivity` + `GameViewModel` (`StateFlow<GameUiState>`); `GameEngine`, `GameView`, `ui/` và `data/` tách riêng. |

---

## 3. Phạm vi dự án (Scope)

### MVP (Phase 1 — Cốt lõi chạy được)
- [x] Màn hình game 2D chia theo hệ thống **Grid** (ô vuông).
- [x] Các loại làn đường cơ bản: cỏ (an toàn), đường xe chạy, sông.
- [x] Nhân vật di chuyển theo từng ô (Tap / Swipe) + camera tự cuộn theo tiến độ *(có thêm hỗ trợ phím WASD / mũi tên)*.
- [x] Chướng ngại vật cơ bản (xe, khúc gỗ, vật cản tĩnh) & xử lý va chạm.
- [x] Tính điểm theo quãng đường tiến lên & lưu **High Score** cục bộ.
- [x] UI tối giản: Màn hình **Start**, **HUD** (điểm hiện tại), màn hình **Game Over** (chơi lại) *(có thêm màn hình Pause)*.

### Phase 2 (Mở rộng & Hoàn thiện)
- [x] Âm thanh (SFX nhảy, va chạm, nhạc nền) + nút bật/tắt nhạc và âm thanh trong Settings.
- [x] Thu thập xu (Coins) và hệ thống chọn/mở khóa skin nhân vật *(5 chú gà)*.
- [ ] **[Partial]** Thêm loại địa hình & chướng ngại vật mới (đường ray tàu hỏa, hiệu ứng thời tiết/ngày-đêm) *(đã có làn cao tốc và bản đồ sa mạc, tuyết; chưa có tàu hỏa, thời tiết)*.
- [ ] **[Partial]** Cải thiện animation (hiệu ứng nhảy, va chạm) và tối ưu độ khó theo điểm số *(camera tự cuộn có tăng tốc theo `bestRow`; đã có animation khi chết và xu quay; chưa có animation nhảy, chưa scale tốc độ xe/mật độ vật cản theo điểm)*.
