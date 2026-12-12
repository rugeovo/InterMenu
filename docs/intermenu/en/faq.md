---
title: FAQ
id: faq
order: 9
---

# Frequently Asked Questions (FAQ)

## Q: I modified the config file, but the menu didn't change. Why?
A:
1. Check that you saved the file.
2. The plugin automatically reloads menu files (`.yml`). `config.yml` and the active language file (`lang/en.yml` or `lang/ch.yml`) also support auto-reload; if it didn't take effect, run `/im reload`.
3. Renaming a file changes the menu ID. Update any scripts that refer to the old ID.

## Q: Why is nothing happening when I click an icon?
A:
1. Check that `actions` is configured correctly.
2. Make sure you haven't written blocking logic in `events.click`.
3. Check the console for errors — a script syntax error will stop the action from executing.

## Q: How do I make a display-only menu that players can't take items from?
A:
InterMenu **does not block** click events by default (e.g., players can click items in their own inventory).
*   To block all click behavior, add `clickEvent.setCancelled(true)` in `events.click`:
    ```YAML
    events:
      click: |-
        menu-js """
          clickEvent.setCancelled(true)
        """
    ```
*   **Note**: Items configured under the `icons` node are **blocked by default** — players cannot take them, no extra configuration needed.

## Q: When should I use `menu update` vs. `menu refresh`?
A:
*   If there is no **fundamental change** in the icon's appearance (e.g., switching from red wool to green wool) — only text or number changes — use `update`.
*   If there is a change in conditional logic (e.g., permission granted, state toggled), you must use `refresh`.

## Q: Does it support variables? PlaceholderAPI variables?
A:
*   InterMenu fully supports Kether variables.
*   In `display` name and lore, PlaceholderAPI (PAPI) variables are supported.
*   In Kether scripts, use `papi "player_name"` to retrieve PAPI variables.

## Q: I'm getting "JavaScript execution failed" or "Kether error". What do I do?
A: This is usually a script error. Check the script section in your `menu.yml`, paying attention to indentation and syntax. The detailed error message in the console usually points to the specific line number.
