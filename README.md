# Crossy Chicken

> Game arcade 2D dạng lưới (grid-based) trên Android, lấy cảm hứng từ *Crossy Road*. Điều khiển chú gà vượt qua đường xe cộ, sông nước và chướng ngại vật để đạt điểm cao nhất.

---

## Preview

> *(Cập nhật ảnh chụp màn hình game sau khi hoàn thiện UI)*

| Start | Gameplay | Game Over |
| :---: | :---: | :---: |
| *Coming soon* | *Coming soon* | *Coming soon* |

---

## Tính năng chính

- **Lối chơi 2D dạng lưới (Grid):** Bản đồ chia ô vuông rõ ràng với các làn cỏ, đường xe chạy và sông.
- **Điều khiển trực quan:** Chạm (Tap) hoặc vuốt (Swipe) để di chuyển linh hoạt theo từng ô.
- **Thử thách liên tục:** Xe cộ và khúc gỗ di chuyển liên tục, màn hình tự cuộn theo bước tiến.
- **Lưu điểm cao (High Score):** Tự động lưu kỷ lục cá nhân ngay trên thiết bị.
- **Giao diện tối giản:** Gọn nhẹ, vào game nhanh, tập trung hoàn toàn vào trải nghiệm chơi.

---

## Tech Stack & Yêu cầu

- **Ngôn ngữ:** Kotlin
- **Android:** `minSdk 24` (Android 7.0+) · `targetSdk 35` · Portrait
- **Game & Đồ họa 2D:** Custom `SurfaceView` + Android `Canvas`
- **Giao diện (UI):** Jetpack Compose
- **Lưu trữ & Âm thanh:** `SharedPreferences` · `SoundPool`

---

## Quick Start

1. Clone project:
   ```bash
   git clone <repo-url>
   ```
2. Mở thư mục dự án bằng **Android Studio**.
3. Chờ Gradle sync xong, chọn thiết bị/Emulator (**Android 7.0+** / API 24+) và nhấn **Run**.
