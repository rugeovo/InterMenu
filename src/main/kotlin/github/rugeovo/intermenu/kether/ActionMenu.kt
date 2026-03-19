package github.rugeovo.intermenu.kether

import github.rugeovo.intermenu.menu.ChestMenu
import github.rugeovo.intermenu.menu.CustomMenuHolder
import github.rugeovo.intermenu.menu.MenuConfig
import org.bukkit.entity.Player
import taboolib.common.platform.function.submit
import taboolib.library.kether.ParsedAction
import taboolib.module.kether.*
import java.util.concurrent.CompletableFuture

/**
 * Kether 动作：menu <property> [value]
 *
 * 使用示例：
 * ```kether
 * # 获取菜单标题
 * tell menu title
 *
 * # 关闭菜单
 * menu close
 *
 * # 打开指定 ID 的菜单
 * menu open example_menu
 *
 * # 打开菜单并预设变量（with 支持重复使用，值支持任意 kether 表达式）
 * menu open shop with category "weapon"
 * menu open shop with category "weapon" with page 1
 * menu open preview with target (menu-get selected)
 *
 * # 更新单个图标
 * menu update a
 *
 * # 更新所有图标
 * menu update
 *
 * # 刷新单个图标（重新评估条件）
 * menu refresh a
 *
 * # 刷新所有图标
 * menu refresh
 *
 * # 传入本菜单的所有变量重新打开菜单
 * # 常常用在 menu-input 之后
 * menu reopen
 * ```
 */
class ActionMenu(
    val property: String,
    val value: String? = null,
    val withVars: List<Pair<String, ParsedAction<*>>> = emptyList()
) : ScriptAction<Any?>() {

    @Suppress("UNCHECKED_CAST")
    override fun run(frame: ScriptFrame): CompletableFuture<Any?> {
        return try {
            val player = frame.script().sender?.castSafely<Player>()
                ?: return CompletableFuture.completedFuture(null)

            when (property) {
                "open" -> {
                    var futureMap: CompletableFuture<MutableMap<String, Any?>> =
                        CompletableFuture.completedFuture(mutableMapOf())
                    for ((key, action) in withVars) {
                        futureMap = futureMap.thenCompose { map ->
                            frame.run(action).thenApply { v ->
                                map[key] = v; map
                            }
                        }
                    }
                    futureMap.thenApply { resolved -> handleOpen(player, resolved) as Any? }
                }
                "close" -> CompletableFuture.completedFuture(handleClose(player))
                "reopen" -> {
                    val chestMenu = frame.deepVars()["__chestMenu__"] as? ChestMenu
                        ?: return CompletableFuture.completedFuture(null)
                    val currentVars = chestMenu.vars.toMap()
                    submit { ChestMenu(player, chestMenu.menu).openChestMenu(currentVars) }
                    CompletableFuture.completedFuture(null)
                }
                "update", "refresh" -> CompletableFuture.completedFuture(handleMenuOperation(player))
                else -> CompletableFuture.completedFuture(handleQuery(player))
            }
        } catch (e: Exception) {
            CompletableFuture.failedFuture(e)
        }
    }

    private fun handleOpen(player: Player, initialVars: Map<String, Any?> = emptyMap()): Boolean {
        val menuId = value ?: return false
        val menuData = MenuConfig.menuConfig[menuId] ?: return false

        ChestMenu(player, menuData).openChestMenu(initialVars)
        return true
    }

    private fun handleClose(player: Player): Any? {
        player.closeInventory()
        return null
    }

    private fun handleMenuOperation(player: Player): Any? {
        val chestMenu = getChestMenu(player) ?: return null

        when (property) {
            "update" -> value?.let { chestMenu.update(it) }   // value 为 null 时更新所有图标
            "refresh" -> value?.let { chestMenu.refresh(it) } // value 为 null 时刷新所有图标
        }
        return null
    }

    private fun handleQuery(player: Player): Any? {
        val chestMenu = getChestMenu(player) ?: return null

        return when (property) {
            "title" -> chestMenu.menu.title
            else -> null
        }
    }

    private fun getChestMenu(player: Player): ChestMenu? {
        val inventory = player.openInventory.topInventory
        val holder = inventory.holder as? CustomMenuHolder
        return holder?.chestMenu
    }

    companion object {

        @KetherParser(["menu"])
        fun parser() = scriptParser {
            val property = it.nextToken()

            if (property == "open") {
                val menuId = it.nextToken()
                val vars = mutableListOf<Pair<String, ParsedAction<*>>>()
                while (true) {
                    try {
                        it.mark()
                        if (it.nextToken() == "with") {
                            val key = it.nextToken()
                            val action = it.nextParsedAction()
                            vars.add(key to action)
                        } else {
                            it.reset()
                            break
                        }
                    } catch (e: Exception) {
                        it.reset()
                        break
                    }
                }
                ActionMenu(property, menuId, vars)
            } else if (property == "update" || property == "refresh") {
                // 图标 ID 是单字符（如 "a", "N"），通过长度判断是否是 icon ID 而非下一个 Kether action
                val iconId = try {
                    it.mark()
                    val token = it.nextToken()
                    if (token.length == 1 && token[0].isLetter()) {
                        token
                    } else {
                        it.reset()
                        null
                    }
                } catch (e: Exception) {
                    null
                }
                ActionMenu(property, iconId)
            } else {
                ActionMenu(property)
            }
        }
    }
}
