# 01 – Core Gameplay (F01, F02)

Phần quyết định game có vui và chạy ổn hay không. Đây là nơi dễ conflict nhất với demo, vì demo nhiều khả năng đã có logic game viết sẵn (có thể nằm ngay trong Composable).

---

## F01 – Game core thuần Kotlin

- [ ] **Trạng thái:** chưa làm  |  **Conflict:** 🔴  |  **Phụ thuộc:** không

### Mục tiêu

Một tầng logic game độc lập với Android, kiểm thử được bằng JUnit, không cần chạy giao diện.

### Phạm vi

- Mô hình lưới: `Lane` (đường, cỏ, sông, ray tàu), `Cell`, vị trí gà theo hàng/cột.
- Di chuyển gà theo ô: tiến, lùi, trái, phải; chặn khi gặp vật cản (cây, đá).
- Va chạm: AABB/hình tròn giữa gà và xe; kiểm tra gà đứng trên gỗ/rùa; chết khi rơi nước.
- Tính điểm: cộng khi gà đạt hàng xa nhất mới (không cộng khi lùi rồi tiến lại).
- Điều kiện thua và phát event.

### Công việc

- [ ] Định nghĩa data model `World`, `Lane`, `Obstacle`, `Chicken`.
- [ ] `CollisionDetector` (thuần, không dùng `android.graphics.Rect`).
- [ ] `ScoreCalculator` (điểm = hàng xa nhất đạt được).
- [ ] `GameEngine.update(dt)` chạy theo fixed timestep và trả về danh sách `GameEvent`.
- [ ] Unit test: va chạm biên, cộng điểm khi lùi, chết dưới nước, đứng trên gỗ.

### Giao diện công khai (gợi ý)

```kotlin
sealed interface GameEvent {
    data class ScoreChanged(val score: Int) : GameEvent
    data class CoinCollected(val total: Int) : GameEvent
    data class ChickenDied(val cause: DeathCause) : GameEvent
}

interface GameEngine {
    fun handle(action: PlayerAction)          // Move(UP/DOWN/LEFT/RIGHT)
    fun update(dtSeconds: Float): List<GameEvent>
    fun snapshot(): WorldSnapshot             // chỉ đọc, dùng cho renderer
}
```

### Đối chiếu với app hiện có

- [ ] Logic di chuyển/va chạm hiện nằm ở đâu? (Composable, ViewModel, hay lớp riêng)
- [ ] Vị trí gà đang là `mutableStateOf` trong Composable hay biến thường?
- [ ] Demo dùng toạ độ pixel hay toạ độ ô lưới?
- [ ] Đã có unit test nào cho logic game chưa?
- [ ] Demo có đang cập nhật vị trí xe qua Compose state mỗi frame không? (nếu có, đây là điểm cần thay)

### Hướng xử lý khi conflict

| Tình huống | Hướng |
|---|---|
| Logic đang trộn trong Composable | Trích dần sang `core/`, để Composable chỉ gọi `engine.handle()`. Làm từng hàm một, có test bảo vệ. |
| Demo dùng toạ độ pixel | Thêm lớp chuyển đổi ô lưới ↔ pixel ở renderer, core dùng ô lưới. |
| Demo đã có lớp tương đương tốt | Giữ, chỉ bổ sung unit test và event; đánh dấu F01 xong một phần. |

### Tiêu chí nghiệm thu

- [ ] `core/` không import `android.*` hoặc `androidx.*`.
- [ ] Test chạy bằng `./gradlew test` (JVM, không cần emulator).
- [ ] Cùng input + seed cho cùng kết quả (deterministic).

### Quyết định

_(dán template Conflict Review vào đây)_

---

## F02 – Sinh map vô hạn, camera, hazard, độ khó

- [ ] **Trạng thái:** chưa làm  |  **Conflict:** 🟡  |  **Phụ thuộc:** F01

### Mục tiêu

Các thành phần đặc trưng của thể loại mà bản kế hoạch ban đầu chưa có.

### Phạm vi

- **Sinh map theo hàng phía trước**, thu hồi hàng phía sau camera. Dùng `Random(seed)` để tái lập khi debug.
- **Object pooling** cho xe, gỗ, hiệu ứng để tránh GC giật.
- **Camera**: đi theo hàng xa nhất của gà, có giới hạn lùi.
- **Hazard**: gỗ/rùa chở gà; tàu hỏa (có tín hiệu cảnh báo trước); đại bàng bắt gà nếu đứng yên quá lâu hoặc bị camera bỏ lại.
- **Độ khó tăng dần**: tốc độ, mật độ xe, tỉ lệ làn sông theo điểm.
- **Coin** xuất hiện ngẫu nhiên trên map.

### Công việc

- [ ] `LaneGenerator` (rule: không quá N làn sông liên tiếp, luôn có đường đi được).
- [ ] `DifficultyCurve` đọc thông số từ config (JSON/Kotlin object), không hard-code trong logic.
- [ ] Pool cho `Vehicle`, `Log`, `Coin`.
- [ ] `Camera` và cơ chế đại bàng.
- [ ] Test: map sinh ra luôn có đường đi; cùng seed cho cùng map.

### Đối chiếu với app hiện có

- [ ] Demo dùng map cố định hay sinh ngẫu nhiên?
- [ ] Demo đã có camera/cuộn màn hình chưa? Cuộn bằng cách nào?
- [ ] Đã có làn sông/gỗ chưa, hay mới có đường xe?
- [ ] Các số liệu độ khó đang hard-code ở đâu?

### Hướng xử lý khi conflict

- Nếu demo dùng map cố định: giữ lại làm "level thử" và thêm `LaneGenerator` song song; chuyển dần khi ổn.
- Nếu đã có camera riêng: chỉ cần chuẩn hoá để camera đọc từ `WorldSnapshot`.

### Tiêu chí nghiệm thu

- [ ] Chơi liên tục 5 phút không tăng bộ nhớ liên tục (kiểm tra bằng Android Studio Profiler).
- [ ] Không có lúc nào sinh ra map không thể qua.
- [ ] Thay thông số độ khó không cần sửa code logic.

### Quyết định

_(dán template Conflict Review vào đây)_
