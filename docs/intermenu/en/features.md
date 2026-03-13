---
title: Features
id: features
order: 2
---

# Feature Details

InterMenu is not just a menu plugin; it is a powerful GUI framework.

## 1. Powerful scripting (Kether & JavaScript)

InterMenu deeply integrates Kether and a JavaScript environment.
*   **Full scripting**: supports variables (`set`), condition checks (`if`, `check`), loops (`foreach`), math, and more.
*   **JavaScript extension**: with `menu-js`, you can write complex JS logic and call Java APIs directly.
*   **Context-aware**: automatically injects `clickEvent` for click events and `closeEvent` for close events, so you can operate on Bukkit event objects.
*   **Menu instance variables**: supports `menu-set/menu-get/menu-del/menu-has`, and you can read/write them via `menu.setVar/getVar` in JS.

## 2. Dynamic icon system

Icons are no longer static.
*   **Multi-state icons (Sub-icons)**: a single icon key (like 'A') can define multiple sub-icons with `condition`. The plugin chooses the first matching sub-icon by priority.
*   **Dynamic refresh**:
    *   **Update**: only refreshes the display (e.g., item amount changes, lore updates), without re-evaluating conditions.
    *   **Refresh**: re-evaluates all conditions and may switch to another sub-icon state (e.g., from "locked" to "unlocked").

## 3. Flexible layouts

*   **ASCII layout**: use the `layout` list to draw the menu UI with characters.
*   **Any size**: supports 1-6 rows (9x1 to 9x6).
*   **Auto fill**: undefined slots stay empty; defined characters are filled with their icons.

## 4. Smart file watcher

*   **Hot reload**: when you modify a menu `.yml` file, the plugin detects changes and reloads that menu automatically, no server restart or manual reload needed.
*   **Immediate feedback**: faster menu development and debugging.

## 5. Flexible bindings

*   **Command binding**: bind menus to one or more custom commands (e.g., `/menu`, `/shop`) so players can open menus by command.
*   **Item binding**: bind menus to a specific item so players can right click the item to open the menu.

## 6. Comprehensive item library support

You can reference items from third-party item libraries as icons:
*   **ItemsAdder**: `itemsadder:namespace:id`
*   **Oraxen**: `oraxen:item_id`
*   **MMOItems**: `mmoitems:TYPE:ID`
*   **MythicMobs**: `mythicmobs:ID`
*   **CraftEngine**: `craftengine:namespace:item_id`
*   **Base64**: requires registering a custom provider (no built-in `serialized/base64` prefix).

## 7. Developer-friendly

*   **Open API**: simple APIs for other plugins, such as registering custom item libraries or placeholders.
*   **Event system**: based on the standard Bukkit event system, easy to listen to and extend.
