package github.rugeovo.intermenu.integration

import github.rugeovo.intermenu.api.extension.Registration
import org.bukkit.plugin.Plugin
import java.util.IdentityHashMap
import java.util.logging.Level

/** 仅追踪通过公共 API 注册的扩展。注销动作先从集合中移除，允许回调重入。 */
internal class ExtensionRegistry {
    private val owners = IdentityHashMap<Plugin, MutableSet<Registration>>()

    fun register(owner: Plugin, key: String, install: () -> (() -> Unit)): Registration {
        require(owner.isEnabled) { "Plugin is disabled: ${owner.name}" }
        val remove = install()
        if (!owner.isEnabled) {
            remove()
            error("Plugin was disabled during registration: ${owner.name}")
        }
        val handle = object : Registration {
            override fun getKey() = key

            override fun close() {
                requireMainThread()
                val entries = owners[owner] ?: return
                if (!entries.remove(this)) return
                if (entries.isEmpty()) owners.remove(owner)
                remove()
            }
        }
        owners.getOrPut(owner) { linkedSetOf() }.add(handle)
        return handle
    }

    fun release(owner: Plugin) {
        owners[owner]?.toList()?.asReversed()?.forEach {
            try {
                it.close()
            } catch (error: Exception) {
                owner.logger.log(Level.WARNING, "InterMenu: failed to release ${it.key}", error)
            }
        }
    }

    fun clear() = owners.keys.toList().forEach(::release)
}
