# 07 – Cross-cutting (F12, F13)

Các mục không thuộc một màn hình cụ thể nhưng ảnh hưởng toàn game. Thiếu trong kế hoạch gốc.

---

## F12 – Audio + xử lý lifecycle

- [+] **Trạng thái:** Improvable *(đã có `SoundPool` SFX (nhảy, va chạm, rơi nước, nhặt xu, rồ ga), 2 bản nhạc nền loop (`MusicPlayer`), `AudioFocus`, `SettingsDialog` bật/tắt nhạc và hiệu ứng, `onPause`/`SurfaceHolder` lifecycle; có thể nâng cấp thêm)*  |  **Conflict:** 🟡  |  **Phụ thuộc:** F03
- **Cost nâng cấp:** **Thấp (~1 giờ)** để thêm slider âm lượng cho nhạc và hiệu ứng.

### Mục tiêu

Game phản ứng đúng khi người dùng bấm Home, có cuộc gọi, xoay màn hình, hoặc hệ điều hành kill tiến trình; có âm thanh với điều khiển bật/tắt.

### Phạm vi

**Lifecycle**
- Tự động **Pause** khi `ON_PAUSE`/`ON_STOP`; dừng game loop, không tiêu pin khi ở nền.
- Không tự chạy tiếp khi quay lại; chờ người chơi bấm Resume.
- Lưu những thứ cần thiết trước khi vào nền (coin vừa nhặt, kỷ lục) để không mất nếu tiến trình bị kill.
- Nếu dùng `SurfaceView`: tạo/huỷ tài nguyên đúng lúc `surfaceCreated`/`surfaceDestroyed`.

**Audio**
- Nhạc nền: stream (`MediaPlayer`/`ExoPlayer`). Hiệu ứng ngắn (nhảy, nhặt coin, chết): `SoundPool`.
- Xử lý audio focus (cuộc gọi, app khác phát nhạc); tạm dừng/hạ âm lượng khi mất focus.
- Cài đặt bật/tắt và âm lượng lưu bằng DataStore (F09), phát lại đúng khi khởi động.
- Giải phóng tài nguyên khi thoát game.

### Công việc

- [ ] Observer lifecycle (`LifecycleEventObserver` hoặc `LifecycleResumeEffect`) gửi `GameUiEvent.Pause`.
- [ ] `AudioManager` wrapper trong `platform/` (không rải `SoundPool` khắp code).
- [ ] Bắt `GameEvent` để phát đúng âm thanh (ví dụ `ChickenDied` → âm chết).
- [x] Nút nhạc và âm thanh trong `SettingsDialog`, mở từ màn hình bắt đầu và menu pause.
- [x] Nhạc nền: `GameUiState.musicTrack` chọn bản nhạc theo màn hình, `MusicPlayer` phát bằng `MediaPlayer`; im lặng khi pause, khi rời app và khi mất audio focus.
- [ ] Test thủ công: Home, cuộc gọi, xoay màn hình, "Don't keep activities", kill process rồi mở lại.

### Đối chiếu với app hiện có

- [ ] Demo đã xử lý lifecycle chưa? Game loop có tiếp tục chạy khi app ở nền không?
- [ ] Đã có âm thanh chưa? Dùng API nào, có rò rỉ `MediaPlayer` không?
- [ ] Activity có khai báo `configChanges` để tự xử lý xoay màn hình không? (ảnh hưởng cách lưu/khôi phục)
- [ ] Có thư viện/engine nào đang tự quản audio không?

### Tiêu chí nghiệm thu

- [ ] Vào nền rồi quay lại: game ở trạng thái Pause, không crash, không nhảy vọt thời gian.
- [ ] Có cuộc gọi đến: nhạc dừng/hạ, sau đó phục hồi hợp lý.
- [ ] Tắt âm thanh trong Settings có hiệu lực ngay và còn sau khi mở lại app.
- [ ] Profiler không cho thấy rò rỉ audio/surface sau nhiều lần vào/ra game.

### Quyết định

_(dán template Conflict Review vào đây)_

---

## F13 – Dependency Injection (Hilt)

- [+] **Trạng thái:** Improvable *(đã có `AppContainer` thủ công; Hilt là tuỳ chọn)*  |  **Conflict:** 🟡  |  **Phụ thuộc:** không

### Khi nào nên làm

Khi số lượng `Repository`, `ViewModel`, `Worker` tăng và việc tự khởi tạo thủ công bắt đầu gây rối. Với app nhỏ, một `AppContainer` thủ công cũng đủ và đơn giản hơn.

### Phạm vi

- `@HiltAndroidApp`, `@AndroidEntryPoint`, `@HiltViewModel`.
- Module cung cấp: `AppDatabase`, DAO, DataStore, Retrofit, Repository, `Clock` (để test logic theo ngày).
- Worker dùng `@HiltWorker` + `HiltWorkerFactory`.
- Engine game không bắt buộc đưa vào DI; có thể tạo qua factory để test dễ hơn.

### Công việc

- [ ] Thêm plugin/thư viện Hilt (và KSP/kapt theo cấu hình dự án).
- [ ] Chuyển từng ViewModel/Repository sang inject, từng cái một.
- [ ] Cấu hình WorkManager dùng `HiltWorkerFactory` (nếu có F11).
- [ ] Thay `Clock`/`Dispatcher` bằng bản inject để unit test.

### Đối chiếu với app hiện có

- [ ] Demo đang khởi tạo phụ thuộc thế nào: `viewModel()` mặc định, `ViewModelProvider.Factory` tự viết, hay `AppContainer`?
- [ ] Đã có Hilt/Koin chưa? Không trộn hai framework DI.
- [ ] Dự án đang dùng KSP hay kapt? (ảnh hưởng thời gian build và cấu hình)
- [ ] Có Activity/Service nào cần `@AndroidEntryPoint` thêm không?

### Hướng xử lý khi conflict

- Đã có `AppContainer` chạy tốt: **không bắt buộc** đổi sang Hilt; chỉ làm nếu bạn muốn học/đồng bộ với khoá học.
- Chuyển dần: Hilt và khởi tạo thủ công có thể cùng tồn tại tạm thời trong lúc migrate.

### Tiêu chí nghiệm thu

- [x] Build sạch, app chạy như trước.
- [x] ViewModel/Repository test được bằng cách truyền fake qua constructor.

### Quyết định

**Ngày xem xét:** 2026-12-27
**Hiện trạng demo:** `GameView` tự khởi tạo `HighScoreStore` và `SoundManager`.
**Xung đột phát hiện:** không có.
**Hướng xử lý:** [ ] Giữ nguyên / [ ] Thêm adapter / [x] Refactor / [ ] Thay thế / [ ] Bỏ feature
**Lý do:** app còn nhỏ nên `AppContainer` là đủ, đúng cách khoá học hướng dẫn.
**Việc cần làm thêm:** cân nhắc Hilt khi có thêm Worker (F11) hoặc nhiều ViewModel.

---

## Checklist chung trước khi phát hành (không gắn với feature nào)

- [ ] Đổi tên app, logo, asset, tên skin nếu đang dùng nội dung của Crossy Road.
- [ ] Test trên ít nhất một máy yếu thật (RAM 2–3 GB) và một máy màn hình lớn/gập.
- [ ] Crash reporting (ví dụ Crashlytics) và analytics tối thiểu, kèm consent nếu cần.
- [ ] Khai báo Data Safety trên Play Console.
- [ ] Build AAB, bật R8/shrink, kiểm tra kích thước.
- [ ] Soft launch ở một vài thị trường; theo dõi D1/D7 và crash-free rate.
