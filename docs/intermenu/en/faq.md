---
title: FAQ
id: faq
order: 9
---

# FAQ

## Q: Why did my menu not change after editing the config?
A:
1. Check that the file was saved.
2. The plugin auto reloads menu files (`.yml`). `config.yml` and `lang.yml` also support auto reload; if changes do not apply, run `/im reload`.
3. If you renamed a file, run `/im reload` to clear caches.

## Q: Why does clicking an icon do nothing?
A:
1. Check that `actions` are configured correctly.
2. Make sure you did not add logic in `events.click` that blocks the action.
3. Check console errors. Script syntax errors will stop actions from executing.

## Q: How do I make a display-only menu that players cannot take items from?
A:
InterMenu does **not** block all clicks by default (players can still click their own inventory items).
*   To block all click actions, add `clickEvent.setCancelled(true)` in `events.click`.
    ```YAML
    events:
      click: |-
        menu-js """
          clickEvent.setCancelled(true)
        """
    ```
*   **Note**: items configured under `icons` are **blocked by default** (players cannot take them) without extra config.

## Q: When should I use `menu update` vs `menu refresh`?
A:
*   If you only need **text/number changes** (no material changes), use `update`.
*   If conditions might change (permissions, state switches), use `refresh`.

## Q: Does it support variables? PAPI variables?
A:
*   InterMenu fully supports Kether variables.
*   In `display` name and lore, PAPI variables (PlaceholderAPI) are supported.
*   In Kether scripts, use `papi "player_name"` to get PAPI variables.

## Q: I got "JavaScript execution failed" or "Kether error". Why?
A: This usually means your script is wrong. Check the script section of `menu.yml` for indentation and syntax. The console error usually points to the exact line.
