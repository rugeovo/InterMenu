---
title: Commands
id: commands
order: 3
---

# Command List

The main InterMenu command is `/intermenu`, with the alias `/im`.

All commands support tab completion.

> **Permission note**: you must grant `intermenu.user` first, otherwise sub-command permissions will not take effect.

## Basic commands

### Open menu
Open a specified menu.
*   **Syntax**: `/intermenu open <menu> [player]`
*   **Parameters**:
    *   `<menu>`: menu file name (without `.yml`).
    *   `[player]`: (optional) target player. If omitted, the menu opens for the command sender.
*   **Permission**: `intermenu.open`
*   **Examples**:
    *   `/im open main` - open the main menu.
    *   `/im open shop Notch` - open the shop menu for player Notch.

### Get bound item
Get the bound item for a menu (used to right click and open the menu).
*   **Syntax**: `/intermenu item <menu> <id> [player]`
*   **Parameters**:
    *   `<menu>`: menu file name.
    *   `<id>`: bound item index (starts at 0). Matches the order in `bindings.items`.
    *   `[player]`: (optional) target player. If omitted, the item is given to the command sender.
*   **Permission**: `intermenu.item`
*   **Example**: `/im item profile 0` - get the first bound item for the profile menu.

### Reload plugin
Reload all config files and menu files.
*   **Syntax**: `/intermenu reload`
*   **Permission**: `intermenu.reload`
*   **Notes**: menu hot reload is supported, but after editing `config.yml` or `lang.yml` you should run this command.

## Command alias

For convenience, you can use `/im` instead of `/intermenu`.
