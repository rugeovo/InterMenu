---
title: Update Log
id: update-log
order: -1
---

# Update Log

## 2026-03-07 Update

### Scripting & support updates
*   **Kether Command Enhancements**: 
    *   `menu open` now supports passing variables when opening a menu using the `with` keyword. It can be repeated and supports passing any Kether expression. Example: `menu open shop with category "weapon" with page 1`.
    *   `menu update` and `menu refresh` actions now support an optional icon ID parameter, allowing you to update or refresh specific icons individually (e.g., `menu update a`, `menu refresh a`). If no parameter is provided, it updates or refreshes all icons.

## 2026-02-23 Update

### Features
*   **Menu instance variables**:
    *   Kether: `menu-set`, `menu-get`, `menu-del`, `menu-has`.
    *   JavaScript: `menu.setVar/getVar/removeVar/hasVar`.
    *   Variables are shared across open / click / close / task events and cleared when the menu closes.
*   **JSHelper**:
    *   New slot-based update and refresh: `menu.update(slot)`, `menu.refresh(slot)`.

### Scripting & support updates
*   **New placeholder**: `{kether:script}` for running Kether inside config text and inserting the result.
*   **Kether placeholder enhancement**: `{kether:menu-get <key>}` can read menu instance variables directly (for lore/name text).

## 2026-02-15 Update

### Features
*   **New item library support**:
    *   **MythicMobs**: use `mythicmobs:ID`.
    *   **CraftEngine**: use `craftengine:namespace:item_id`.
*   **Version support**: adapted for Minecraft 1.21+ features: `itemModel`, `tooltipStyle`, `hideTooltip`, etc.
    *   **CustomModelData enhancement**: supports 1.21.4+ component structure (colors, floats, flags, strings).
*   **Oraxen update**: format changed to `oraxen:item_id`.
*   **Removed**: EcoItems support removed.

### Scripting & API
*   **JavaScript (menu-js)**:
    *   New `menu.getFirstSlot(char)`: get the first slot for a character.
    *   New `menu.setCharItem(char, itemStack)`: update items for a character.
    *   New `menu.setSlotItem(slot, itemStack)`: update a specific slot.
    *   New `menu.getMenuConfiguration()`: get the current menu configuration.
    *   New `menu.getItemStack(path)`: build an item from a config path.
*   **API**:
    *   New `PlaceholderMethods`: register custom placeholders with arguments (e.g., `{mycalc:1+1}`).

### Documentation
*   **API reference docs**:
    *   Added detailed **JSHelper (menu)** and **ConfigurationJS (config)** pages under "Scripting & Advanced Usage", showing the full source code with comments.
*   **Command fix**:
    *   Clarified that `<id>` is required for the `/intermenu item` command.