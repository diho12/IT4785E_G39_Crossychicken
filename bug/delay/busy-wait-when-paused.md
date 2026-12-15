# Bug: `busy-wait-when-paused`

- **Slug:** `busy-wait-when-paused`
- **Nhóm:** `delay`
- **Trạng thái:** Fixed trên branch `fix/gameview-performance`
- **File liên quan:** `app/src/main/java/com/example/crossychicken/game/GameView.kt` (`run()`)

## Triệu chứng
- Mở app lên màn hình Start bấm **Play** hoặc **Sound** bị khựng ~2.7 giây mới phản hồi.
- Logcat ghi nhận:
  - `I/Choreographer: Skipped 141 frames! The application may be doing too much work on its main thread.`
  - `I/HWUI: Davey! duration=2668ms`

## Nguyên nhân gốc
1. `if (gamePaused) Thread.sleep(33)` được đặt **bên ngoài** vòng lặp `while (running)`, nên sau 33ms đầu tiên thread game quay liên tục không nghỉ dù `gamePaused == true`.
2. Khi đang chạy (`gamePaused == false`), vòng lặp cũng không giới hạn nhịp (~60fps), dẫn đến spam `holder.lockCanvas()` / `unlockCanvasAndPost()` chiếm CPU/GPU và làm nghẽn hàng đợi buffer của `SurfaceView`.

## Hướng xử lý
- Khi `gamePaused == true`, chỉ vẽ 1 frame nền khi cần rồi `Thread.sleep(33)` trong từng vòng lặp.
- Khi `gamePaused == false`, căn nhịp `16ms/frame` (~60fps) bằng `Thread.sleep(16L - elapsedMs)`.

## Kiểm chứng / Test
- `DelayBugRegressionTest#startScreen_buttonsAndPauseTransition_respondPromptly`
