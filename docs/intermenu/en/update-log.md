---
title: Update Log
id: update-log
order: -1
---

# Update Log

## 2026-12-13 Update · 1.0-SNAPSHOT

This test build targets **Paper 1.21.4 and Java 21** only. Back up the plugin JAR and `plugins/InterMenu/` before upgrading. Review the [migration guide](../../architecture.md) for existing menus.

### Upgrade notes

*   **Input slots** · The top inventory is locked by default, including empty slots. For crafting, selling and similar menus, declare the layout characters that accept items in `interaction.input-slots`. InterMenu returns remaining items on close. Remove any scripts that would give players a second copy.
*   **Reloads** · The default `on-reload: keep` preserves the menu definition in open windows. Shared functions still update globally. Use `close` to close windows or `reopen` to apply the new definition immediately. Removing a menu or changing its access permission closes existing windows.
*   **Permissions** · Using `/im open` for another player requires `intermenu.open.others`. Passing variables with `with` requires `intermenu.open.arguments`. Commands, items, scripts and the API all check the target player's menu `permission`.
*   **Scripts** · Replace `events.postOpen` with `events.post_open` in older configurations. Script source expands only trusted `{node:...}` and `@icon@` values. Read dynamic data through `menu-get`, `papi` or JavaScript variables.
*   **Shop example** · Update `menus/shop/` and `functions/shop/shop.yml` together. Purchases and sales now pass a `product` key and verify the item and unit price against the server catalog before trading.

### Features and administration

*   New installations include a main menu and an interactive example. Run `/imenu` to get started. Chinese and English configurations are included.
*   **Example installation fix** · Existing files or empty subdirectories in the menu folder no longer prevent demo menus from being installed alongside functions. Set `install_examples: true` to add missing demo menus and functions at startup, on config reload or with `/im reload`. Existing files are preserved. Set it back to `false` after installation to keep deleted examples from returning.
*   Use `/im validate [menuID]` to check files on disk, `/im list` to list loaded menus and `/im info` to inspect active windows and P95 timings for the latest 256 samples per operation.
*   Icons and their sub-states support `click-condition` to recheck conditions on click. Icons enable `prevent-reentry` by default to ignore clicks while the previous action is running. After enabling `bindings.require-tag`, reissue tagged items with `/im item`.
*   The standalone [API v1](api.md) JAR lets plugins compile against the Bukkit service to open menus, manage sessions, listen for events and register item sources and placeholders.

### Fixes and stability

*   **Main hand unlocked by default** · Players can move the selected hotbar item into an input slot. Display slots remain locked.
*   **Disenchantment fix** · Successful extraction consumes the source enchanted book and creates one book per enchantment. Equipment stays in the input slot without its enchantments. Insufficient space leaves the source unchanged. Startup backs up and updates matching stock copies of `functions/Exorcism/ExorcismFun.yml`. Merge customized scripts manually.
*   Player inventory clicks no longer trigger menu actions. Cross-inventory quick moves, double-click collection and drags are restricted to protect display items. Repeated Shift-left clicks on the same icon are grouped using `menu.shift_repeat_gap_ms`, which defaults to 90 ms.
*   Closing a window cancels periodic tasks and pending menu actions. Stale open requests can no longer replace a newer window. Periodic tasks wait one full period before their first run, skip overlapping runs and stop after three consecutive failures.
*   Invalid configuration changes leave the last valid version in place. A failed icon render displays a barrier and clears the affected slot's old actions. PlaceholderAPI output is no longer parsed as internal expressions.

## 2026-03-15 Update

### Optimization & Updates
*   **Documentation**: Completed documentation for the `/intermenu open` command's `with` variable passing.
*   **JSHelper API Sync**:
    *   Synchronized the latest API list for `JSHelper`.
    *   Optimized the return type of `getSlots` and `getItemStacks` to `Array` (previously `List`) for better JavaScript engine compatibility.
    *   Added `getCharItems(char)` method: retrieves all item instances at the specified character position.
    *   Added overloaded method `getItemFromBase(dataBase, amount)`: supports specifying the returned item amount when fetching from the item base library.
