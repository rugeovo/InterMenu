---
title: API
id: api
order: 10
---

# Developer API

InterMenu provides a flexible API so developers can extend its features, especially for custom item library integration and placeholder extensions.

## Dependency

The plugin is not published to Maven Central, so you need to add the plugin jar as a local dependency.

```kotlin
// build.gradle.kts
dependencies {
    compileOnly(files("libs/InterMenu.jar"))
}
```

## Core classes

### 1. Register custom item libraries (ItemBaseProviders)

`github.rugeovo.intermenu.metrics.ItemBaseProviders` is the core singleton that manages all item sources. InterMenu natively supports ItemsAdder, Oraxen, MMOItems, etc. You can use this API to register your own item provider.

#### Method details

*   **`registerProvider(prefix: String, provider: (String, Player?) -> ItemStack?)`**
    *   Register a new item provider.
    *   `prefix`: the item ID prefix. For example, if you register `myplugin`, then the menu config uses `itembase: "myplugin:item_id"`.
    *   `provider`: a lambda that takes the item ID (without prefix) and an optional Player, and returns an `ItemStack`. Return `null` if not found.

*   **`setFallbackProvider(provider: (String, Player?) -> ItemStack?)`**
    *   Set the fallback provider. If `itembase` has no matching prefix (e.g., no colon or unknown prefix), this provider is used.
    *   Usually for legacy IDs or simple custom formats.

#### Example code

Suppose you have a plugin named `SuperItems` and want users to reference items in InterMenu as `super:sword_of_god`.

```kotlin
import github.rugeovo.intermenu.metrics.ItemBaseProviders
import org.bukkit.plugin.java.JavaPlugin

class SuperItemsPlugin : JavaPlugin() {

    override fun onEnable() {
        // Register provider
        // Prefix: "super"
        ItemBaseProviders.registerProvider("super") { id, player ->
            // id will be "sword_of_god" (prefix removed)
            // player may be null (depends on context)
            
            // Call your plugin logic to build the item
            val myItem = MyItemManager.getItem(id) 
            
            // Return Bukkit ItemStack
            return@registerProvider myItem?.toItemStack()
        }
        
        logger.info("InterMenu item support registered successfully!")
    }
}
```

### 2. Register custom placeholder methods (PlaceholderMethods)

`github.rugeovo.intermenu.menu.PlaceholderMethods` lets you register custom placeholders like `{node:...}`.

#### Method details

*   **`register(name: String, method: PlaceholderMethod)`**
    *   Register a new placeholder method.
    *   `name`: method name (without braces). Example: `calc` -> `{calc:1+1}`.
    *   `method`: an object implementing `PlaceholderMethod` that processes the input and returns a string.

#### Example code

```kotlin
import github.rugeovo.intermenu.menu.PlaceholderMethod
import github.rugeovo.intermenu.menu.PlaceholderMethods

// Define logic
object ReverseMethod : PlaceholderMethod {
    override fun execute(args: String): String? {
        // Reverse the input string
        return args.reversed()
    }
}

// Register in onEnable
PlaceholderMethods.register("reverse", ReverseMethod)
```

**User configuration example:**

```yaml
title: "Test: {reverse:abc}"  # Result: "cba"
```
