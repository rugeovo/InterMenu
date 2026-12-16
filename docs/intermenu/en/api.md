---
title: API
id: api
order: 10
---

# InterMenu API v1

Java and Kotlin plugins use the same Bukkit service. The supported contract lives in `github.rugeovo.intermenu.api` and its subpackages. The API major version is independent of the plugin version. For a production example, [BiliOneKeyReward](bilionekeyreward/en/menu-config.md) registers and updates its QR sign-in window via API v1 (see [Plugin Integrations](integrations.md)).

Every open checks the target player's menu permission. Click callbacks apply only to the top inventory. A window change requested inside an event may run on the next tick. Use the returned future without blocking the server thread.

## Dependencies

Build the SDK with `./gradlew apiJar`. Copy `build/api/InterMenu-1.0-SNAPSHOT-api.jar` to the consumer project's `libs/` directory and add it alongside Bukkit.

```kotlin
dependencies {
    compileOnly(files("libs/InterMenu-1.0-SNAPSHOT-api.jar"))
}
```

Declare the load order in the consumer's `plugin.yml`.

```yaml
depend: [InterMenu]
```

Install the runtime plugin from `build/libs/` and the consumer plugin on the server. InterMenu supplies the API classes at runtime. Do not install the API JAR on the server or bundle its classes in a consumer. Duplicate classes can prevent service discovery. For optional integration use `softdepend: [InterMenu]` and load the API adapter class only after checking that InterMenu is enabled.

## Finding the service and opening a menu

Get the service in or after `onEnable`. Run service, session and registration operations on the Bukkit main thread. Use the Bukkit scheduler to return from asynchronous work. The calling plugin controls access permissions.

```java
import github.rugeovo.intermenu.api.InterMenuAPI;
import java.util.Collections;

InterMenuAPI api = InterMenuAPI.get()
    .orElseThrow(() -> new IllegalStateException("InterMenu unavailable"));
if (api.getApiVersion() != 1) throw new IllegalStateException("Unsupported API");
api.openMenu(player, "Profile", Collections.singletonMap("name", "Steve"))
    .thenAccept(result -> {
        if (!result.isOpened()) player.sendMessage(result.getStatus().name());
    });
```

Kotlin callers can use the same service.

```kotlin
val api = InterMenuAPI.get().orElse(null) ?: return
if (api.apiVersion != 1) return
api.openMenu(player, "Profile", mapOf("name" to "Steve")).thenAccept { result ->
    result.session.ifPresent { session ->
        session.setVariable("page", 2)
        session.refresh()
    }
}
```

The optional variable map is copied by key. Use strings and numbers where possible. `openMenu` returns a `CompletableFuture<OpenResult>`. Never block the server thread with `get()` or `join()`. Cancelling this future only affects receipt of the result. Use `MenuPreOpenEvent` to prevent an open.

| Status | Meaning |
| --- | --- |
| `OPENED` | The inventory was shown. The result includes a session handle. |
| `MENU_NOT_FOUND` / `PLAYER_OFFLINE` | Unknown menu ID or offline player. |
| `CANCELLED` | The pre-open event was cancelled or the server declined the inventory. |
| `SUPERSEDED` | A newer request, a different window or a definition change invalidated the pending request. |
| `DISABLED` / `FAILED` | The service stopped or execution failed. See the server log for details. |

## Menu and session operations

| Call | Result |
| --- | --- |
| `api.getMenuIds()` / `api.getMenu(id)` | Immutable ID set or optional metadata snapshot with the raw title, layout and configured commands. |
| `api.getSession(player)` | The currently displayed chest session. Pending requests, anvils and other plugins' inventories return an empty optional. |
| `session.getPlayerId()` / `getMenuId()` | Player UUID and menu ID. |
| `session.getVariable(key)` / `getVariables()` | Optional value or read-only shallow snapshot. |
| `session.setVariable(key, value)` | Write a variable or pass null to remove it. |
| `session.refresh()` / `update()` | Re-evaluate icon conditions or redraw the existing selection. Both accept a character or zero-based slot index for partial redraws. |
| `session.isActive()` / `close()` | Check or close this specific window. |

A closed or replaced handle returns empty variable reads and false for mutations, redraws and close requests. Reopening the same menu creates a new handle. A partial draw returns false for an invalid slot or icon.

## Registering extensions

Call these methods from an enabled `JavaPlugin`. The owner is the plugin instance. Import `Registration` from `github.rugeovo.intermenu.api.extension`.

```java
api.registerItemProvider(this, "myshop", (id, player) ->
    "gem:blue".equals(id) ? new ItemStack(Material.DIAMOND) : null);
api.registerPlaceholder(this, "myshop", request ->
    String.valueOf(request.getVariables().getOrDefault(request.getArguments(), 0)));
Registration menu = api.registerMenu(this, "rewards",
    "title: Rewards\nlayout: [R]\nicons:\n  R:\n    display:\n" +
    "      itembase: myshop:gem:blue\n      name: 'Points {myshop:points}'");
String menuId = menu.getKey();
```

Each registration returns a handle. Call `close()` on the main thread to remove the registration early. Repeated close calls are safe. Disabling the owner removes its registrations automatically. Duplicate and invalid names throw `IllegalArgumentException`.

- Runtime menus use the lower-case plugin name, a colon and the local key `[a-z0-9_.-]+`. Use `getKey()` to retrieve the full ID. Register trusted YAML only. These menus use the file menu parser, remain in memory across file reloads and are never written to disk.
- Item prefixes are case-insensitive and allow letters, digits, dots, underscores and hyphens. Providers receive everything after the first colon. The player may be null when loading item bindings. Return null for missing items. `api.getItem(identifier, player)` returns an optional copy.
- Placeholder names are case-sensitive and match `[A-Za-z_][A-Za-z_0-9]*`. A request contains arguments, optional player, menu ID and icon, and a variable snapshot. Null results render as empty text. Callback failures are logged.
- Register providers and placeholders before the menus that need them. File item bindings are built when loaded. Run `/im reload` once if their provider was registered later.

## Bukkit events

Subscribe with a Bukkit listener and `@EventHandler` using types from `github.rugeovo.intermenu.api.event`. Commands, scripts and API calls share the same open lifecycle.

| Event | Timing |
| --- | --- |
| `MenuPreOpenEvent` | Cancellable before inventory creation and open scripts. |
| `MenuOpenEvent` | After the inventory is shown, with its session handle. |
| `MenuClickEvent` | After Shift deduplication and before click scripts. Cancelling blocks inventory movement and menu actions. The icon can be null outside configured slots. |
| `MenuCloseEvent` | Chest close with a snapshot taken before the close script. `isSwitchingToInput()` identifies anvil transitions. |
| `MenusReloadedEvent` | Added, updated and removed file IDs after publication. A failed edit retaining the previous definition is excluded from updates. |

Schedule inventory changes from click or close listeners for the next tick. Acquire the service again after plugin re-enablement.

## Example and compatibility

The Java plugin in `examples/api-plugin/` builds with `./gradlew InterMenuExampleJar`. Install the resulting example plugin and run `/imdemo` to try the counter.

Legacy entry points `metrics.ItemBaseProviders`, `item.provider.ItemProviders` and `menu.placeholder.PlaceholderMethods` remain available. Use the v1 service for ownership cleanup and conflict checks. Internal models, TabooLib configuration types, script engines and Kotlin implementations are outside the v1 contract.
