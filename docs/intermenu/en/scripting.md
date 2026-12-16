---
title: Scripting & Advanced Usage
id: scripting
order: 8
---

# Scripting & Advanced Usage

InterMenu not only supports standard Kether scripts but also introduces a powerful JavaScript execution environment (`menu-js`), letting you write menu logic just like writing a plugin.

> JavaScript can call server code through `Java.type`. Run trusted scripts only. Script source expands trusted `{node:...}` and `@icon@` values. Read player input and PAPI values as data via `menu-get`, `papi` or JS variables. External placeholder output is never parsed again as internal expressions. Check permissions, fix command names and validate arguments before console execution. Finish item cleanup synchronously on close.

## 1. Placeholders

InterMenu provides several built-in placeholders for dynamically fetching data in configurations.

### Config Node Placeholder
*   **Syntax**: `{node:path.to.value}`
*   **Description**: Reads the value at the specified path in the current menu config file.
*   **Examples**:
    *   `{node:title}` — Gets the menu title.
    *   `{node:icons.A.display.name}` — Gets the display name of icon A.
*   **Syntax**: `@icon@`
*   **Description**: Reads the node of the current config item.
    *   **Example**:
        ```yaml
        icons:
          "A":
            display:
              material: "stone"
              lore:
                - "@icon@" # Resolves to "A"
        ```
        *   Supports nesting: `{node:icons.@icon@.display.lore}`

### Kether Placeholder
*   **Syntax**: `{kether:script}`
*   **Description**: Executes Kether within config text and inserts the result into the string.
    *   The menu instance is now automatically injected, so you can use `menu-get` to read menu variables directly.
*   **Example**:
    ```yaml
    icons:
      A:
        display:
          lore:
            - "Your score: {kether:menu-get score}"
            - "Lucky number: {kether:menu-get luckyNum}"
    ```
---

Conditions, `{kether:...}` and `menu.runKether` require synchronous results. Put delayed actions in `events.open` or `events.post_open`. Each `menu-js` invocation has its own scope. Share values across events using `menu.setVar` and `menu.getVar`, or pair with [InterData](interdata/en/scripting.md) for persistent storage across sessions and restarts (see [Plugin Integrations](integrations.md)).

## 2. Basic Kether Commands

Provides the most fundamental menu control commands, suitable for simple logic.

*   **Open menu**: `menu open <menu_id>`
    *   **Open with variables**: `menu open <menu_id> with <key> <value>` (can be repeated; values support any Kether expression)
    *   *Examples*:
        *   `menu open shop with category "weapon"`
        *   `menu open shop with category "weapon" with page 1`
        *   `menu open preview with target (menu-get selected)`
*   **Close menu**: `menu close`
*   **Reopen menu**: `menu reopen` (Reopens current menu while keeping current variables)
*   **Get title**: `menu title`

### Refresh & Update (Kether)

In Kether, `update` and `refresh` operations can target the entire menu or a single icon.

*   **`menu update [icon_id]`**: Updates the **display** of a specific icon or all icons (without re-evaluating conditions). High performance; ideal for countdown number changes.
    *   *Example (update all)*: `menu update`
    *   *Example (update single)*: `menu update a`
*   **`menu refresh [icon_id]`**: Refreshes a specific icon or all icons, **re-evaluating conditions** and updating the display. Suitable for state switches (e.g., locked/unlocked).
    *   *Example (refresh all)*: `menu refresh`
    *   *Example (refresh single)*: `menu refresh a`

---

### Anvil Input Capture
*   **Syntax**: `menu-input <varName> [default <expr>]`
*   **Description**: Close the current menu and open the anvil interface. The text entered by the player in the anvil will be stored in the specified menu variable <varName>. After completion, continue executing subsequent Kether statements. To reopen the menu, use menu reopen to automatically reopen the original menu.
*   **Example**:
    ```yaml
    actions:
      all: |-
        # Capture input into variable itemName with default text "Enter name"
        menu-input itemName default "Enter name"
    ```

## 3. JavaScript Environment (menu-js)

For complex logic, we recommend using `menu-js`. It lets you write JavaScript directly and access a rich set of Java object APIs.

### Usage

Wrap your JS code with the `menu-js` (or `menujs`) action.

```yaml
actions:
  all: |
    menu-js """
      player.sendMessage("Hello from JS!");
      menu.refresh("A");
    """
```

### Globally Injected Variables

In any `menu-js` script, the following variables are available:

| Variable | Type | Description |
| :--- | :--- | :--- |
| `player` | `org.bukkit.entity.Player` | The current player object |
| `inventory` | `org.bukkit.inventory.Inventory` | The current menu's Inventory object |
| `menu` | `JSHelper` | Menu helper class for manipulating menu display and logic |
| `config` | `ConfigurationJS` | Config file access class for reading menu configuration |
| *Kether variables* | *Any* | All current Kether variables are also automatically injected into JS |

### API Reference & Source Code

For the convenience of menu developers, we provide the complete source code of injected objects (with detailed comments):

*   **[JSHelper (menu)](./scripting-jshelper.md)**: Contains core methods like `menu.update()`, `menu.refresh()`, `menu.runKether()`, etc.
*   **[ConfigurationJS (config)](./scripting-configuration.md)**: Contains config-reading methods like `config.getString()`, `config.getInt()`, etc.

> Click the sub-pages in the left sidebar to view detailed code.

---

## 4. Events & Variable Injection

In specific event callbacks, the system automatically injects **event objects**.

### Click Event

*   **Injection Location**: `icons.<id>.actions` and `events.click`
*   **Variable Name**: `clickEvent`
*   **Type**: `org.bukkit.event.inventory.InventoryClickEvent`

**JS Usage Example**:

```javascript
menu-js """
  var slot = clickEvent.getSlot();
  var action = clickEvent.getAction();

  if (action.toString() == "PICKUP_ALL") {
      player.sendMessage("You picked up an item");
  }
"""
```

### Close Event

*   **Injection Location**: `events.close`
*   **Variable Name**: `closeEvent`
*   **Type**: (Accesses `InventoryCloseEvent` directly; see implementation for specifics — usually only the logic matters)

**`returnItems` Method** (only available in the `CloseEventJS` wrapper class):
If your menu is a functional menu similar to an anvil, you can return items when it closes.

```yaml
events:
  close: |
    menu-js """
      // Assume slots 10 and 11 are input slots
      var slots = [10, 11];
      closeEvent.returnItems(slots)
    """
```
