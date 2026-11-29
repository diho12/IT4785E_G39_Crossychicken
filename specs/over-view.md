# Crossy Chicken — Project Overview

> **IT4785E - Nhóm 39** | Game arcade 2D dạng lưới (grid-based) trên Android, lấy cảm hứng từ *Crossy Road*.

---

## 1. Cấu hình Android (SDK)

- **Ngôn ngữ:** Kotlin
- **`minSdk`:** 24 (Android 7.0) — phủ hầu hết thiết bị thực tế, tương thích tốt với các thư viện Kotlin/Jetpack hiện đại.
- **`targetSdk` / `compileSdk`:** 35
- **Màn hình:** Dọc (Portrait)

---

## 2. Tech Stack (Đề xuất tối giản)

| Thành phần | Công nghệ đề xuất | Lý do |
|---|---|---|
| **Game Rendering & Loop** | Custom `SurfaceView` + Android `Canvas` | Vẽ 2D theo ô grid trực tiếp, nhẹ, 60fps ổn định, không phụ thuộc thư viện ngoài. |
| **UI (Menu, HUD, Dialog)** | **Jetpack Compose** *(hoặc XML đơn giản)* | Gọn, dễ làm overlay điểm số / Game Over đè lên màn hình game. |
| **Lưu trữ dữ liệu** | `SharedPreferences` (hoặc DataStore) | Lưu điểm cao nhất (High Score) và cài đặt âm thanh offline. |
| **Âm thanh** | `SoundPool` | Phát hiệu ứng âm thanh ngắn (nhảy, va chạm) với độ trễ thấp. |
| **Kiến trúc** | Single-Activity + State đơn giản | Tách biệt rõ Game Engine (logic + vẽ) và lớp UI hiển thị. |

---

## 3. Phạm vi dự án (Scope)

### MVP (Phase 1 — Cốt lõi chạy được)
- Màn hình game 2D chia theo hệ thống **Grid** (ô vuông).
- Các loại làn đường cơ bản: cỏ (an toàn), đường xe chạy, sông.
- Nhân vật di chuyển theo từng ô (Tap / Swipe) + camera tự cuộn theo tiến độ.
- Chướng ngại vật cơ bản (xe, khúc gỗ, vật cản tĩnh) & xử lý va chạm.
- Tính điểm theo quãng đường tiến lên & lưu **High Score** cục bộ.
- UI tối giản: Màn hình **Start**, **HUD** (điểm hiện tại), màn hình **Game Over** (chơi lại).

### Phase 2 (Mở rộng & Hoàn thiện)
- Âm thanh (SFX nhảy, va chạm, nhạc nền) + nút bật/tắt âm thanh.
- Thu thập xu (Coins) và hệ thống chọn/mở khóa skin nhân vật.
- Thêm loại địa hình & chướng ngại vật mới (đường ray tàu hỏa, hiệu ứng thời tiết/ngày-đêm).
- Cải thiện animation (hiệu ứng nhảy, va chạm) và tối ưu độ khó theo điểm số.
