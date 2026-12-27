# 06 – Online & Background (F10, F11)

Hai feature này là phần phụ, ít đụng code cũ nhưng kéo theo yêu cầu bên ngoài app (backend, quyền, hành vi hệ thống). Nên làm sau cùng.

---

## F10 – Leaderboard online

- [ ] **Trạng thái:** chưa làm  |  **Conflict:** 🟢  |  **Phụ thuộc:** F09

### Mục tiêu

Hiển thị bảng xếp hạng toàn cầu, và (tuỳ chọn) tải ảnh skin/sự kiện từ mạng.

### Quyết định cần chốt trước: nguồn dữ liệu

| Phương án | Hợp khi | Đánh đổi |
|---|---|---|
| **API giả/mock server** | Chỉ để học Retrofit + Repository | Không phải bảng xếp hạng thật |
| **Google Play Games leaderboards** | Phát hành trên Google Play, muốn đỡ tự dựng server | Gắn với Play Games, cần cấu hình Play Console |
| **Firebase (Firestore/Realtime DB)** | Muốn backend nhẹ, tự quản lý | Phải thiết kế rules bảo mật |
| **Server riêng** | Cần toàn quyền kiểm soát | Tốn công vận hành, tự chống gian lận |

> Client luôn có thể bị giả mạo điểm. Nếu bảng xếp hạng quan trọng, việc xác thực phải ở phía server, không tin điểm do app gửi lên.

### Phạm vi

- `LeaderboardApiService` (Retrofit, `suspend fun`).
- `LeaderboardRepository` là điểm truy cập duy nhất; UI không gọi Retrofit trực tiếp.
- Trạng thái UI rõ ràng: `Loading / Success / Error / Empty`.
- Hoạt động khi offline: hiển thị dữ liệu cache gần nhất kèm thông báo, không crash.
- `AsyncImage` (Coil) cho ảnh skin từ URL, có placeholder và ảnh lỗi.

### Công việc

- [ ] Thêm quyền `INTERNET`, cấu hình Retrofit + serializer.
- [ ] Repository có timeout, xử lý lỗi, và (tuỳ chọn) cache vào Room.
- [ ] Màn hình Leaderboard với pull-to-refresh/nút thử lại.
- [ ] Gửi điểm lên server khi có mạng (hàng đợi nếu offline).
- [ ] Không log hoặc lưu thông tin nhạy cảm; khai báo Data Safety khi phát hành.

### Đối chiếu với app hiện có

- [ ] Đã có thư viện mạng nào (Retrofit, Ktor, OkHttp) trong dự án chưa? Tránh thêm thư viện thứ hai cùng chức năng.
- [ ] Đã có backend hoặc kế hoạch backend chưa?
- [ ] Màn hình High Scores hiện tại chỉ hiển thị dữ liệu cục bộ? Nếu có, nên gộp thành một màn hình với hai tab (Cá nhân/Toàn cầu) thay vì thêm màn hình mới.
- [ ] App có chính sách quyền riêng tư/consent chưa (cần khi có mạng và analytics)?

### Hướng xử lý khi conflict

Gần như cộng thêm. Điểm cần cẩn thận duy nhất là thống nhất mô hình dữ liệu điểm giữa bản cục bộ (`GameRecord`) và bản online để không có hai khái niệm "điểm" khác nhau.

### Tiêu chí nghiệm thu

- [ ] Mất mạng giữa chừng: hiện thông báo lỗi, không treo/crash.
- [ ] Gọi mạng không chặn UI (kiểm tra không có jank khi tải).
- [ ] Có kế hoạch rõ về chống gian lận (ghi lại quyết định, kể cả khi quyết định là "chấp nhận rủi ro").

### Quyết định

_(dán template Conflict Review vào đây)_

---

## F11 – Daily Reward, thông báo, sao lưu

- [ ] **Trạng thái:** chưa làm  |  **Conflict:** 🟢  |  **Phụ thuộc:** F09

### Mục tiêu

Giữ chân người chơi bằng phần thưởng hằng ngày, và bảo vệ dữ liệu khi đổi máy.

### Phạm vi

**Daily Reward**
- Nhận thưởng được kiểm tra **ngay trong app khi mở game** (so sánh ngày lần nhận gần nhất). Đây là nguồn đúng, không phụ thuộc Worker.
- `DailyRewardWorker` (`CoroutineWorker`) chỉ để **nhắc** người chơi bằng thông báo.

**Thông báo**
- Android 13+ cần xin quyền runtime `POST_NOTIFICATIONS`; xin vào lúc hợp lý (không xin ngay khi mở app lần đầu).
- Tạo `NotificationChannel`.

**Sao lưu**
- Phương án đơn giản: **Auto Backup** của Android (khai báo `allowBackup`, cấu hình include/exclude) để giữ dữ liệu khi đổi máy.
- Phương án đám mây riêng: cần đăng nhập + backend; chỉ làm nếu thực sự cần đồng bộ giữa nhiều thiết bị.

### Lưu ý về `PeriodicWorkRequest`

- Chu kỳ tối thiểu là 15 phút; 24 giờ là **xấp xỉ**, hệ thống có thể gom lịch để tiết kiệm pin, nên không bảo đảm "đúng 9h sáng".
- Muốn gần đúng giờ: tính `initialDelay` tới giờ mong muốn, và chấp nhận sai số.
- Constraints (Wifi/`UNMETERED`, đang sạc) làm tác vụ có thể trễ nhiều giờ; chỉ áp dụng cho sao lưu, **không** áp dụng cho thông báo nhắc.

### Công việc

- [ ] Lưu `lastClaimDate` trong DataStore; logic `canClaimToday()` thuần Kotlin, có unit test (xử lý đổi múi giờ, chỉnh giờ máy).
- [ ] Màn hình/popup nhận thưởng, cộng coin qua `PlayerRepository`.
- [ ] `ReminderWorker` + `NotificationChannel` + xin quyền `POST_NOTIFICATIONS`.
- [ ] Cấu hình Auto Backup (hoặc ghi lại lý do chọn phương án khác).
- [ ] Nút tắt thông báo trong Settings.

### Đối chiếu với app hiện có

- [ ] `AndroidManifest` đang đặt `allowBackup` thế nào? Có `backup_rules`/`data_extraction_rules` chưa?
- [ ] Đã có thông báo/notification channel nào chưa?
- [ ] `targetSdk` hiện tại là bao nhiêu (ảnh hưởng quyền thông báo và giới hạn tác vụ nền)?
- [ ] Đã có WorkManager trong dự án chưa?
- [ ] Nếu Auto Backup bật mặc định, dữ liệu DB/DataStore có đang bị sao lưu ngoài ý muốn không?

### Hướng xử lý khi conflict

- Nếu bật Auto Backup, kiểm tra dữ liệu nhạy cảm hoặc theo thiết bị (token, ID máy) để loại khỏi bản sao lưu.
- Nếu `targetSdk` thấp, cân nhắc nâng trước; các hành vi nền và quyền khác đáng kể giữa các phiên bản.

### Tiêu chí nghiệm thu

- [ ] Nhận thưởng tối đa một lần mỗi ngày, kể cả khi chỉnh giờ máy.
- [ ] Từ chối quyền thông báo: app vẫn chạy bình thường, không hỏi liên tục.
- [ ] Cài lại trên máy mới (hoặc mô phỏng restore) lấy lại được kỷ lục, coin, skin.

### Quyết định

_(dán template Conflict Review vào đây)_
