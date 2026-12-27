# Kế hoạch Feature – Game Crossy-style (Android, Kotlin, Compose)

> Tài liệu này là **backlog feature để chọn lọc**, không phải kế hoạch bắt buộc làm từ đầu.
> App đã có bản demo, nên mỗi feature phải qua bước **Đối chiếu với app hiện có** trước khi bắt tay làm.

## 1. Cách dùng tài liệu

1. Đọc bảng tổng quan bên dưới, tick `[x]` vào feature muốn làm.
2. Với mỗi feature đã tick, mở file chi tiết và hoàn thành mục **Đối chiếu với app hiện có**. Ghi quyết định vào mục **Quyết định** của feature đó.
3. Chỉ bắt đầu code sau khi quyết định xong. Mỗi feature nên là một branch/PR riêng, đặt tên theo ID: `feat/F03-renderer`.
4. Khi xong, đổi trạng thái và tick các tiêu chí nghiệm thu (Acceptance criteria).

### Ký hiệu

| Ký hiệu | Ý nghĩa |
|---|---|
| `[ ]` / `[~]` / `[x]` | Chưa làm / Đang làm (Partial) / Xong hoàn toàn |
| `[+]` (**Improvable**) | **Đã xong phần cốt lõi & chạy ổn**, có thể làm tốt hơn (kèm **Cost nâng cấp** & phương án chi phí bằng hoặc thấp hơn) |
| 🔴 | Rủi ro conflict cao với demo (kiến trúc, cách render, state) |
| 🟡 | Rủi ro trung bình (cần kiểm tra vài điểm) |
| 🟢 | Rủi ro thấp (gần như cộng thêm, ít đụng code cũ) |
| ⏸️ | Nên hoãn |

## 2. Bảng tổng quan

Chọn feature bằng cách tick vào cột đầu.

| Chọn | ID | Feature | File | Phụ thuộc | Conflict | Cost nâng cấp (Tối ưu / Đầy đủ) | Module gốc |
|---|---|---|---|---|---|---|---|
| [+] | F01 | Game core thuần Kotlin (grid, va chạm, điểm) + unit test | [01-core-gameplay](01-core-gameplay.md) | – | 🔴 | Thấp (~1–2h) / Vừa (~3–5h) | M2, M8 |
| [+] | F02 | Sinh map vô hạn, camera, hazard (gỗ, tàu, đại bàng), độ khó | [01-core-gameplay](01-core-gameplay.md) | F01 | 🟡 | Thấp (~1–2h) / Cao (~4–8h) | (thiếu trong bản gốc) |
| [+] | F03 | Game loop + Renderer (Canvas / SurfaceView) | [02-rendering](02-rendering.md) | F01 | 🔴 | Thấp (~1–2h) / Cao (~5–8h) | M8 |
| [ ] | F04 | Isometric rendering | [02-rendering](02-rendering.md) | F03 | ⏸️ | Rất cao (hoãn) | M8 |
| [~] | F05 | GameViewModel + UiState + Event từ engine (UDF) | [03-state-and-navigation](03-state-and-navigation.md) | F01 | 🔴 | Vừa (~3–4h) | M2, M4 |
| [ ] | F06 | Navigation + Adaptive UI | [03-state-and-navigation](03-state-and-navigation.md) | F05 | 🟡 | Vừa (~2–3h) | M4 |
| [+] | F07 | Main Menu + Game Over popup | [04-ui-screens](04-ui-screens.md) | F05 | 🟢 | Thấp (~1–1.5h) / Vừa (~3–4h) | M1 |
| [+] | F08 | Skin Shop + theme + animation | [04-ui-screens](04-ui-screens.md) | F09 | 🟡 | Đã xong phần chính | M3 |
| [~] | F09 | Lưu trữ cục bộ (Room + DataStore), coin, skin đã mở | [05-persistence](05-persistence.md) | – | 🟡 | DataStore, xu, skin đã xong / Room vừa (~3–5h) | M6 |
| [ ] | F10 | Leaderboard online | [06-online-and-background](06-online-and-background.md) | F09 | 🟢 | Cao (~6–8h) | M5 |
| [ ] | F11 | Daily Reward + thông báo + backup | [06-online-and-background](06-online-and-background.md) | F09 | 🟢 | Vừa (~3–5h) | M7 |
| [+] | F12 | Audio + xử lý lifecycle (pause/resume) | [07-cross-cutting](07-cross-cutting.md) | F03 | 🟡 | Thấp (~1–1.5h) / Vừa (~2–4h) | (thiếu trong bản gốc) |
| [+] | F13 | Dependency Injection (đang dùng `AppContainer`; Hilt tuỳ chọn) | [07-cross-cutting](07-cross-cutting.md) | – | 🟡 | Vừa (~2–4h) | (thiếu trong bản gốc) |

