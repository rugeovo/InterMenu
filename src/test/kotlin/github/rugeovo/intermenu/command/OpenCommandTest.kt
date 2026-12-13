package github.rugeovo.intermenu.command

import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import taboolib.common.platform.ProxyCommandSender
import taboolib.common.platform.command.component.CommandBase

/** 使用 TabooLib 的真实命令树，在无服务端环境分发命令。 */
class OpenCommandTest {
    private class Sender(var allowed: Boolean = true, val extra: MutableSet<String> = mutableSetOf(OTHERS_PERMISSION, ARGUMENTS_PERMISSION)) : ProxyCommandSender {
        override val origin: Any = this
        override val name = "test"
        override var isOp = false
        val messages = mutableListOf<String>()
        override fun isOnline() = true
        override fun sendMessage(message: String) { messages.add(message) }
        override fun performCommand(command: String) = false
        override fun hasPermission(permission: String) = allowed && (permission == OPEN_PERMISSION || permission in extra)
    }

    private val sender = Sender()
    private val calls = mutableListOf<Pair<String, OpenArguments>>()
    private val command = CommandBase().apply {
        val body = openCommand({ listOf("shop") }, { listOf("Alex") }) { _, id, args -> calls += id to args }
        literal("open", permission = OPEN_PERMISSION, literal = body.func)
        incorrectCommand { _, _, _, _ -> }
    }

    @Test
    fun `dispatches optional target and all remaining with pairs`() {
        assertTrue(command.dispatch(sender, arrayOf("open", "shop")))
        assertTrue(command.dispatch(sender, "open shop with page 2".split(" ").toTypedArray()))
        assertTrue(command.dispatch(sender, "open shop Alex with page 3 with category food".split(" ").toTypedArray()))
        assertEquals(listOf(
            "shop" to OpenArguments(null, emptyMap()),
            "shop" to OpenArguments(null, mapOf("page" to "2")),
            "shop" to OpenArguments("Alex", mapOf("page" to "3", "category" to "food"))
        ), calls)
    }

    @Test
    fun `target and variables require independent grants`() {
        sender.extra.clear()
        fun dispatch(tail: String) = command.dispatch(sender, "open shop $tail".split(" ").toTypedArray())
        dispatch("Alex")
        dispatch("with page 1")
        assertTrue(calls.isEmpty())
        dispatch("test")
        assertEquals(1, calls.size)
        sender.extra.add(OTHERS_PERMISSION)
        dispatch("Alex with page 2")
        assertEquals(1, calls.size)
        dispatch("Alex")
        assertEquals(2, calls.size)
        sender.extra.clear()
        sender.extra.add(ARGUMENTS_PERMISSION)
        dispatch("Alex with page 3")
        assertEquals(2, calls.size)
        dispatch("with page 3")
        assertEquals(3, calls.size)
    }

    @Test
    fun `permission checks also apply to with arguments`() {
        sender.allowed = false
        assertFalse(command.dispatch(sender, arrayOf("open", "shop", "with", "page", "2")))
        assertTrue(calls.isEmpty())
    }

    @Test
    fun `unknown menus and incomplete variables cannot open a session`() {
        assertFalse(command.dispatch(sender, arrayOf("open", "unknown")))
        command.dispatch(sender, arrayOf("open", "shop", "with", "page"))
        assertEquals(listOf(OPEN_USAGE), sender.messages)
        assertTrue(calls.isEmpty())
    }
}
