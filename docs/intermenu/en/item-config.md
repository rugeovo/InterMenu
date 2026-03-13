---
title: Item Configuration
id: item-config
order: 7
---

# Item and Icon Configuration

Under the `icons` node, you can define each icon's appearance, behavior, and multi-state logic in detail.

## Basic structure

A minimal icon config:

```yaml
icons:
  'A': # Matches the character 'A' in layout
    display:
      material: "DIAMOND"
      name: "&bDiamond"
```

## Display properties

The `display` node supports a wide range of item properties:

### Basic properties
*   `material`: material name (e.g., `DIAMOND_SWORD`).
*   `name`: display name.
*   `lore`: lore list (List<String>).
*   `amount`: amount (default 1).
*   `damage`: durability damage (Int).
*   `unbreakable`: unbreakable flag (Boolean).

### Advanced appearance
*   `customModelData`: custom model data for resource packs.
    *   **Basic usage (1.13 - 1.21.3)**: use an integer ID directly.
        ```yaml
        customModelData: 1001
        ```
    *   **Advanced usage (1.21.4+)**: use the `CustomModelData` component structure, supporting colors, floats, booleans, and string lists.
        ```yaml
        customModelData:
          colors: [16711680, 65280] # RGB integer list
          floats: [0.5, 1.2]        # float list
          flags: [true, false]      # boolean list
          strings: ["sword_v2"]     # string list
        ```
*   `itemModel` **(1.21.4+)**: custom item model, using a namespaced key to reference a model file in a resource pack.
    *   Format: `namespace:path`, referencing `/assets/<namespace>/items/<path>.json`.
    *   **Note**: this replaces the old integer `customModelData` for more powerful modeling.
        ```yaml
        itemModel: "minecraft:diamond_sword"
        # Or use a custom resource pack
        itemModel: "mypack:custom_sword"
        ```
*   `shiny`: enchanted glint (Boolean).
*   `color`: leather armor color (hex string, e.g., `#FF0000`).
*   `itemFlags`: hidden attributes (List<String>), e.g. `[HIDE_ATTRIBUTES, HIDE_ENCHANTS]`.
*   `enchants`: enchantments (Map) in the format `enchant: level`, e.g. `sharpness: 5`.
*   `hideTooltip` **(1.20.5+)**: fully hide item tooltip (Boolean).
    *   When enabled, hovering shows no item info (name, lore, enchants, etc.).
        ```yaml
        hideTooltip: true
        ```
*   `tooltipStyle` **(1.21.2+)**: custom tooltip style.
    *   Format: `namespace:style_id`, referencing a style defined in a resource pack.
        ```yaml
        tooltipStyle: "minecraft:default"
        # Or use a custom style
        tooltipStyle: "mypack:custom_style"
        ```
*   `texture`: skull texture config
    *   `value`: Base64 texture string.
    *   `name`: player name (when using player heads).

### Text placeholders (name / lore)
*   `@icon@`: current icon character.
*   `{node:path}`: read a value from the current menu config path.
*   `{kether:script}`: run Kether and insert its result (supports `menu-get` for menu variables).

Example:

```yaml
display:
  lore:
    - "Your score: {kether:menu-get score}"
    - "Lucky number: {kether:menu-get luckyNum}"
```

### Cross-plugin item libraries (ItemBase)

InterMenu has built-in support for popular item library plugins. Use the `itembase` attribute to reference their items directly without manual material or model setup.

**Supported item libraries**:

- [x] **ItemsAdder**
  - Format: `itemsadder:namespace:id`
- [x] **Oraxen**
  - Format: `oraxen:item_id`
- [x] **MMOItems**
  - Format: `mmoitems:TYPE:ID`
- [x] **MythicMobs**
  - Format: `mythicmobs:ID`
- [x] **CraftEngine**
  - Format: `craftengine:namespace:item_id`

**Example usage**:

```yaml
icons:
  'A':
    display:
      # Reference an ItemsAdder item
      itembase: "itemsadder:iasurvival:ruby_sword"
      name: "&cRuby Sword"
      lore:
        - "&7Overrides the base item description"
    actions:
      all: |-
        menu close

  'B':
    display:
      # Reference an MMOItems item
      itembase: "mmoitems:SWORD:CUTLASS"
```

**Notes**:
1.  The corresponding plugin must be installed and running.
2.  If the referenced item does not exist, the icon may fail to load or display incorrectly.
3.  `itembase` has higher priority than `material`; when `itembase` is set, `material` is ignored.
4.  An `itembase` without a prefix uses a fallback provider, which requires another plugin or custom registration.

### Keys that are currently unused (reserved)

- `attributeModifiers`
- `potionEffects`
- `potionColor`
- `food`
- `tool`
- `maxStackSize`
- `rarity`

These keys are placeholders in the current version and will be ignored.

## Action configuration (Actions)

The `actions` node defines the Kether scripts to run when an icon is clicked.

| Key | Trigger |
| :--- | :--- |
| `all` | Any click (most common) |
| `left` | Left click |
| `right` | Right click |
| `shift_left` | Shift + left click |
| `shift_right` | Shift + right click |
| `middle` | Middle click |

**Example**:
```yaml
actions:
  left: |-
    tell "You left clicked"
  right: |-
    tell "You right clicked"
    menu close
```
