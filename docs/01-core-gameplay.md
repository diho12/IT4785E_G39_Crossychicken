# 01 – Core Gameplay (F01, F02)

Phần quyết định game có vui và chạy ổn hay không. Trên bản demo hiện tại, phần lõi gameplay đã được xây dựng sẵn trong `app/src/main/java/com/example/crossychicken/game/` (`GameEngine.kt` và `game/model/`), tách biệt khỏi Compose UI.

---

## F01 – Game core thuần Kotlin

- [+] **Trạng thái:** Improvable *(lõi gameplay đã xong & chạy ổn trong `GameEngine.kt` + `game/model/`, có seed và unit test cho va chạm, nước, xu; có thể nâng cấp thêm)*  |  **Conflict:** 🔴  |  **Phụ thuộc:** không
- **Cost nâng cấp:** **Thấp (~1–2 giờ)** cho fixed timestep và phần test còn thiếu; `Random(seed)` cùng test va chạm/nước/xu đã xong *(tiết kiệm hơn nhiều so với phương án tách `World`/`CollisionDetector`/`ScoreCalculator` tốn ~3–5 giờ)*.

### Mục tiêu

Một tầng logic game độc lập với Android, kiểm thử được bằng JUnit, không cần chạy giao diện.

### Phạm vi

- [x] Mô hình lưới: `Lane` (`GROUND`, `ROAD`, `RIVER`, `EXPRESS`), `Car`, `WoodLog`, vị trí gà theo `playerRow` / `playerX` *(chưa có `ROAD_RAIL` / ray tàu)*.
- [x] Di chuyển gà theo ô: tiến, lùi, trái, phải (`Direction`); chặn khi gặp vật cản (cây trên cỏ).
- [x] Va chạm: `hitByCar()`, đứng trên gỗ `riverKills()`, chết khi rơi nước hoặc tụt sau camera.
- [x] Tính điểm: `bestRow` = hàng xa nhất đạt được (không cộng lại khi lùi rồi tiến lại).
- [~] Điều kiện thua và phát event: `onEvent` phát `GameEvent` (`HOP`, `HIT`, `SPLASH`, `COIN`, `EXPRESS_WARNING`), `deathCause` cho biết lý do chết; chưa có event `ScoreChanged`.

### Công việc (đối chiếu theo hướng demo)

- [x] Định nghĩa model thuần Kotlin (`Lane`, `LaneType`, `Car`, `WoodLog` trong `game/model/` và trạng thái người chơi trong `GameEngine`).
- [x] Xử lý va chạm thuần Kotlin không dùng `android.graphics.Rect` (`hitByCar`, `riverKills`, `isBlocked` trong `GameEngine`).
- [x] Tính điểm `bestRow` = hàng xa nhất đạt được.
- [~] `GameEngine.update(rawDt, visibleRows)` + `onEvent`: đã chạy ổn; cần cân nhắc bổ sung fixed timestep / thêm `ScoreChanged` khi đưa điểm vào ViewModel (F05).
- [~] Unit test: đã có [`GameEngineResponsivenessTest`](../app/src/test/java/com/example/crossychicken/GameEngineResponsivenessTest.kt) (queue input), [`DeathTest`](../app/src/test/java/com/example/crossychicken/game/DeathTest.kt) (xe, nước, tụt sau camera), [`RiverLaneTest`](../app/src/test/java/com/example/crossychicken/game/RiverLaneTest.kt), [`RoadLaneTest`](../app/src/test/java/com/example/crossychicken/game/RoadLaneTest.kt), [`ExpressLaneTest`](../app/src/test/java/com/example/crossychicken/game/ExpressLaneTest.kt), [`CoinTest`](../app/src/test/java/com/example/crossychicken/game/CoinTest.kt), [`ChickenFacingTest`](../app/src/test/java/com/example/crossychicken/game/ChickenFacingTest.kt); **còn thiếu** test không cộng điểm khi lùi, đứng trên gỗ, biên map.

### Giao diện hiện tại của Demo (giữ làm chuẩn core)

```kotlin
enum class Direction { UP, DOWN, LEFT, RIGHT }
enum class GameEvent { HOP, HIT, SPLASH, COIN, EXPRESS_WARNING }
enum class DeathCause { HIT, DROWNED }

class GameEngine(random: Random = Random.Default) {
    fun queueMove(dir: Direction)
    fun requestReset()
    fun update(rawDt: Float, visibleRows: Int)
    var onEvent: ((GameEvent) -> Unit)?
    // State đọc bởi renderer: lanes, cameraRow, playerRow, playerX, facing, bestRow,
    // alive, deathCause, deadTimer, deathAnimationDone
}
```

