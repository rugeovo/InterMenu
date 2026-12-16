---
title: Global Functions (Functions)
id: scripting-functions
order: 2
---

# Global Functions (Functions)

To make it easy to reuse complex JavaScript logic across multiple menus (such as pagination, data filtering, price calculation, etc.), InterMenu provides a **Global Functions** feature.

You can create any `.yml` files under `plugins/InterMenu/functions/` to define your JS functions. These functions are automatically compiled when the plugin starts and injected into all menus' JS environments via a unified `utils` object.

## Configuration Format

Each function config file must contain a `functions` key whose value is a multi-line string of JS function declarations.

For example, in `functions/example.yml`:

```yaml
functions: |-
  // Simple addition function
  function add(a, b) {
    return a + b;
  }

  // Function to format a price
  function formatPrice(price) {
    return "$" + price.toFixed(2);
  }

  // Get the current player's balance (assuming Vault integration)
  function getMoney(playerName) {
    // Your complex logic...
    return 1000;
  }
```

> **Notes:**
> 1. You can create multiple files to categorize functions, e.g., `functions/math.yml`, `functions/shop.yml`.
> 2. All files under the `functions` directory support **hot reload** — changes take effect immediately after saving, no server restart required!
> 3. The companion plugin **InterData** provides an optional `InterData.yml` helper for this directory so `menu-js` can call `utils.idata()` directly; see [InterData · InterMenu & JavaScript](interdata/en/javascript.md).

## Calling Functions in Menus (utils Object)

All functions declared in the above `.yml` files using the `function functionName(...)` format are automatically mounted onto the global `utils` object.

In any menu's `menu-js` script, you can call them directly via `utils.functionName()`.

**Call Example:**

```yaml
events:
  open: |-
    menu-js """
      // Call the formatPrice function defined in example.yml
      var formatted = utils.formatPrice(199.99);
      player.sendMessage("The price is: " + formatted);
    """
```

## Practical Example: Menu Pagination

The built-in `example.yml` provides a complete set of pagination helper functions. You can use `utils.initPage()` and `utils.goPage()` to greatly simplify pagination logic within menus.

**Pagination Function Source Reference:**

```javascript
  /**
   * Initializes pagination state and returns the calculation result for the current page.
   *
   * @param slotChar  The slot character in the layout, e.g., "@"
   * @param itemsKey  The path of the items list in config, e.g., "items"
   */
  function initPage(slotChar, itemsKey) {
    var page = menu.getVar("page");
    if (page == null) {
      page = 1;
      menu.setVar("page", page);
    }
    var items = menu.getVar("items");
    if (items == null) {
      items = Java.from(config.getMapList(itemsKey));
      menu.setVar("items", items);
    }
    var slots = menu.getSlots(slotChar);
    var pageItems = getPageItems(items, slots.length, page); // getPageItems is also a built-in function
    return { page: page, items: items, slots: slots, pageItems: pageItems };
  }

  /**
   * Turns the page and reopens the menu.
   *
   * @param menuId   The target menu ID
   * @param slotChar The pagination slot character, used to calculate items per page
   * @param delta    Page offset: +1 for next page, -1 for previous page
   */
  function goPage(menuId, slotChar, delta) {
    var items = menu.getVar("items");
    var slots = menu.getSlots(slotChar);
    var page = parseInt(menu.getVar("page")) || 1;
    page = clampPage(items.length, slots.length, page + delta);
    menu.open(menuId, { items: items, page: page });
  }
```
