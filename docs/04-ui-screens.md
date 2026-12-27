# 04 – UI Screens (F07, F08)

---

## F07 – Main Menu + Game Over popup

- [+] **Trạng thái:** Improvable *(đã có đủ luồng `StartScreen`, `CustomizeScreen`, `PauseMenu` Compose và `Game Over` trên `Canvas`; có thể nâng cấp thêm)*  |  **Conflict:** 🟢  |  **Phụ thuộc:** F05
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
- [~] Nội dung hình (`contentDescription`) cho accessibility. *(đã có cho nút Pause, xu và khoá; hình trang trí để `null`)*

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

**Ngày xem xét:** 2026-12-27
**Hiện trạng demo:** menu, chọn gà và Pause dùng Compose với theme pixel riêng; `Game Over` vẽ trên `Canvas` sau khi hoạt ảnh chết kết thúc.
**Xung đột phát hiện:** không có.
**Hướng xử lý:** [ ] Giữ nguyên / [ ] Thêm adapter / [x] Refactor / [ ] Thay thế / [ ] Bỏ feature
**Lý do:** giữ luồng màn hình cũ, làm lại giao diện theo theme chung.
**Việc cần làm thêm:** chuyển `Game Over` sang `GameOverDialog` Compose (có thể dùng bài animation của khoá học).

---

## F08 – Skin Shop + Theme + Animation

- [+] **Trạng thái:** Improvable *(5 chú gà mở khoá bằng xu, theme pixel, hoạt ảnh menu và hoạt ảnh chết đã xong)*  |  **Conflict:** 🟡  |  **Phụ thuộc:** F09 (coin và skin đã mở)

### Mục tiêu

Người chơi dùng coin để mở khoá và chọn skin; giao diện thống nhất phong cách retro/pixel.

### Phạm vi

- `LazyVerticalGrid` hiển thị `List<Skin>`: ảnh, tên, giá, trạng thái (khoá / đã mở / đang dùng).
- Luồng mua: đủ coin → trừ coin + đánh dấu mở khoá **trong một giao dịch** (tránh trừ coin mà không mở khoá).
- `MaterialTheme` tuỳ chỉnh: màu, typography pixel, shape.
- Animation: gà nảy nhẹ khi nhảy, icon nảy khi mở khoá (`animateFloatAsState`, `AnimatedVisibility`).
- Skin định nghĩa bằng dữ liệu (id, tên, giá, tên asset), không viết riêng từng skin trong code.

### Công việc

- [x] Model `Skin` + nguồn dữ liệu skin (file JSON/Kotlin list). *([`ChickenSkin`](../app/src/main/java/com/example/crossychicken/game/model/ChickenSkin.kt): Classic 0, Cocoa 50, Midnight 75, Blossom 100, Golden 400 xu)*
- [x] `SkinShopViewModel` + `SkinShopUiState`. *(dùng chung `GameViewModel` + `GameUiState`)*
- [x] `SkinRepository`: mua, chọn, đọc danh sách đã mở (dựa trên F09). *(`ChickenSkinRepository`)*
- [x] Renderer dùng đúng sprite theo `selectedSkinId`.
- [x] Theme retro dùng chung cho mọi màn hình.
- [ ] (Tuỳ chọn) tải ảnh skin từ mạng bằng Coil, xem F10.

### Đối chiếu với app hiện có

- [x] Demo đã có cơ chế skin/đổi nhân vật chưa? Sprite đang được chọn thế nào? *(chọn theo `GameUiState.skin`)*
- [x] Đã có `MaterialTheme` riêng chưa? Đổi theme có làm vỡ màu các màn hình đang có không? *(`CrossyChickenTheme`, có bản sáng và tối)*
- [x] Coin hiện đang được giữ ở đâu (biến trong memory, SharedPreferences)? Nếu chưa lưu bền thì mua skin sẽ mất khi tắt app, nên F09 phải đi trước. *(DataStore, qua `CoinRepository`)*
- [x] Renderer (F03) có hỗ trợ đổi sprite gà theo skin không? *(có)*

### Hướng xử lý khi conflict

- Theme: đổi từng màn hình, bắt đầu bằng màn hình mới; tránh đổi toàn app một lần.
- Skin cũ hard-code: chuyển thành dữ liệu, giữ id cũ để save cũ vẫn đọc được.

### Tiêu chí nghiệm thu

- [x] Không thể mua skin khi thiếu coin; không thể mua trùng.
- [x] Mở khoá và coin còn nguyên sau khi tắt app.
- [x] Skin được chọn xuất hiện đúng trong ván chơi.

### Quyết định

**Ngày xem xét:** 2026-12-27
**Hiện trạng demo:** gà là một ô vuông trắng, chưa có xu hay skin.
**Xung đột phát hiện:** không có; người đã chọn gà khi còn miễn phí quay về Classic cho tới khi mua.
**Hướng xử lý:** [ ] Giữ nguyên / [ ] Thêm adapter / [ ] Refactor / [x] Thay thế / [ ] Bỏ feature
**Lý do:** trừ xu, mở khoá và chọn gà nằm trong một lần ghi DataStore, nên không mất xu oan.
**Việc cần làm thêm:** xem lại giá sau khi chơi thử; hoạt ảnh khi mở khoá.
