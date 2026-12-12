---
title: Installation & Quick Start
id: install
order: 1
---

# Installation & Quick Start

This chapter guides you through installing the InterMenu plugin and creating your first menu.

## Requirements

*   **Server Software**: Spigot, Paper, Purpur, or other mainstream server implementations.
*   **Game Version**: 1.16+ (1.21+ recommended for the best experience).
*   **Java Version**: Java 8+ (Java 21 recommended).
*   **Dependencies**: **None** (the plugin is built on TabooLib, which bundles all required dependencies).

## Optional Dependencies (install as needed)

*   **PlaceholderAPI**: For parsing placeholders like `%player_name%`.
*   **ItemsAdder / MMOItems / MythicMobs / Oraxen / CraftEngine**: For `itembase` item library references.

## Installation Steps

1.  **Download**: Obtain the `InterMenu.jar` file.
2.  **Install**: Place the jar into your server's `plugins` folder.
3.  **Start**: Start or restart the server.
4.  **Verify**: If you see `InterMenu started successfully!` in the console, the installation succeeded.

## Quick Start: Your First Menu

After the plugin starts, it will automatically generate example menu files under `plugins/InterMenu/menus/`. Let's create a simple `hello.yml`:

1.  Create a new file `hello.yml` under `plugins/InterMenu/menus/`.
2.  Write the following content:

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
3.  New menu files load automatically. Run `/intermenu reload` and check the console if a menu is missing.
4.  In-game, type `/intermenu open hello` (or `/im open hello`).
5.  You should see a menu with a diamond icon. Click the diamond — you will receive the message "Hello, InterMenu!" and the menu will close.

Congratulations! You have successfully created and run your first InterMenu menu.
