---
title: Features
id: features
order: 2
---

# Features Overview

InterMenu is more than just a menu plugin — it's a powerful GUI building framework.

## 1. Powerful Scripting Engine (Kether & JavaScript)

InterMenu deeply integrates both the Kether scripting language and a JavaScript environment.
*   **Full-featured scripting**: Supports variables (`set`), conditionals (`if`, `check`), loops (`foreach`), math operations, and more.
*   **JavaScript Extension**: Using the `menu-js` action, you can write arbitrarily complex JavaScript logic and call Java APIs directly.
*   **Context-Aware Injection**: In click events, `clickEvent` is automatically injected; in close events, `closeEvent` is injected — giving you direct access to native Bukkit event objects.
*   **Menu Instance Variables**: Supports `menu-set/menu-get/menu-del/menu-has` in Kether, and `menu.setVar/getVar` in JS.

## 2. Dynamic Icon System

Icons are no longer static objects.
*   **Multi-State Icons (Sub-icons)**: A single icon key (e.g., `'A'`) can define multiple sub-icons, each with a `condition`. The plugin automatically selects the first sub-icon whose condition is met, by priority order, for display and interaction.
*   **Dynamic Refresh**:
    *   **Update**: Refreshes only the icon's display (e.g., item count or lore changes) without re-evaluating conditions.
    *   **Refresh**: Re-evaluates all conditions and may switch to a different sub-icon state (e.g., from "locked" to "unlocked").

## 3. Flexible Layouts

*   **ASCII-Art Layout**: Use the `layout` list to visually draw the menu interface with character art.
*   **Any Size**: Supports menus from 1 to 6 rows (9×1 to 9×6).
*   **Auto-Fill**: Undefined character positions are left empty; defined characters are automatically filled with their corresponding icons.

## 4. Smart File Watcher

*   **Hot Reload**: When a menu `.yml` file is modified, the plugin automatically detects the change and reloads that menu — no server restart or manual reload command needed.
*   **Instant Feedback**: Dramatically improves efficiency when developing and debugging menus.

## 5. Rich Binding Mechanisms

*   **Command Binding**: Bind a menu to one or more custom commands (e.g., `/menu`, `/shop`) so players can open it by typing the command.
*   **Item Binding**: Bind a menu to a specific item; players right-click the item to open the menu.

## 6. Comprehensive Item Library Support

Natively supports referencing items from third-party item library plugins as icons:
*   **ItemsAdder**: `itemsadder:namespace:id`
*   **Oraxen**: `oraxen:item_id`
*   **MMOItems**: `mmoitems:TYPE:ID`
*   **MythicMobs**: `mythicmobs:ID`
*   **CraftEngine**: `craftengine:namespace:item_id`
*   **Base64**: Requires registering a custom provider (no built-in `serialized/base64` prefix currently).

## 7. Developer-Friendly

*   **Open API**: Provides a simple API for other plugins to call, such as registering custom item libraries or placeholders.
*   **Event System**: Based on the standard Bukkit event system, easy to listen to and extend.