### Đối chiếu với app hiện có

- [x] Logic di chuyển/va chạm nằm ở `app/src/main/java/com/example/crossychicken/game/GameEngine.kt` (lớp thuần Kotlin, tách khỏi Compose/Activity).
- [x] Vị trí gà (`playerRow`, `playerX`) là biến thường trong `GameEngine`, không dùng `mutableStateOf` hay `StateFlow`.
- [x] Demo dùng tọa độ ô lưới (`cols = 9`, `row: Int`, `x: Float` theo đơn vị ô); `GameView` quy đổi sang pixel qua `cellSize()`.
- [x] Đã có unit test cho input, va chạm, sinh làn và xu.
- [x] Vị trí xe và gỗ **không** đi qua Compose state mỗi frame.

### Hướng xử lý khi conflict

| Tình huống | Hướng |
|---|---|
| Demo đã có lớp `GameEngine` thuần Kotlin dùng tọa độ ô lưới | **Giữ nguyên kiến trúc demo**, không viết lại sang bộ `World`/`CollisionDetector`/`ScoreCalculator` khác; chỉ bổ sung `Random(seed)`, unit test và mở rộng event khi làm F05. |

### Tiêu chí nghiệm thu

- [x] `GameEngine.kt` và `game/model/*` không import `android.*` hoặc `androidx.*`.
- [x] Test chạy bằng `./gradlew testDebugUnitTest` (JVM, không cần emulator).
- [x] Cùng input + seed cho cùng kết quả (deterministic) — truyền `Random(seed)` vào `GameEngine`.

### Quyết định

- **Ngày xem xét:** 2026-12-15
- **Hiện trạng demo:** Logic core đã cài đặt gọn trong [`GameEngine.kt`](../app/src/main/java/com/example/crossychicken/game/GameEngine.kt) và [`game/model/`](../app/src/main/java/com/example/crossychicken/game/model).
- **Xung đột phát hiện:** Docs gốc đề xuất tách riêng `World`, `CollisionDetector`, `ScoreCalculator`, `WorldSnapshot`, trong khi demo gộp gọn vào `GameEngine` dùng tọa độ cell và callback `onEvent`.
- **Hướng xử lý:** `[x] Giữ nguyên` (tiếp tục phát triển trên `GameEngine` của demo, không phá cấu trúc đang chạy).
- **Lý do:** Code hiện tại thuần Kotlin, không phụ thuộc Android SDK, không gây recomposition và đã hoạt động ổn định.
- **Việc cần làm thêm:**
  - Bổ sung unit test cho trôi gỗ, không cộng điểm khi lùi, chặn cây.
  - Khi nối `GameViewModel` (F05), mở rộng thêm event điểm/chết nếu cần.

---

## F02 – Sinh map vô hạn, camera, hazard, độ khó

- [+] **Trạng thái:** Improvable *(sinh/dọn làn vô hạn, camera tự cuộn, gỗ, cây, tăng tốc camera và xu đã chạy ổn, có thể nâng cấp thêm)*  |  **Conflict:** 🟡  |  **Phụ thuộc:** F01
- **Cost nâng cấp:** **Thấp (~1–2 giờ)** để scale tốc độ xe theo `bestRow` ngay trong `GameEngine.kt` *(chi phí thấp hơn đáng kể so với ~4–8 giờ nếu tách `LaneGenerator` + Object Pool + Tàu hỏa + Đại bàng)*.

### Mục tiêu

Các thành phần đặc trưng của thể loại giúp chơi vô hạn, công bằng và có độ khó tăng dần.

### Phạm vi

