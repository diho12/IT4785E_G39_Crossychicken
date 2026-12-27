# 05 – Persistence (F09)

---

## F09 – Lưu trữ cục bộ (Room + DataStore), coin, skin đã mở

- [~] **Trạng thái:** partial *(điểm cao, âm thanh, xu, gà đã mở và gà đang chọn lưu bằng `DataStore`, có migrate dữ liệu cũ; thiếu Room cho lịch sử ván chơi)*  |  **Conflict:** 🟡  |  **Phụ thuộc:** không
- **Cost nâng cấp:** phần migrate `SharedPreferences` sang `DataStore` đã xong; **Vừa (~3–5 giờ)** nếu thêm Room (`GameRecord`) và màn hình High Scores.

### Mục tiêu

Dữ liệu người chơi tồn tại qua các lần mở app, với một nguồn dữ liệu duy nhất (single source of truth) cho mỗi loại.

### Phân chia dữ liệu

| Dữ liệu | Nơi lưu | Lý do |
|---|---|---|
| Lịch sử ván chơi (điểm, thời gian, coin nhặt được) | **Room** (`GameRecord`) | Có nhiều bản ghi, cần truy vấn/sắp xếp (top điểm) |
| Cài đặt (âm thanh bật/tắt, âm lượng, skin đang chọn) | **Preferences DataStore** | Key-value nhỏ |
| **Tổng coin** | Room hoặc DataStore (chọn một) | Shop, Game Over và Daily Reward cùng đụng tới |
| **Skin đã mở khoá** | Room (bảng `UnlockedSkin`) hoặc DataStore (`Set<String>`) | Cùng lý do ở trên |

> Phần "tổng coin" và "skin đã mở" **thiếu trong kế hoạch gốc**. Cần chốt nơi lưu duy nhất trước khi làm F08 và F11.

### Gợi ý model

```kotlin
@Entity(tableName = "game_record")
data class GameRecord(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val score: Int,
    val coinsCollected: Int,
    val playedAtEpochMs: Long
)

@Dao
interface GameRecordDao {
    @Insert suspend fun insert(record: GameRecord)
    @Query("SELECT * FROM game_record ORDER BY score DESC LIMIT :limit")
    fun topScores(limit: Int): Flow<List<GameRecord>>
    @Query("SELECT MAX(score) FROM game_record")
    fun bestScore(): Flow<Int?>
}
```

### Công việc

- [ ] `AppDatabase`, `GameRecordDao`, migration có version ngay từ đầu.
- [x] `SettingsRepository` (DataStore) trả về `Flow`. *(`SoundSettingsRepository`, `HighScoreRepository`)*
- [x] `PlayerRepository`: coin, skin đã mở, skin đang chọn; thao tác mua là **một giao dịch** (`@Transaction`). *(`CoinRepository`, `ChickenSkinRepository`; một lần `edit` của DataStore)*
- [ ] Ghi `GameRecord` khi ván kết thúc (từ ViewModel, không từ UI).
- [ ] Màn hình High Scores đọc từ `Flow`, tự cập nhật.
- [ ] Test DAO bằng in-memory database; test Repository bằng fake.

### Đối chiếu với app hiện có

- [ ] Demo đang lưu điểm/cài đặt ở đâu (SharedPreferences, file, chưa lưu)? Cần **migrate dữ liệu cũ** để người dùng demo không mất kỷ lục.
- [ ] Đã có Room/DataStore trong `build.gradle` chưa? Phiên bản nào?
- [ ] Đã có `Repository` nào chưa? Có đang trả `LiveData` hay `Flow`?
- [ ] Coin hiện tồn tại dưới dạng nào?
- [ ] App đã được cài trên máy tester/người dùng chưa? Nếu có, mọi thay đổi schema phải có migration.

### Hướng xử lý khi conflict

| Tình huống | Hướng |
|---|---|
| Đang dùng SharedPreferences | Đọc giá trị cũ một lần khi khởi động, ghi sang DataStore/Room, đánh dấu đã migrate. |
| Đã có Room với schema khác | Thêm bảng/cột bằng migration, **không** xoá DB (`fallbackToDestructiveMigration` chỉ dùng khi chắc chắn chưa có dữ liệu thật). |
| Đã dùng `LiveData` | Giữ nguyên chỗ đang chạy, thêm `Flow` cho phần mới, thống nhất dần. |

### Tiêu chí nghiệm thu

- [x] Tắt hẳn app rồi mở lại: kỷ lục, coin, skin, cài đặt đều còn.
- [x] Mua skin lỗi giữa chừng không gây trừ coin mà không mở khoá.
- [ ] Nâng version DB không làm mất dữ liệu (có test migration).
- [x] Dữ liệu từ bản demo cũ (nếu có) được giữ lại.

### Quyết định

**Ngày xem xét:** 2026-12-27
**Hiện trạng demo:** `HighScoreStore` và `SoundManager` tự đọc/ghi `SharedPreferences` (`crossy_chicken`).
**Xung đột phát hiện:** không có; dữ liệu cũ được chuyển bằng `SharedPreferencesMigration`.
**Hướng xử lý:** [ ] Giữ nguyên / [ ] Thêm adapter / [ ] Refactor / [x] Thay thế / [ ] Bỏ feature
**Lý do:** theo bài DataStore của khoá học; `GameViewModel` ghi điểm, `GameView` không còn đụng tới lưu trữ.
**Việc cần làm thêm:** Room (`GameRecord`) nếu làm màn hình High Scores. Tổng xu và gà đã mở được chốt lưu ở DataStore.
