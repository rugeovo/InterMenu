---
title: Installation & Quick Start
id: install
order: 1
---

# Installation & Quick Start

This chapter guides you through installing the InterMenu plugin and creating your first menu.

## Requirements

Use **Paper 1.21.4 and Java 21**. Folia is unsupported. The first start may download TabooLib libraries.

The starter menus need no other plugins. Open `/imenu` and check the configuration with `/im validate`. Set `install_examples: true` to add missing demo menus and functions at startup, on config reload or with `/im reload`. Existing files are preserved. Set it back to `false` after installation to keep deleted examples from returning. The shop demo needs Vault and an economy provider.

## Optional Dependencies (install as needed)

*   **PlaceholderAPI**: For parsing placeholders like `%player_name%`.
*   **ItemsAdder / MMOItems / MythicMobs / Oraxen / CraftEngine**: For `itembase` item library references.

## Installation Steps

1.  **Download**: Obtain the `InterMenu.jar` file.
2.  **Install**: Place the jar into your server's `plugins` folder.
3.  **Start**: Start or restart the server.
4.  Run `/imenu` and check that you can open and close the menu.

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