- [x] **Sinh map theo hàng phía trước**, thu hồi hàng phía sau camera (`ensureLanes`, `lanes.keys.removeAll`); tái lập được bằng `Random(seed)`.
- [x] **Bản đồ:** Meadow, Desert, Snow (`GameMap`); chỉ khác hình ảnh (mặt đất, cây cối, sông và vật nổi như thân cọ, bè sậy, tảng băng), khai báo trong `MapArt.kt`, luật chơi giữ nguyên.
- [ ] **Object pooling** cho xe, gỗ, hiệu ứng (hiện tạo đối tượng mới khi sinh lane).
- [x] **Camera**: tự cuộn `cameraRow` sau bước tiến đầu tiên, bám theo `bestRow - 3` và xử lý thua khi tụt khỏi camera (`playerRow < cameraRow - 0.9f`).
- [~] **Hazard**: đã có gỗ chở gà (`RIVER`), xe (`ROAD`), làn cao tốc có cảnh báo trước (`EXPRESS`), cây cản trên cỏ (`GROUND`); **chưa có** tàu hỏa (cảnh báo trước) và cơ chế đại bàng bắt gà trực quan.
- [~] **Độ khó tăng dần**: đã tăng tốc độ cuộn camera theo `bestRow`; **chưa** tăng tốc độ/mật độ xe hay tỉ lệ sông theo điểm.
- [x] **Coin** xuất hiện ngẫu nhiên trên ô cỏ trống, giữa hai đoạn nguy hiểm: 1 xu mỗi đoạn, thêm 1 xu cho mỗi 50 điểm.

### Công việc

- [x] Sinh làn theo block & đảm bảo đường đi (`nextType`, `createLane`, tránh cây 2 hàng cỏ liên tiếp trong `GameEngine.kt`); hai làn sông cạnh nhau luôn chảy ngược chiều để luôn có lối qua; xe tải và xe bồn chỉ ở làn có 2 xe; khoảng cách giữa các xe là 1, 1.5 hoặc 2 lần mức cơ bản tuỳ làn; làn cao tốc trông như đường thường, luôn nằm ngay sau cỏ, cảnh báo 1 giây (dấu `!` và tiếng rồ ga) rồi xe mới chạy qua.
- [ ] Tách thông số độ khó (`DifficultyConfig`) thay vì hard-code, và scale tốc độ/mật độ xe theo điểm.
- [ ] Pool cho `Car`, `WoodLog`, `Coin` (nếu Profiler cho thấy áp lực GC).
- [ ] Bổ sung cơ chế đại bàng / tàu hỏa (nếu đưa vào phạm vi).
- [~] Test: làn sông luôn gặp nhau (`RiverLaneTest`), gà luôn lọt giữa hai xe (`RoadLaneTest`); chưa có test đường đi cho cả map.

### Đối chiếu với app hiện có

- [x] Demo sinh map vô hạn ngẫu nhiên theo block (`groundMin..groundMax` 1–5 hàng cỏ, `hazardMin..hazardMax` 1–3 hàng đường/sông) và dọn làn đã qua.
- [x] Demo đã có camera cuộn mượt theo `cameraRow` trong `GameEngine.kt`, `GameView` vẽ dựa vào `cameraRow`.
- [x] Đã có đủ làn cỏ (cây), đường (xe), sông (khúc gỗ); có Coin; chưa có ray tàu.
- [x] Các số liệu độ khó hiện hard-code trong `GameEngine.kt` (`groundMin/Max`, `hazardMin/Max`, `speed`, `cameraRow`).

### Hướng xử lý khi conflict

- Giữ cơ chế `lanes` map + `cameraRow` hiện tại của `GameEngine`, chỉ bổ sung config độ khó và các hazard mới khi triển khai tiếp.

### Tiêu chí nghiệm thu

- [ ] Chơi liên tục 5 phút không tăng bộ nhớ liên tục (kiểm tra bằng Android Studio Profiler).
- [~] Không sinh map không thể qua (tránh đặt cây 2 hàng cỏ liên tiếp, sông ngược chiều; đã test từng loại làn trên 50 seed, chưa test cả đường đi).
- [ ] Thay thông số độ khó không cần sửa code logic.

### Quyết định

- **Ngày xem xét:** 2026-12-15
- **Hiện trạng demo:** Sinh map vô hạn, camera tự cuộn và 3 loại làn (`GROUND`, `ROAD`, `RIVER`) đã chạy trong [`GameEngine.kt`](../app/src/main/java/com/example/crossychicken/game/GameEngine.kt).
- **Xung đột phát hiện:** Chưa tách `LaneGenerator`/`DifficultyCurve`/`Pool` riêng .
- **Hướng xử lý:** `[x] Giữ nguyên` (mở rộng dần trên nền `GameEngine` hiện tại).
- **Lý do:** Logic sinh làn và camera đang hoạt động ổn định, không cần tách module quá sớm gây phức tạp.
- **Việc cần làm thêm:**
  - Test tự động rằng cả map luôn có đường đi.
  - Scale tốc độ xe / tỉ lệ làn nguy hiểm theo `bestRow` (và tách sang `DifficultyConfig` nếu cần chỉnh nhanh).
  - Kiểm tra memory trên Profiler.
