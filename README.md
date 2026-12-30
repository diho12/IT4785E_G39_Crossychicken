# Crossy2D

> Game arcade 2D dạng lưới (grid-based) trên Android, lấy cảm hứng từ *Crossy Road*. Điều khiển chú gà vượt qua đường xe cộ, sông nước và chướng ngại vật để đạt điểm cao nhất.

---

## Preview

| Start | Customize | Gameplay | Game Over |
| :---: | :---: | :---: | :---: |
| ![Màn hình bắt đầu](docs/images/start.png) | ![Màn hình chọn gà](docs/images/customize.png) | ![Màn chơi](docs/images/gameplay.png) | ![Màn hình thua](docs/images/gameover.png) |

**Bản đồ:** đồng cỏ, sa mạc và tuyết

![Ba bản đồ](docs/images/maps.png)

---

## Tính năng chính

- **Lối chơi 2D dạng lưới (Grid):** Bản đồ chia ô vuông rõ ràng với các làn cỏ, đường xe chạy và sông.
- **Điều khiển trực quan:** Chạm (Tap) hoặc vuốt (Swipe) để di chuyển linh hoạt theo từng ô.
- **Thử thách liên tục:** Xe cộ và khúc gỗ di chuyển liên tục, màn hình tự cuộn theo bước tiến.
- **Tay đua đường phố:** Có làn đường trông rất vắng, cho tới khi gà đứng ngay trước nó; tiếng rồ ga và dấu `!` báo phía xe sắp lao tới.
- **Chọn bản đồ:** Đồng cỏ, sa mạc hoặc tuyết.
- **Chọn nhân vật:** 5 chú gà, mở khóa bằng xu nhặt được, trong đó có chú gà vàng.
- **Nhặt xu:** Xu xuất hiện ngẫu nhiên trên các ô cỏ trống; cứ mỗi 50 điểm, mỗi đoạn cỏ có thêm 1 xu.
- **Lưu điểm cao (High Score):** Tự động lưu kỷ lục cá nhân ngay trên thiết bị.
- **Nhạc nền & cài đặt:** Hai bản nhạc riêng cho menu và lúc chơi; bật/tắt nhạc và hiệu ứng âm thanh trong Settings.
- **Giao diện pixel 8-bit:** Gọn nhẹ, vào game nhanh, tập trung hoàn toàn vào trải nghiệm chơi.

---

## Tech Stack & Yêu cầu

- **Ngôn ngữ:** Kotlin
- **Android:** `minSdk 24` (Android 7.0+) · `targetSdk 37` · Portrait
- **Game & Đồ họa 2D:** Custom `SurfaceView` + Android `Canvas`
- **Giao diện (UI):** Jetpack Compose
- **Lưu trữ & Âm thanh:** `DataStore` · `SoundPool` · `MediaPlayer`

---

## Credit

- **Texture mặt đất và bờ sông:** [Ninja Adventure Asset Pack](https://pixel-boy.itch.io/ninja-adventure-asset-pack) của [Pixel-Boy](https://pixel-boy.itch.io/) và [AAA](https://www.instagram.com/challenger.aaa/) (CC0 1.0)
- **Font:** [Press Start 2P](https://fonts.google.com/specimen/Press+Start+2P) (SIL Open Font License 1.1)

Chi tiết giấy phép nằm trong thư mục [`licenses/`](licenses/).

---

## Quick Start

1. Clone project:
   ```bash
   git clone <repo-url>
   ```
2. Mở thư mục dự án bằng **Android Studio**.
3. Chờ Gradle sync xong, chọn thiết bị/Emulator (**Android 7.0+** / API 24+) và nhấn **Run**.
