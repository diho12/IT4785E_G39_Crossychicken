# Bug: `surface-lifecycle-race`

- **Slug:** `surface-lifecycle-race`
- **Nhóm:** `delay`
- **Trạng thái:** Fixed trên branch `fix/gameview-performance`
- **File liên quan:**
  - `app/src/main/java/com/example/crossychicken/game/GameView.kt` (`surfaceCreated`, `surfaceDestroyed`, `resume`, `pause`)
  - `app/src/main/java/com/example/crossychicken/MainActivity.kt` (`onResume`)

## Triệu chứng
- Khi khởi động hoặc ẩn/hiện Activity, logcat báo ngoại lệ:
  - `E/SurfaceHolder: Exception locking surface: java.lang.IllegalStateException: Surface has already been released. at GameView.run(GameView.kt:82)`
- Lúc `width == 0`, `cellSize()` trả về `0f` khiến phép chia `height / cellSize()` ra `NaN`.

## Nguyên nhân gốc
- `MainActivity.onResume()` gọi `gameView.resume()` trước khi `SurfaceHolder.Callback.surfaceCreated()` được gọi.
- `GameView.resume()` không kiểm tra trạng thái `Surface` đã sẵn sàng hay chưa, dẫn đến `GameThread` chạy và gọi `holder.lockCanvas()` lên `Surface` chưa tạo hoặc đã bị hủy.

## Hướng xử lý
- Theo dõi cờ `surfaceReady` qua `surfaceCreated()` / `surfaceDestroyed()`.
- Chỉ khởi chạy `GameThread` khi `surfaceReady == true`.
- Kiểm tra `surfaceReady && holder.surface.isValid && width > 0 && height > 0` trước khi `lockCanvas()`, và ngắt ngủ bằng `interrupt()` khi `pause()`.

## Kiểm chứng / Test
- `DelayBugRegressionTest#gameView_resumeBeforeSurfaceCreated_doesNotStartPrematurelyOrCrash`
- `DelayBugRegressionTest#gameView_drawWithEmptyLanes_doesNotCrash`
