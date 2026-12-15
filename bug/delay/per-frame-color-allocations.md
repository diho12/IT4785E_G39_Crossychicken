# Bug: `per-frame-color-allocations`

- **Slug:** `per-frame-color-allocations`
- **Nhóm:** `delay`
- **Trạng thái:** Fixed trên branch `fix/gameview-performance`
- **File liên quan:** `app/src/main/java/com/example/crossychicken/game/GameView.kt` (`draw()`)

## Triệu chứng
- Xuất hiện nhiều đợt GC khi app đang idle hoặc đang chơi trên máy ảo (`Background young concurrent mark compact GC freed 4196KB`), góp phần làm giật frame và trễ thao tác.

## Nguyên nhân gốc
- Trong `GameView.draw(canvas)`, `Color.parseColor("#...")` được gọi lặp lại cho từng ô cỏ (9 cột x ~20 hàng = ~180 lần/frame) cùng với các làn đường, xe, sông, khúc gỗ và cây ở mọi frame.

## Hướng xử lý
- Cache sẵn toàn bộ mã màu (`COLOR_GRASS_LIGHT`, `COLOR_GRASS_DARK`, `COLOR_TRUNK`, `COLOR_FOLIAGE`, `COLOR_ROAD`, `COLOR_CAR`, `COLOR_RIVER`, `COLOR_LOG`, `COLOR_GAME_OVER_DIM`) trong `companion object`.
- Tô nền `COLOR_GRASS_LIGHT` đầu `draw()` để tránh canvas rác khi `lanes` chưa sinh xong.

## Kiểm chứng / Test
- `DelayBugRegressionTest#gameView_drawWithEmptyLanes_doesNotCrash`
