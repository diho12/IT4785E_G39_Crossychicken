# Bug Group: `delay` (Input Lag & Frame Drop)

Danh sách các bug gây phản hồi chậm / khựng màn hình trên nhánh `fix/gameview-performance`.

| Slug | Mô tả ngắn | Trạng thái | Test tương ứng |
|---|---|---|---|
| `busy-wait-when-paused` | `GameView.run()` lặp 100% CPU khi `gamePaused = true` và không giới hạn FPS | Fixed (on branch) | [`DelayBugRegressionTest`](../../app/src/androidTest/java/com/example/crossychicken/DelayBugRegressionTest.kt) |
| `surface-lifecycle-race` | `resume()` khởi chạy `GameThread` trước `surfaceCreated()` gây lỗi `Surface` & chia 0 | Fixed (on branch) | [`DelayBugRegressionTest`](../../app/src/androidTest/java/com/example/crossychicken/DelayBugRegressionTest.kt) |
| `per-frame-color-allocations` | Gọi `Color.parseColor()` lặp lại hàng trăm lần mỗi frame trong `draw()` | Fixed (on branch) | [`DelayBugRegressionTest`](../../app/src/androidTest/java/com/example/crossychicken/DelayBugRegressionTest.kt) |
| `touch-action-up-delay` | `onTouchEvent` chỉ xử lý di chuyển tại `ACTION_UP` gây trễ cảm giác bấm giữ | Open | [`GameEngineResponsivenessTest`](../../app/src/test/java/com/example/crossychicken/GameEngineResponsivenessTest.kt) |
