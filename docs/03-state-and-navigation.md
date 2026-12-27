# 03 – State & Navigation (F05, F06)

---

## F05 – GameViewModel + UiState + Event từ engine (UDF)

- [~] **Trạng thái:** partial *(đã có `GameViewModel` + `StateFlow<GameUiState>` cho `screen`, `soundOn`, `bestScore`, `coins`, `skin`, `ownedSkins`; điểm và Game Over chưa đi qua state)*  |  **Conflict:** 🔴  |  **Phụ thuộc:** F01

### Mục tiêu

Tách logic điều phối ra khỏi UI theo luồng một chiều: UI gửi Event → ViewModel cập nhật State → UI hiển thị.

### Nguyên tắc quan trọng

ViewModel **chỉ giữ state cấp cao**. Không đưa vị trí xe/gỗ/camera từng frame qua `StateFlow`.

```kotlin
data class GameUiState(
    val phase: GamePhase = GamePhase.Ready,   // Ready, Playing, Paused, GameOver
    val score: Int = 0,
    val bestScore: Int = 0,
    val coins: Int = 0,
    val selectedSkinId: String = "default"
)

sealed interface GameUiEvent {
    data object Start : GameUiEvent
    data object Pause : GameUiEvent
    data object Resume : GameUiEvent
    data class Move(val dir: Direction) : GameUiEvent
    data object Restart : GameUiEvent
}
```

Luồng: `GameEvent` (từ engine) → ViewModel map thành cập nhật `GameUiState` → UI collect bằng `collectAsStateWithLifecycle()`.

### Công việc

- [~] `GameViewModel` giữ `StateFlow<GameUiState>` và nhận `GameUiEvent`. *(đã có state; UI gọi thẳng hàm của ViewModel, chưa có `GameUiEvent`)*
- [x] Engine được ViewModel sở hữu (hoặc inject), thoát khi ViewModel bị huỷ.
- [~] Map `GameEvent` → state: `ScoreChanged`, `CoinCollected`, `ChickenDied` → `GameOver`. *(có `onGameOver` → `saveScore` và `onCoinCollected` → `collectCoin`)*
- [ ] Xử lý input: gesture (tap/swipe) → `GameUiEvent.Move`.
- [~] Unit test ViewModel bằng giả lập engine (fake) và `kotlinx-coroutines-test`. *(`GameViewModelTest`, dùng fake repository, chưa có fake engine)*

### Đối chiếu với app hiện có

- [ ] State hiện nằm ở đâu: `remember { mutableStateOf }` trong Composable, hay đã có ViewModel?
- [ ] Nếu đã có ViewModel: state frame-by-frame có đi qua nó không?
- [ ] Gesture hiện được xử lý ở đâu và dùng API nào (`pointerInput`, `detectTapGestures`, `detectDragGestures`)?
- [ ] Xoay màn hình có làm mất tiến trình ván chơi không?
- [ ] Đã có `GameUiState` nào đang được nhiều màn hình dùng chung chưa? (đổi tên/field sẽ ảnh hưởng nhiều nơi)

### Hướng xử lý khi conflict

| Tình huống | Hướng |
|---|---|
| State đang nằm trong Composable | Nâng dần lên ViewModel (state hoisting), bắt đầu từ `score` và `phase`. |
| ViewModel đã có và state theo frame đi qua `StateFlow` | Tách phần frame ra engine, giữ lại `GameUiState` cấp cao; đây là chỗ cần sửa nhiều nhất. |
| Đã có `GameUiState` | Mở rộng field thay vì tạo class mới; thêm field có giá trị mặc định để không vỡ chỗ đang dùng. |

### Tiêu chí nghiệm thu

- [x] Xoay màn hình không làm mất ván chơi (hoặc tự Pause đúng cách, tuỳ quyết định thiết kế). *(app khoá dọc; khi Activity bị tạo lại, ví dụ đổi dark mode, ván chơi được giữ và mở ở Pause)*
- [ ] UI không phụ thuộc trực tiếp vào lớp engine.
- [x] ViewModel test được không cần emulator.

### Quyết định

**Ngày xem xét:** 2026-12-27
**Hiện trạng demo:** `Screen` và `soundOn` nằm trong `MainActivity`; engine do `GameView` tạo nên mất ván khi Activity bị tạo lại.
**Xung đột phát hiện:** `MainActivity` và `GameView` thay đổi nhiều.
**Hướng xử lý:** [ ] Giữ nguyên / [ ] Thêm adapter / [x] Refactor / [ ] Thay thế / [ ] Bỏ feature
**Lý do:** theo kiến trúc ViewModel + UiState của khoá học, giữ nguyên giao diện và cách chơi; state từng frame vẫn ở `GameEngine`.
**Việc cần làm thêm:** điểm và Game Over trong `GameUiState`, `GameUiEvent` (làm cùng `GameOverDialog` của F07).

---

## F06 – Navigation + Adaptive UI

- [ ] **Trạng thái:** chưa làm  |  **Conflict:** 🟡  |  **Phụ thuộc:** F05

### Mục tiêu

Chuyển màn hình bằng Navigation Compose và giao diện dùng được trên điện thoại, tablet, màn hình gập.

### Phạm vi

- Route: `MainMenu → GamePlay → GameOver`, `MainMenu → SkinShop`, `MainMenu → Settings`, `MainMenu → HighScores`.
- Truyền tham số tối thiểu qua route (ví dụ `skinId`); dữ liệu lớn lấy từ Repository, không nhét vào argument.
- `WindowSizeClass` để chỉnh layout: bố trí nút HUD, số cột lưới Skin Shop, menu hai cột trên tablet.
- ViewModel scope theo navigation graph hoặc màn hình (quyết định rõ để không bị mất state khi back).

### Công việc

- [ ] Khai báo `NavHost` và sealed class route (type-safe nếu phiên bản Navigation hỗ trợ).
- [ ] Xử lý back stack: từ GameOver về Menu không quay lại GamePlay cũ.
- [ ] Xử lý nút back khi đang chơi (mở Pause thay vì thoát).
- [ ] Layout adaptive cho Menu, Shop, HUD.

### Đối chiếu với app hiện có

- [ ] Demo đang chuyển màn hình bằng cách nào: `NavHost`, biến `screen` trong `when`, hay nhiều Activity?
- [ ] Đã có deep link/route nào cần giữ không?
- [ ] ViewModel đang gắn với Activity hay màn hình? Chuyển sang scope navigation sẽ ảnh hưởng gì?
- [ ] Phiên bản thư viện Navigation hiện tại là gì (ảnh hưởng cách khai báo route)?

### Hướng xử lý khi conflict

- Nếu demo dùng `when(screen)`: chuyển sang `NavHost` từng màn một, giữ route string trùng tên màn cũ để dễ đối chiếu.
- Nếu nhiều Activity: gộp dần, hoặc giữ Activity chứa game riêng nếu có lý do (ví dụ cần cấu hình cửa sổ riêng).

### Tiêu chí nghiệm thu

- [ ] Tất cả đường đi giữa các màn hình hoạt động, nút back đúng hành vi.
- [ ] Giao diện không vỡ trên tablet và chế độ ngang.
- [ ] Không còn logic điều hướng rải trong các Composable màn hình.

### Quyết định

_(dán template Conflict Review vào đây)_
