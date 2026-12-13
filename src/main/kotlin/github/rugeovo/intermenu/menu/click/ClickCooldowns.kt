package github.rugeovo.intermenu.menu.click

/** 冷却在单个会话内按图标共享。单调时钟不受系统时间调整影响。 */
internal class ClickCooldowns(private val nowMillis: () -> Long = { System.nanoTime() / 1_000_000 }) {
    private val lastClick = mutableMapOf<Char, Long>()

    fun tryClick(key: Char, durationMillis: Long): Double? {
        if (durationMillis <= 0) return null
        val now = nowMillis()
        lastClick[key]?.let { last ->
            val remaining = durationMillis - (now - last)
            if (remaining > 0) return kotlin.math.ceil(remaining / 100.0) / 10.0
        }
        lastClick[key] = now
        return null
    }
}
