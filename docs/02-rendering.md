# 02 – Rendering (F03, F04)

---

## F03 – Game loop + Renderer

- [+] **Trạng thái:** Improvable *(đã có `GameView` dùng `SurfaceView` + `Canvas` ~60fps, cache màu và fix lag/lifecycle; có thể nâng cấp thêm)*  |  **Conflict:** 🔴  |  **Phụ thuộc:** F01
- **Cost nâng cấp:** **Thấp (~1–2 giờ)** nếu giữ `SurfaceView` hiện có và chỉ thêm fixed timestep accumulator hoặc FPS debug overlay *(rẻ hơn nhiều so với ~5–8 giờ nếu viết lại Compose `Canvas` hoặc làm bộ sprite atlas + animation)*.

### Mục tiêu

Vẽ thế giới game mượt (mục tiêu 60 FPS, chấp nhận 30 FPS trên máy yếu), với HUD Compose đè lên trên.

### Quyết định kỹ thuật cần chốt: chọn cách render

| Phương án | Hợp khi | Đánh đổi |
|---|---|---|
| **Compose `Canvas` + `withFrameNanos`** | Số sprite ít (vài chục), muốn đơn giản, ít code lifecycle | Hiệu năng giới hạn nếu quá nhiều đối tượng; phải cẩn thận để không gây recomposition |
| **`SurfaceView`/`TextureView` trong `AndroidView`** | Đã đo thấy Canvas không đủ, cần render thread riêng | Tự quản render thread, lifecycle surface (bị huỷ khi app vào nền), phức tạp hơn |
| **Engine ngoài (Godot, libGDX)** | Muốn làm game nghiêm túc, nhiều hiệu ứng | Bỏ một phần kiến trúc Compose; cần cân nhắc lại cả dự án |

**Khuyến nghị:** thử `Canvas` + `withFrameNanos` trước, chỉ chuyển sang `SurfaceView` khi profiler cho thấy không đạt. Với cảnh kiểu Crossy Road, `Canvas` thường đủ.

### Phạm vi

- Game loop với fixed timestep cho logic, render dùng nội suy:

```kotlin
val step = 1f / 60f
var acc = 0f

fun onFrame(deltaSec: Float) {
    acc += minOf(deltaSec, 0.25f)       // chặn "spiral of death"
    while (acc >= step) { engine.update(step); acc -= step }
    renderer.draw(engine.snapshot(), alpha = acc / step)
}
```

- Renderer chỉ **đọc** `WorldSnapshot`, không sửa state game.
- Sprite atlas + batching; chọn một độ phân giải thiết kế, scale theo viewport.
- HUD (điểm, nút Pause) là Composable đè lên khung vẽ.
- Pause/resume khi lifecycle thay đổi (xem F12).

### Công việc

- [ ] Khung `GameView` Composable chứa vùng vẽ + HUD overlay.
- [ ] Game loop với fixed timestep, hỗ trợ màn hình 60/90/120 Hz.
- [ ] Renderer: nền, làn, xe, gỗ, gà, coin, camera offset.
- [ ] Sprite atlas, tránh decode bitmap trong vòng vẽ.
- [ ] Đo FPS và frame time (overlay debug bật/tắt được).
- [ ] Không tạo object mới trong `draw()` (tái sử dụng `Paint`, `Rect`, `Matrix`).

### Đối chiếu với app hiện có

- [ ] Demo đang vẽ bằng gì: Composable thường, `Canvas`, `SurfaceView`, hay View?
- [ ] Vị trí các đối tượng có được cập nhật qua `mutableStateOf`/`StateFlow` mỗi frame không? (nguyên nhân phổ biến gây giật)
- [ ] FPS thực tế của demo trên một máy yếu là bao nhiêu? (đo trước khi quyết định đổi)
- [ ] Demo xử lý nhiều kích thước màn hình ra sao (letterbox, scale, hay cố định)?
- [ ] Asset hiện tại ở dạng nào (vector, PNG riêng lẻ, atlas)? Có cần gộp atlas không?

### Hướng xử lý khi conflict

| Tình huống | Hướng |
|---|---|
| Demo đang vẽ bằng Composable thường, mỗi xe là một Composable | Thay bằng một `Canvas` duy nhất; giữ nguyên code cũ sau feature flag đến khi so sánh được FPS. |
| Demo đã dùng `Canvas` và mượt | **Giữ.** Chỉ chuẩn hoá để renderer đọc `WorldSnapshot`. Không chuyển sang `SurfaceView` chỉ vì kế hoạch ban đầu có nhắc tới. |
| Demo dùng `SurfaceView` sẵn | Kiểm tra xử lý surface bị huỷ khi vào nền; giữ nếu ổn. |

### Tiêu chí nghiệm thu

- [ ] ≥ 55 FPS trên thiết bị mục tiêu thông thường, ≥ 30 FPS ổn định trên máy yếu (ghi rõ thiết bị đã test).
- [ ] Không có recomposition liên tục của HUD do vòng lặp game (kiểm tra bằng Layout Inspector).
- [ ] Xoay màn hình/vào nền rồi quay lại không crash, game ở trạng thái Pause.
- [ ] Tốc độ chuyển động không đổi khi đổi tần số quét màn hình.

### Quyết định

_(dán template Conflict Review vào đây)_

---

## F04 – Isometric rendering

- [ ] **Trạng thái:** ⏸️ hoãn  |  **Conflict:** 🔴  |  **Phụ thuộc:** F03

### Vì sao nên hoãn

Crossy Road gốc dùng voxel 3D. Làm giả bằng 2D isometric đòi hỏi:

- **Depth sorting**: vẽ vật thể theo thứ tự trước/sau, rối nhất khi có vật thể di chuyển.
- **Art isometric nhất quán** cho mọi thứ (gà, xe, cây, nước, skin). Khối lượng art tăng nhiều lần nếu không có hoạ sĩ.
- Ảnh hưởng tới hệ toạ độ, va chạm hiển thị, và hit-test.

### Điều kiện để làm

- [ ] F03 đã ổn với góc nhìn top-down/nghiêng.
- [ ] Đã có bộ art isometric hoặc người làm art.
- [ ] Core (F01) tách rõ toạ độ logic khỏi toạ độ vẽ (nhờ vậy isometric chỉ là đổi phép chiếu trong renderer).

### Phương án thay thế rẻ hơn

Góc nghiêng giả 3D bằng sprite top-down có bóng đổ và nhấc nhẹ theo trục Y (kiểu "2.5D" đơn giản), không cần depth sorting phức tạp.

### Đối chiếu với app hiện có

- [ ] Demo đang dùng góc nhìn nào? Nếu đã isometric và chạy được, ghi lại cách xử lý depth để tái sử dụng.

### Quyết định

_(dán template Conflict Review vào đây)_
