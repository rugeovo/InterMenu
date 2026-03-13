---
title: Installation & Quick Start
id: install
order: 1
---

# Installation & Quick Start

This chapter shows how to install InterMenu and create your first menu.

## Requirements

*   **Server software**: Spigot, Paper, Purpur, and other mainstream servers.
*   **Minecraft version**: 1.16+ (1.21+ recommended for best experience).
*   **Java version**: Java 8+ (Java 21 recommended).
*   **Required plugins**: **None** (built on TabooLib with all needed dependencies included).

## Optional dependencies (install as needed)

*   **PlaceholderAPI**: For parsing `%player_name%` and other placeholders.
*   **ItemsAdder / MMOItems / MythicMobs / Oraxen / CraftEngine**: For `itembase` item library references.

## Installation steps

1.  **Download**: Get the `InterMenu.jar` file.
2.  **Install**: Place the jar in your server's `plugins` folder.
3.  **Start**: Start or restart the server.
4.  **Verify**: If the console shows `InterMenu startup complete!`, the install is successful.

## Quick start: your first menu

After the plugin starts, a sample menu file is generated in `plugins/InterMenu/menus/`. Let's create a simple `hello.yml`:

1.  Create `hello.yml` under `plugins/InterMenu/menus/`.
2.  Add the following:

```yaml
title: "My First Menu"
layout:
  - "#########"
  - "#   A   #"
  - "#########"

icons:
  '#':
    display:
      material: "GRAY_STAINED_GLASS_PANE"
      name: "&7Border"
  'A':
    display:
      material: "DIAMOND"
      name: "&bClick Me"
      lore:
        - "&7This is a magical click"
    actions:
      all: |-
        tell "Hello, InterMenu!"
        menu close
```
3.  For new menu files (yml), run `/intermenu reload` to reload.
4.  In-game, run `/intermenu open hello` (or `/im open hello`).
5.  You should see a menu with a diamond icon. Click it and you will receive "Hello, InterMenu!" and the menu will close.

Congrats! You have successfully created and run your first InterMenu menu.
