---
title: Scripting & Advanced Usage
id: scripting
order: 8
---

# Scripting & Advanced Usage

InterMenu supports standard Kether scripts and also provides a powerful JavaScript execution environment (`menu-js`), letting you write menu logic like a real plugin.

## 1. Placeholders

InterMenu provides built-in placeholders for dynamic data in configs.

### Config node placeholders
*   **Syntax**: `{node:path.to.value}`
*   **Description**: reads a value from the current menu config path.
*   **Examples**:
    *   `{node:title}` - get the menu title.
    *   `{node:icons.A.display.name}` - get the display name of icon A.
*   **Syntax**: `@icon@`
*   **Description**: reads the node name of the current config item.
  *   **Example**:
      ```yaml
      icons:
        "A":
          display:
            material: "stone"
            lore:
              - "@icon@" # resolves to A
      ```
        *   Nested support: `{node:icons.@icon@.display.lore}`

### Kether placeholders
*   **Syntax**: `{kether:script}`
*   **Description**: runs Kether inside config text and inserts the result.
    *   The menu instance is injected automatically, so you can use `menu-get` to read menu variables.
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

## 2. Basic Kether commands

Provides the most common menu control commands for simple logic.

*   **Open menu**: `menu open <menu_id>`
    *   **Open menu with preset variables**: `menu open <menu_id> with <key> <value>` (supports repeating `with`, value supports any kether expression)
    *   *Example*: 
        *   `menu open shop with category "weapon"`
        *   `menu open shop with category "weapon" with page 1`
        *   `menu open preview with target (menu-get selected)`
*   **Close menu**: `menu close`
*   **Get title**: `menu title`

### Update vs refresh (Kether)

In Kether, `update` and `refresh` can operate on the **entire menu** or a **specific icon**.

*   **`menu update [icon_id]`**: updates a specific icon or all icons' **display** (does not re-evaluate conditions). High performance, good for countdown numbers.
    *   *Example (update all)*: `menu update`
    *   *Example (update specific)*: `menu update a`
*   **`menu refresh [icon_id]`**: re-evaluates conditions and updates display for a specific icon or all icons. Use for state changes (e.g., locked/unlocked).
    *   *Example (refresh all)*: `menu refresh`
    *   *Example (refresh specific)*: `menu refresh a`

---

## 3. JavaScript environment (menu-js)

For complex logic, we recommend `menu-js`. It lets you write JavaScript and access rich Java object APIs.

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

### Injected global variables

In any `menu-js` script, you can use these variables:

| Name | Type | Description |
| :--- | :--- | :--- |
| `player` | `org.bukkit.entity.Player` | current player |
| `inventory` | `org.bukkit.inventory.Inventory` | current menu inventory |
| `menu` | `JSHelper` | menu helper for display and logic |
| `config` | `ConfigurationJS` | config accessor for menu config |
| *Kether vars* | *Any* | all current Kether variables are injected |

### API references and source

To help users find all available methods, we provide the full injected object source code (with comments):

*   **[JSHelper (menu)](./scripting-jshelper.md)**: includes `menu.update()`, `menu.refresh()`, `menu.runKether()` and more.
*   **[ConfigurationJS (config)](./scripting-configuration.md)**: includes `config.getString()`, `config.getInt()` and more.

> Please use the navigation on the left to see the details.

---

## 4. Event and variable injection

For specific callbacks, the system injects **event objects** automatically.

### Click event

*   **Injected at**: `icons.<id>.actions` and `events.click`
*   **Variable name**: `clickEvent`
*   **Type**: `org.bukkit.event.inventory.InventoryClickEvent`

**JS example**:

```javascript
menu-js """
  var slot = clickEvent.getSlot();
  var action = clickEvent.getAction();

  if (action.toString() == "PICKUP_ALL") {
      player.sendMessage("You picked up the item");
  }
"""
```

### Close event

*   **Injected at**: `events.close`
*   **Variable name**: `closeEvent`
*   **Type**: (access InventoryCloseEvent directly, implementation may vary; usually only the logic matters)

**JS example**:

**`returnItems` method** (only exists on the CloseEventJS wrapper class):
If your menu is a functional UI like an anvil, you can return items on close.

```yaml
events:
  close: |
    menu-js """
      // Assume 10 and 11 are input slots
      var slots = [10, 11];
      closeEvent.returnItems(slots)
    """
```