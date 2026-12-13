package github.rugeovo.intermenu.menu.click

/**
 * 按住 Shift 滑动物品时，客户端可能每 tick 重发一次 QUICK_MOVE。
 * 图标被锁定后不会移走，因此同一位置可能持续收到请求。每个窗口独立记录。
 */
internal class ShiftClickSequence(private val nowNanos: () -> Long = System::nanoTime) {
    private var previousSlot: Int? = null
    private var previousTime = 0L

    fun isRepeat(shiftLeftIcon: Int?, gapMillis: Long): Boolean {
        if (shiftLeftIcon == null || gapMillis <= 0) {
            previousSlot = null
            return false
        }
        val now = nowNanos()
        val repeat = previousSlot == shiftLeftIcon && (now - previousTime) / 1_000_000 < gapMillis
        // 每个请求都续接序列，避免长按时每隔一个固定冷却周期再执行一次。
        previousSlot = shiftLeftIcon
        previousTime = now
        return repeat
    }
}
