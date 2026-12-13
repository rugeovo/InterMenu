---
title: Menu Configuration
id: menu-config
order: 6
---

# Menu Configuration Guide

Each `.yml` file represents an independent menu. The file structure is clean and divided into the following sections:

## 1. Basic Info

```yaml
title: "Main Menu &8Main Menu" # Menu title, supports color codes
```

### Access, reloads and input slots

Only players with `example.deposit` can open this menu. Only the two `@` slots accept items. The framework returns remaining items on close. Do not give players a second copy in a close script.

```yaml
title: "Deposit"
permission: example.deposit
on-reload: keep
layout: ["   @@ X  "]
interaction:
  mode: input
  input-slots: ["@"]
icons:
  X:
    cooldown: 0.5
    prevent-reentry: true
    click-condition: "perm example.deposit"
    display: {material: BARRIER}
    actions:
      left: "menu close"
```

- The top inventory defaults to `locked`. Input keys must occur in the layout and cannot also identify icons. The mode defaults to `input` if `input-slots` is present and nonempty.
- `keep` preserves the open menu definition. Shared functions still reload globally. `close` closes the menu and `reopen` opens its new definition. Removing a menu or changing its access permission closes old windows.
- `condition` selects a display state. `click-condition` runs on click for both the root icon and the selected state. `cooldown` is in seconds per icon character per session. `prevent-reentry` defaults to true and ignores another click while the action is running.
- `bindings.require-tag: true` checks the menu and index tag written by `/im item`. Always check permissions separately.

## 2. Layout

Defines the menu's appearance using ASCII art.
*   Each line represents one row of the menu (up to 6 rows).
*   Each row has at most 9 characters. Unused positions stay locked.
*   A space means that position is empty.
*   Other characters correspond to keys under the `icons` node.

```yaml
layout:
  - "#########"
  - "#@@@@@@@#"
  - "#########"
```

## 3. Bindings

Defines how to open this menu.

```yaml
bindings:
  # Command binding: players type /menu or /caidan to open it
  commands:
    - "menu"
    - "caidan"

  # Item binding: players right-click this item to open it
  items:
    - display:
        material: "COMPASS"
        name: "&6Quick Menu"
        lore:
          - "&7Right-click to open"
```

**Notes**:
*   Saving a menu registers newly bound commands and removes obsolete bindings.
*   If multiple menus are bound to the same command, a conflict is logged and subsequent bindings are skipped.
*   Item binding uses a "similarity" check — material and metadata must match exactly.

## 4. Global Events

Defines callback scripts for the menu lifecycle. You can use Kether scripts here, or use `menu-js` to execute JavaScript.

```yaml
events:
  # Executes when the menu is opened
  open: |-
    tell inline "Welcome back, &e{{ player name }}"

  # Executes when the menu is closed
  close: |-
    tell "Goodbye!"
    # You can handle item return logic here; see the [Scripting & Advanced Usage] chapter

  # Runs on accepted top inventory clicks
  click: |
    menu-js """
      var slot = clickEvent.getSlot();
      player.sendMessage("You clicked slot: " + slot);
    """
```

*   `events.click` handles accepted top clicks only. The player inventory does not trigger menu callbacks. Shift transfers from below, collect-to-cursor and drag operations are restricted.

## 5. Scheduled Task (Task)

Defines a repeating task for dynamically refreshing the menu.

```yaml
task:
  period: 20 # Period in ticks, 20 ticks = 1 second. Minimum value is controlled by config.yml.
  script: |-
    # Refresh icon A every second (e.g., to display a countdown)
    menu update A
```

The first run follows the first period. A pending run skips the next tick of the schedule. Three consecutive failures stop the task. Closing the window cancels it.

## 6. Icon Definitions (Icons)

This is the core of the menu config, defining the item and behavior for each character.

### Basic Icon
```yaml
icons:
  '#':
    display:
      material: "STONE"
      name: "I am Stone"
    actions:
      all: |-
        tell "You clicked the stone"
```

### Multi-State Icons (Sub-icons)

This is one of InterMenu's most powerful features. You can define multiple "sub-states" for the same icon, and the plugin automatically selects which one to display based on conditions.

**Structure**:
1.  **Default State**: The `display` and `actions` written directly under `icons.<Key>`.
2.  **Sub-State List**: Written under `icons.<Key>.icons`, keyed by **priority numbers**.

**Logic**: The plugin checks sub-icons starting from the **highest priority** (largest number).
*   If the condition is met (`true`) → use that sub-icon's `display` and `actions`.
*   If the condition is not met → check the next lower priority sub-icon.
*   If no sub-icons are satisfied → use the default state.

**Example**: A button that changes based on permissions.

```yaml
icons:
  'V':
    # --- Default State (shown when no permission) ---
    display:
      material: "BARRIER"
      name: "&cVIP Not Unlocked"
      lore:
        - "&7Click to purchase VIP"
    actions:
      all: |-
        tell "&cPlease visit the website to purchase"

    # --- Sub-State List ---
    icons:
      # Priority 100: has vip permission but not day permission
      100:
        condition: all [ perm server.vip not perm day ]
        click-condition: all [ perm server.vip not perm day ]
        display:
          material: "EMERALD"
          name: "&aVIP Daily Gift"
          lore:
            - "&7Click to claim"
        actions:
          all: |-
            tell "Eligible. Use a reward plugin to verify and issue the gift."

      # Priority 50: has vip permission
      50:
        condition: perm server.vip
        display:
          material: "MINECART"
          name: "&7VIP Gift (Already Claimed Today)"
        actions:
          all: |-
            tell "&cAlready claimed today, come back tomorrow"
```