*   **New Lifecycle Event**: Added `postOpen` event, executed after the initial menu `refresh`. Allows for dynamic slot modifications before opening that won't be overridden.
*   **Core System**: Integrated bStats anonymous statistics service (Plugin ID 29241).
*   **Item Library Support**: Added a built-in vanilla Minecraft item provider (`registerMinecraft`). Vanilla items can now be referenced via the unified item library format `minecraft:item_id` (e.g., `minecraft:diamond_sword`).
*   **Global Functions**: Brand new support for global JavaScript functions! You can now write reusable JS functions in `.yml` files under `plugins/InterMenu/functions/`. The plugin automatically compiles them and mounts them onto the global `utils` object for all menus' `menu-js` to call at any time (e.g., the built-in pagination utility functions). Supports hot reload.

## 2026-03-07 Update

### Scripting & Support Updates
*   **Kether Command Enhancements**:
    *   `menu open` now supports passing variables when opening a menu using the `with` keyword, which can be used repeatedly and supports any Kether expression. Example: `menu open shop with category "weapon" with page 1`.
    *   `menu update` and `menu refresh` actions now support an optional icon ID parameter, allowing individual icons to be updated or refreshed (e.g., `menu update a`, `menu refresh a`). If no parameter is provided, all icons are updated or refreshed.

## 2026-02-23 Update

### New Features
*   **Menu Instance Variables**:
    *   Kether: `menu-set`, `menu-get`, `menu-del`, `menu-has`.
    *   JavaScript: `menu.setVar/getVar/removeVar/hasVar`.
    *   Variables are shared across open / click / close / task events and cleared when the menu closes.
*   **JSHelper**:
    *   Added per-slot update and refresh: `menu.update(slot)`, `menu.refresh(slot)`.

### Scripting & Support Updates
*   **New Placeholder**: `{kether:script}` — executes Kether within config text and inserts the result.
*   **Kether Placeholder Enhancement**: `{kether:menu-get <key>}` can now directly read menu instance variables (applicable in Lore/Name text).

## 2026-02-15 Update

### New Features
*   **New Item Library Support**:
    *   **MythicMobs**: Reference via `mythicmobs:ID`.
    *   **CraftEngine**: Reference via `craftengine:namespace:item_id`.
*   **Version Support**: Added compatibility with Minecraft 1.21+ features, supporting `itemModel`, `tooltipStyle`, `hideTooltip`, and other attribute configurations.
    *   **CustomModelData Enhancement**: Supports 1.21.4+ component structure (colors, floats, flags, strings).
*   **Oraxen Update**: Reference format changed to `oraxen:item_id`.
*   **Removed Support**: Removed support for EcoItems.

### Scripting & API
*   **JavaScript (menu-js)**:
    *   Added `menu.getFirstSlot(char)`: Gets the first slot for a given character.
    *   Added `menu.setCharItem(char, itemStack)`: Dynamically modifies the item at a given character position.
    *   Added `menu.setSlotItem(slot, itemStack)`: Dynamically modifies the item at a given slot.
    *   Added `menu.getMenuConfiguration()`: Gets the current menu's configuration object.
    *   Added `menu.getItemStack(path)`: Builds an item from a config path.
*   **API**:
    *   Added `PlaceholderMethods`: Allows registering custom parameterized placeholders (e.g., `{mycalc:1+1}`).

### Documentation Updates
*   **API Reference**:
    *   Added detailed **JSHelper (menu)** and **ConfigurationJS (config)** API reference pages under "Scripting & Advanced Usage", directly displaying the full source code with comments.
*   **Command Fix**:
    *   Corrected the usage description of the `/intermenu item` command, clarifying that the `<id>` parameter is required.