## 3. Thứ tự đề xuất (theo rủi ro, không theo thứ tự khóa học)

Phần quyết định game có chơi được hay không (F01 → F03) nên làm **trước** các màn hình xung quanh. Nếu demo đã có sẵn phần này, hãy dùng chính nó làm baseline để đánh giá xem F01/F03 cần thay thế hay chỉ cần tái cấu trúc.

```
Giai đoạn A – Lõi game      : F01 → F02 → F03
Giai đoạn B – Kết nối app   : F05 → F06 → F07
Giai đoạn C – Dữ liệu & shop: F09 → F08
Giai đoạn D – Dịch vụ phụ   : F12 → F10 → F11
Tùy chọn                    : F13 (làm sớm nếu cần), F04 (hoãn)
```

Các feature độc lập (F09, F13) có thể làm xen kẽ bất cứ lúc nào.

## 4. Nguyên tắc kiến trúc xuyên suốt

### 4.1. Tách hai tầng state

| Tầng | Chứa gì | Cập nhật | Công cụ |
|---|---|---|---|
| **Engine state** (theo frame) | Vị trí xe, gỗ, camera, gà đang nhảy | 60 lần/giây | Biến thường trong engine, không qua Compose state |
| **App state** (cấp cao) | `Playing/Paused/GameOver`, điểm, coin, skin | Khi có sự kiện | `StateFlow` trong ViewModel |

Engine phát **event** lên ViewModel (`ScoreChanged`, `CoinCollected`, `ChickenDied`). ViewModel không đọc state từng frame của engine. UI Compose không recompose theo từng frame.

### 4.2. Cấu trúc package gợi ý

```
core/       # thuần Kotlin, không import android.*  (unit test ở đây)
render/     # game loop + renderer, nhận snapshot từ core
ui/         # Compose: menu, shop, HUD, navigation
viewmodel/  # GameViewModel
data/       # Room, DataStore, Repository, (Retrofit)
work/       # Workers
```

Nếu demo đã có cấu trúc khác, **không đổi cả cây thư mục một lần**. Di chuyển dần theo từng feature.

### 4.3. Quy tắc áp dụng cho mọi feature

- Không phá chức năng demo đang chạy: mỗi PR vẫn build và chơi được.
- Nếu cần thay thế code cũ, giữ code cũ sau một cờ (feature flag/`BuildConfig`) cho tới khi bản mới ngang bằng.
- Mỗi logic mới trong `core/` phải có unit test.

## 5. Template: Conflict Review

Copy khối này vào mục "Quyết định" của feature khi bắt đầu làm.

```markdown
**Ngày xem xét:** YYYY-MM-DD
**Hiện trạng demo:** (mô tả ngắn phần liên quan trong code hiện tại, kèm đường dẫn file)
**Xung đột phát hiện:** (liệt kê, hoặc "không có")
**Hướng xử lý:** [ ] Giữ nguyên / [ ] Thêm adapter / [ ] Refactor / [ ] Thay thế / [ ] Bỏ feature
**Lý do:**
**Việc cần làm thêm:**
```

## 6. Ghi chú ngoài kỹ thuật

- **Bản quyền:** tên "Crossy Road", logo, chú gà và các skin thuộc về Hipster Whale. Dùng để học thì ổn; nếu phát hành lên Google Play cần đổi tên, tự làm art, tự đặt tên skin.
- **Mục tiêu dự án** (học lộ trình khóa học hay phát hành game) ảnh hưởng tới việc cắt bớt: nếu chỉ học, backend riêng và isometric có thể bỏ.
