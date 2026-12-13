package github.rugeovo.intermenu.menu.session

import taboolib.common.platform.function.submit

/** 主线程上的库存事件边界。外部 API 及脚本在回调里请求的切换统一延至下一 tick。 */
internal object WindowTransitions {
    private var depth = 0
    var closing = false
        private set

    fun event(close: Boolean = false, block: () -> Unit) {
        val before = closing
        closing = closing || close
        depth++
        try {
            block()
        } finally {
            depth--
            closing = before
        }
    }

    fun dispatch(block: () -> Unit) {
        if (depth == 0) block() else submit(delay = 1) { block() }
    }
}
