# 04 – UI Screens (F07, F08)

---

## F07 – Main Menu + Game Over popup

- [+] **Trạng thái:** Improvable *(đã có đủ luồng `StartScreen`, `PauseMenu` Compose và `Game Over` trên `Canvas`; có thể nâng cấp thêm)*  |  **Conflict:** 🟢  |  **Phụ thuộc:** F05
- **Cost nâng cấp:** **Thấp (~1–1.5 giờ)** để chuyển `Game Over` từ `Canvas` sang `GameOverDialog` Compose; `strings.xml` và `@Preview` đã xong *(thấp hơn mức ~3–4 giờ nếu làm kèm màn Shop/HighScores ngay)*.

### Mục tiêu

Màn hình tĩnh bao quanh game: vào game, xem kỷ lục, vào shop/cài đặt, và kết thúc ván.

### Phạm vi

**Main Menu:** logo, hình đại diện gà, nút `Play`, `Skin Shop`, `High Scores`, `Settings`.

**Game Over (popup/overlay):** điểm ván vừa chơi, điểm kỷ lục, coin nhặt được, nút `Replay`, `Menu`. Đánh dấu "New Best!" khi phá kỷ lục.

### Công việc

- [x] `MainMenuScreen` stateless (nhận state + callback, dễ preview). *(`StartScreen`)*
- [ ] `GameOverDialog` hiển thị dựa trên `GameUiState.phase == GameOver`.
- [x] `@Preview` cho từng màn hình với dữ liệu giả.
- [x] Nội dung chữ để trong `strings.xml` (sẵn sàng đa ngôn ngữ).
- [~] Nội dung hình (`contentDescription`) cho accessibility. *(đã có cho nút Pause; menu chưa có hình)*

### Đối chiếu với app hiện có

- [ ] Demo đã có menu/Game Over chưa? Giữ lại cái nào đang dùng ổn?
- [ ] Đang dùng asset gốc của Crossy Road (logo, gà)? Cân nhắc thay trước khi phát hành (xem README mục bản quyền).
- [ ] Màn hình hiện tại là stateless hay tự giữ state bên trong?

### Hướng xử lý khi conflict

Rủi ro thấp. Nếu đã có màn hình tương tự, chỉ cần refactor thành stateless và nối vào `GameUiState`; không cần viết lại giao diện.

### Tiêu chí nghiệm thu

- [ ] Replay bắt đầu ván mới sạch (điểm về 0, map mới).
- [ ] Điểm kỷ lục hiển thị đúng sau khi tắt/mở lại app (cần F09; trước đó dùng giá trị tạm).

### Quyết định

_(dán template Conflict Review vào đây)_

---

## F08 – Skin Shop + Theme + Animation

- [ ] **Trạng thái:** chưa làm  |  **Conflict:** 🟡  |  **Phụ thuộc:** F09 (coin và skin đã mở)

### Mục tiêu

Người chơi dùng coin để mở khoá và chọn skin; giao diện thống nhất phong cách retro/pixel.

### Phạm vi

- `LazyVerticalGrid` hiển thị `List<Skin>`: ảnh, tên, giá, trạng thái (khoá / đã mở / đang dùng).
- Luồng mua: đủ coin → trừ coin + đánh dấu mở khoá **trong một giao dịch** (tránh trừ coin mà không mở khoá).
- `MaterialTheme` tuỳ chỉnh: màu, typography pixel, shape.
- Animation: gà nảy nhẹ khi nhảy, icon nảy khi mở khoá (`animateFloatAsState`, `AnimatedVisibility`).
- Skin định nghĩa bằng dữ liệu (id, tên, giá, tên asset), không viết riêng từng skin trong code.

### Công việc

- [ ] Model `Skin` + nguồn dữ liệu skin (file JSON/Kotlin list).
- [ ] `SkinShopViewModel` + `SkinShopUiState`.
- [ ] `SkinRepository`: mua, chọn, đọc danh sách đã mở (dựa trên F09).
- [ ] Renderer dùng đúng sprite theo `selectedSkinId`.
- [ ] Theme retro dùng chung cho mọi màn hình.
- [ ] (Tuỳ chọn) tải ảnh skin từ mạng bằng Coil, xem F10.

### Đối chiếu với app hiện có

- [ ] Demo đã có cơ chế skin/đổi nhân vật chưa? Sprite đang được chọn thế nào?
- [ ] Đã có `MaterialTheme` riêng chưa? Đổi theme có làm vỡ màu các màn hình đang có không?
- [ ] Coin hiện đang được giữ ở đâu (biến trong memory, SharedPreferences)? Nếu chưa lưu bền thì mua skin sẽ mất khi tắt app, nên F09 phải đi trước.
- [ ] Renderer (F03) có hỗ trợ đổi sprite gà theo skin không?

### Hướng xử lý khi conflict

- Theme: đổi từng màn hình, bắt đầu bằng màn hình mới; tránh đổi toàn app một lần.
- Skin cũ hard-code: chuyển thành dữ liệu, giữ id cũ để save cũ vẫn đọc được.

### Tiêu chí nghiệm thu

- [ ] Không thể mua skin khi thiếu coin; không thể mua trùng.
- [ ] Mở khoá và coin còn nguyên sau khi tắt app.
- [ ] Skin được chọn xuất hiện đúng trong ván chơi.

### Quyết định

_(dán template Conflict Review vào đây)_
