# Bug: `touch-action-up-delay`

- **Slug:** `touch-action-up-delay`
- **Nhóm:** `delay`
- **Trạng thái:** Open (chưa sửa code, chỉ ghi nhận)
- **File liên quan:** `app/src/main/java/com/example/crossychicken/game/GameView.kt` (`onTouchEvent()`)

## Triệu chứng
- Khi đang chơi, nếu người chơi chạm hơi lâu một chút (hoặc click chuột chậm trên máy ảo) rồi mới nhả tay, nhân vật chỉ nhảy sau khi nhả (`ACTION_UP`), tạo cảm giác trễ đầu vào.

## Nguyên nhân gốc
- `onTouchEvent` hiện chờ tới `MotionEvent.ACTION_UP` mới phân biệt tap vs swipe và gọi `engine.queueMove(...)`.

## Hướng xử lý đề xuất (khi được lệnh sửa)
- Kích hoạt di chuyển ngay khi khoảng vuốt vượt ngưỡng trong `ACTION_MOVE` (có flag `movedThisGesture`), và chỉ xử lý tap tại `ACTION_UP` nếu chưa kích hoạt swipe trong lần chạm đó.
- Đồng thời đảm bảo `GameEngine.queueMove()` được xử lý ngay ở tick kế tiếp.

## Kiểm chứng / Test
- `GameEngineResponsivenessTest#queueMove_processesMoveOnImmediateNextUpdate`
- `GameEngineResponsivenessTest#queueMove_preservesDirectionOrderInSingleTick`
