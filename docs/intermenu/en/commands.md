---
title: Commands
id: commands
order: 3
---

# Command List

The main command for InterMenu is `/intermenu`, with the alias `/im`.

All commands support Tab completion.

> **Permission Note**: Players must have `intermenu.user` first before sub-command permissions take effect.

## Basic Commands

### Open Menu
Opens the specified menu.
*   **Syntax**: `/intermenu open <menu> [player] [with <key> <value> ...]`
*   **Arguments**:
    *   `<menu>`: The menu file name (without `.yml`).
    *   `[player]`: (Optional) Target player. If omitted, opens the menu for the player running the command.
    *   `[with <key> <value> ...]`: (Optional) Use the `with` keyword to pass initial instance variables to the menu.
*   **Permission**: `intermenu.open`
*   **Examples**:
    *   `/im open main` — Opens the main menu.
    *   `/im open shop Notch` — Opens the shop menu for player Notch.
    *   `/im open shop with category weapon` — Opens the shop menu and passes the initial variable `category=weapon`.

### Get Bound Item
Retrieves the item bound to a menu (used to open the menu on right-click).
*   **Syntax**: `/intermenu item <menu> <id> [player]`
*   **Arguments**:
    *   `<menu>`: The menu file name.
    *   `<id>`: The index ID of the bound item (starting from 0), corresponding to the order in the `bindings.items` list in the config.
    *   `[player]`: (Optional) Target player. If omitted, gives the item to the player running the command.
*   **Permission**: `intermenu.item`
*   **Example**: `/im item profile 0` — Gets the first bound item of the profile menu.

### Reload Plugin
Reloads all configuration files and menu files.
*   **Syntax**: `/intermenu reload`
*   **Permission**: `intermenu.reload`
*   **Note**: Although the plugin supports hot-reloading menus, `config.yml` or `lang.yml` changes require this command to take effect.

## Command Aliases
For convenience, you can use `/im` instead of `/intermenu`.
