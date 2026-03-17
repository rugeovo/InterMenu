package github.rugeovo.intermenu.menu.placeholder.method

import github.rugeovo.intermenu.menu.ChestMenu
import github.rugeovo.intermenu.menu.placeholder.PlaceholderContext
import github.rugeovo.intermenu.menu.placeholder.PlaceholderMethod
import taboolib.common.platform.function.adaptCommandSender
import taboolib.module.kether.KetherShell
import taboolib.module.kether.ScriptOptions

/**
 * Kether 占位符方法
 *
 * 执行一段 Kether 脚本并将返回值转为字符串插入占位符位置。
 *
 * 用法：{kether:script}
 * 示例：
 *   {kether:tell 111}
 *   {kether:data player get score}
 *   {kether:addition 1 and 1}
 *
 * 可使用位置与 {node:} 一致：
 *   - icons.X.display.* (name、lore、material 等)
 *   - icons.X.sub-icons.*.condition
 *   - icons.X.actions.*
 */
object KetherMethod : PlaceholderMethod {

    override fun execute(args: String): String? {
        if (args.isBlank()) return null
        val player = PlaceholderContext.getPlayer() ?: return null

        return try {
            val chestMenu = PlaceholderContext.getMenuInstance() as? ChestMenu
            KetherShell.eval(
                args,
                options = ScriptOptions(
                    sender = adaptCommandSender(player),
                    context = {
                        chestMenu?.let { set("__chestMenu__", it) }
                    }
                )
            ).join()?.toString()
        } catch (e: Exception) {
            null
        }
    }
}
