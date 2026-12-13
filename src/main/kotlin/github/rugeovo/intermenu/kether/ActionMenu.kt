package github.rugeovo.intermenu.kether

import github.rugeovo.intermenu.menu.ChestMenu
import github.rugeovo.intermenu.menu.CustomMenuHolder
import github.rugeovo.intermenu.menu.MenuConfig
import github.rugeovo.intermenu.platform.onServerThread
import github.rugeovo.intermenu.platform.topInventory
import org.bukkit.entity.Player
import taboolib.library.kether.ParsedAction
import taboolib.module.kether.*
import java.util.concurrent.CompletableFuture

/** menu open <id> [with <key> <expression>]... | close | reopen | title | update [key] | refresh [key] */
class ActionMenu(
    private val property: String,
    private val value: String? = null,
    private val withVars: List<Pair<String, ParsedAction<*>>> = emptyList()
) : ScriptAction<Any?>() {
    override fun run(frame: ScriptFrame): CompletableFuture<Any?> {
        val player = frame.script().sender?.origin as? Player ?: return CompletableFuture.completedFuture(null)
        val session = frame.deepVars()["__chestMenu__"] as? ChestMenu
        if (property == "open") {
            val variables = linkedMapOf<String, Any?>()
            val resolved = withVars.fold(CompletableFuture.completedFuture(Unit)) { previous, (key, action) ->
                previous.thenCompose { frame.run(action) }.thenApply { variables[key] = it }
            }
            return resolved.thenCompose {
                onServerThread {
                    if (session != null && !session.scripts.owns(frame.script())) return@onServerThread false
                    val menu = value?.let { MenuConfig[it] } ?: return@onServerThread false
                    ChestMenu(player, menu).openChestMenu(variables)
                    true
                }
            }
        }
        return onServerThread {
            if (session != null && !session.scripts.owns(frame.script())) return@onServerThread null
            val current = session ?: (player.topInventory().holder as? CustomMenuHolder)?.chestMenu
            when (property) {
                "close" -> current?.requestClose()
                "title" -> return@onServerThread current?.menu?.title
                "reopen" -> if (current != null) {
                    val menu = MenuConfig[current.menu.menuId] ?: return@onServerThread null
                    ChestMenu(player, menu).openChestMenu(current.vars.toMap())
                }
                "update" -> if (value == null) current?.update() else current?.update(value)
                "refresh" -> if (value == null) current?.refresh() else current?.refresh(value)
            }
            null
        }
    }

    companion object {
        @KetherParser(["menu"])
        fun parser() = scriptParser { reader ->
            val property = reader.nextToken()
            when (property) {
                "open" -> {
                    val id = reader.nextToken()
                    val variables = mutableListOf<Pair<String, ParsedAction<*>>>()
                    while (true) {
                        reader.mark()
                        if (!reader.hasNext() || reader.nextToken() != "with") {
                            reader.reset()
                            break
                        }
                        variables += reader.nextToken() to reader.nextParsedAction()
                    }
                    ActionMenu(property, id, variables)
                }
                "update", "refresh" -> {
                    reader.mark()
                    val key = (if (reader.hasNext()) reader.nextToken() else null)
                        ?.takeIf { it.length == 1 && it[0] !in "{}[]" }
                    if (key == null) reader.reset()
                    ActionMenu(property, key)
                }
                else -> ActionMenu(property)
            }
        }
    }
}
