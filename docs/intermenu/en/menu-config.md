---
title: Menu Configuration
id: menu-config
order: 6
---

# Menu Configuration Guide

Each `.yml` file represents a single menu. The structure is clear and consists of the following parts:

## 1. Basic info

```yaml
title: "Main Menu &8Main Menu" # Menu title, supports color codes
```

## 2. Layout

Use ASCII art to define the menu layout.
*   Each line represents one row (up to 6 rows).
*   Each line must contain 9 characters (9 slots).
*   Spaces mean empty slots.
*   Other characters map to keys under `icons`.

```yaml
layout:
  - "#########"
  - "#@@@@@@@#"
  - "#########"
```

## 3. Bindings

Define how to open this menu.

```yaml
bindings:
  # Command bindings: players can open via /menu or /caidan
  commands:
    - "menu"
    - "caidan"
  
  # Item bindings: players can right click this item to open
  items:
    - display:
        material: "COMPASS"
        name: "&6Quick Menu"
        lore:
          - "&7Right click to open"
```

**Notes**:
*   Command binding changes require a server restart (hot reload does not re-register commands).
*   If multiple menus bind the same command, conflicts are logged and later bindings are skipped.
*   Item binding uses similarity checks; material and metadata must match exactly.

## 4. Global events

Define lifecycle callbacks for the menu. You can use Kether scripts or `menu-js` for JavaScript.

```yaml
events:
  # When the menu opens
  open: |-
    tell inline "Welcome back, &e{{ player name }}"
  
  # When the menu closes
  close: |-
    tell "Goodbye!"
    # You can handle item returns here; see the Scripting & Advanced Usage chapter
  
  # When any slot is clicked
  click: |
    menu-js """
      var slot = clickEvent.getSlot();
      player.sendMessage("You clicked slot: " + slot);
    """
```

*   `events.click` only triggers on normal clicks; other complex actions are cancelled.

## 5. Scheduled task

Define a looping task for dynamic menu refresh.

```yaml
task:
  period: 20 # Period in ticks, 20 ticks = 1 second. Min value is controlled by config.yml.
  script: |-
    # Refresh icon A every second (e.g., countdown)
    # Note: Kether menu update refreshes the entire menu
    menu update
```

## 6. Icon definitions

This is the core of menu configuration. It defines each character's item and behavior.

### Basic icon
```yaml
icons:
  '#':
    display:
      material: "STONE"
      name: "I am a stone"
    actions:
      all: |-
        tell "You clicked a stone"
```

### Multi-state icons (Sub-icons)

This is one of InterMenu's strongest features. You can define multiple "sub-states" for the same icon, and the plugin automatically chooses which one to display based on conditions.

**Structure**:
1.  **Default state**: `display` and `actions` directly under `icons.<Key>`.
2.  **Sub-state list**: under `icons.<Key>.icons`, using **priority numbers** as keys.

**Logic**: the plugin checks sub-icons from **highest priority** (largest number) to lowest.
*   If the condition is true, it uses that sub-icon's `display` and `actions`.
*   Otherwise, it checks the next one.
*   If none match, it uses the default state.

**Example**: a button that changes based on permission.

```yaml
icons:
  'V':
    # --- Default state (no permission) ---
    display:
      material: "BARRIER"
      name: "&cVIP Not Unlocked"
      lore:
        - "&7Click to purchase VIP"
    actions:
      all: |-
        tell "&cPlease visit the website to purchase"
    
    # --- Sub-state list ---
    icons:
      # Priority 100: has vip permission and no day permission
      100:
        condition: all [ perm server.vip not perm day ]
        display:
          material: "EMERALD"
          name: "&aVIP Daily Reward"
          lore:
            - "&7Click to claim"
        actions:
          all: |-
            command papi "give %player_name% diamond 1" as console
            command papi "lp user %player_name% permission settemp day true 1d" as console
            tell color "&aClaimed!"
            # Refresh the menu to update icon state
            menu refresh
      
      # Priority 50: has vip permission
      50:
        condition: perm server.vip
        display:
          material: "MINECART"
          name: "&7VIP Reward (claimed today)"
        actions:
          all: |-
            tell "&cAlready claimed today. Come back tomorrow."
```
