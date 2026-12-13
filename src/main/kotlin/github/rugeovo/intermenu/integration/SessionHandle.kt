package github.rugeovo.intermenu.integration

import github.rugeovo.intermenu.api.MenuSession
import github.rugeovo.intermenu.menu.ChestMenu
import github.rugeovo.intermenu.menu.CustomMenuHolder
import github.rugeovo.intermenu.menu.session.MenuSessions
import github.rugeovo.intermenu.platform.topInventory
import java.lang.ref.WeakReference
import java.util.Collections
import java.util.Optional
import java.util.UUID

/** 句柄只绑定创建它的那次打开，外部长期缓存也不会持有玩家和库存。 */
internal class SessionHandle(session: ChestMenu) : MenuSession {
    private val reference = WeakReference(session)
    private val playerId = session.player.uniqueId
    private val menuId = session.menu.menuId

    override fun getPlayerId(): UUID = playerId
    override fun getMenuId(): String = menuId
    override fun isActive() = current() != null

    private fun current(): ChestMenu? {
        requireMainThread()
        val session = reference.get() ?: return null
        if (!MenuSessions.running || session.inventory == null || !session.player.isOnline) return null
        val holder = session.player.topInventory().holder as? CustomMenuHolder
        return session.takeIf { holder?.chestMenu === it }
    }

    override fun getVariables(): Map<String, Any> =
        current()?.let { Collections.unmodifiableMap(LinkedHashMap(it.vars)) }.orEmpty()

    override fun getVariable(key: String): Optional<Any> = Optional.ofNullable(current()?.vars?.get(key))

    override fun setVariable(key: String, value: Any?): Boolean {
        val session = current() ?: return false
        session.setVariable(key, value)
        return true
    }

    override fun refresh() = draw(true)
    override fun refresh(slot: Int) = draw(true, slot = slot)
    override fun refresh(icon: Char) = draw(true, icon = icon)
    override fun update() = draw(false)
    override fun update(slot: Int) = draw(false, slot = slot)
    override fun update(icon: Char) = draw(false, icon = icon)

    private fun draw(refresh: Boolean, slot: Int? = null, icon: Char? = null): Boolean {
        val session = current() ?: return false
        val definition = session.menu.definition
        if (slot != null && definition.keyAt(slot) !in definition.icons) return false
        if (icon != null && (icon !in definition.icons || icon !in definition.slotsByKey)) return false
        when {
            slot != null -> if (refresh) session.refresh(slot) else session.update(slot)
            icon != null -> if (refresh) session.refresh(icon.toString()) else session.update(icon.toString())
            refresh -> session.refresh()
            else -> session.update()
        }
        return true
    }

    override fun close(): Boolean {
        val session = current() ?: return false
        session.requestClose()
        return true
    }
}
