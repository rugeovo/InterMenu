---
title: API
id: api
order: 10
---

# Developer API

InterMenu provides a flexible API that allows developers to extend its functionality, particularly for custom item library integration and placeholder extensions.

## Dependency Setup

Since the plugin has not been published to the Maven Central Repository, you need to import the plugin jar as a local dependency.

```kotlin
// build.gradle.kts
dependencies {
    compileOnly(files("libs/InterMenu.jar"))
}
```

## Core Classes

### 1. Registering a Custom Item Library (ItemBaseProviders)

`github.rugeovo.intermenu.metrics.ItemBaseProviders` is the core singleton that manages all item sources. InterMenu natively supports ItemsAdder, Oraxen, MMOItems, and others. You can also register your own item provider through this API.

#### Method Description

*   **`registerProvider(prefix: String, provider: (String, Player?) -> ItemStack?)`**
    *   Registers a new item provider.
    *   `prefix`: The prefix for item IDs. For example, registering `myplugin` means users reference items in the menu config as `itembase: "myplugin:item_id"`.
    *   `provider`: A lambda function that receives the item ID (with the prefix stripped) and an optional `Player` object, and returns the built `ItemStack`. Returns `null` if retrieval fails.

*   **`setFallbackProvider(provider: (String, Player?) -> ItemStack?)`**
    *   Sets the fallback provider. When the ID in `itembase` does not match any registered prefix (e.g., no colon, or prefix not registered), this provider is called.
    *   Typically used for backward compatibility or handling simple custom IDs.

#### Example Code

Suppose you've developed a plugin called `SuperItems` and want users to reference your items in InterMenu via `super:sword_of_god`.

```kotlin
import github.rugeovo.intermenu.metrics.ItemBaseProviders
import org.bukkit.plugin.java.JavaPlugin

class SuperItemsPlugin : JavaPlugin() {

    override fun onEnable() {
        // Register the provider
        // Prefix: "super"
        ItemBaseProviders.registerProvider("super") { id, player ->
            // The id parameter will be "sword_of_god" (prefix stripped)
            // The player parameter may be null (depends on the calling context)

            // Call your plugin's method to retrieve the item
            val myItem = MyItemManager.getItem(id)

            // Return the Bukkit ItemStack
            return@registerProvider myItem?.toItemStack()
        }

        logger.info("InterMenu item support registered successfully!")
    }
}
```

### 2. Registering Custom Placeholder Methods (PlaceholderMethods)

`github.rugeovo.intermenu.menu.placeholder.PlaceholderMethods` allows registering custom parameterized placeholders similar to `{node:...}`.

#### Method Description

*   **`register(name: String, method: PlaceholderMethod)`**
    *   Registers a new placeholder method.
    *   `name`: The method name (without braces). For example, registering `calc` means users write `{calc:1+1}` in configs.
    *   `method`: An object implementing the `PlaceholderMethod` interface, responsible for processing the incoming arguments and returning a result string.

#### Example Code

```kotlin
import github.rugeovo.intermenu.menu.placeholder.PlaceholderMethod
import github.rugeovo.intermenu.menu.placeholder.PlaceholderMethods

// Define the processing logic
object ReverseMethod : PlaceholderMethod {
    override fun execute(args: String): String? {
        // Reverse the input string
        return args.reversed()
    }
}

// Register in onEnable
PlaceholderMethods.register("reverse", ReverseMethod)
```

**User config in a menu:**

```yaml
title: "Test: {reverse:abc}"  # Displays as "cba"
```
