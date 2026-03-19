---
title: Update Log
id: update-log
order: -1
---

# Update Log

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
