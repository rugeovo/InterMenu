package github.rugeovo.intermenu.integration

import org.bukkit.Bukkit

internal fun requireMainThread() {
    check(Bukkit.isPrimaryThread()) { "InterMenu API must be called on the Bukkit main thread" }
}
