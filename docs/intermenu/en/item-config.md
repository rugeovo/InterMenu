---
title: Item Configuration
id: item-config
order: 7
---

# Item & Icon Configuration

Under the `icons` node, you can define in detail the appearance, behavior, and multi-state logic of each icon.

## Basic Structure

The simplest icon configuration:

```yaml
icons:
  'A': # Corresponds to the character 'A' in the layout
    display:
      material: "DIAMOND"
      name: "&bDiamond"
```

## Display Properties (Display)

The `display` node supports an extensive range of item attribute configurations:

### Basic Properties
*   `material`: Material name (e.g., `DIAMOND_SWORD`).
*   `name`: Display name.
*   `lore`: Description list (`List<String>`).
*   `amount`: Quantity (default 1).
*   `damage`: Durability damage (`Int`).
*   `unbreakable`: Whether the item is unbreakable (`Boolean`).

### Advanced Appearance
*   `customModelData`: Custom model data for resource pack textures.
    *   **Basic usage (1.13 – 1.21.3)**: Enter an integer ID directly.
        ```yaml
        customModelData: 1001
        ```
    *   **Advanced usage (1.21.4+)**: Use the `CustomModelData` component structure, supporting color, float, boolean, and string lists.
        ```yaml
        customModelData:
          colors: [16711680, 65280] # List of RGB integer values
          floats: [0.5, 1.2]        # List of floats
          flags: [true, false]      # List of booleans
          strings: ["sword_v2"]     # List of strings
        ```
*   `itemModel` **(1.21.4+)**: Custom item model, referencing a model file in the resource pack using a namespaced key.
    *   Format: `namespace:path`, referencing `/assets/<namespace>/items/<path>.json`.
    *   **Note**: This replaces the legacy `customModelData` integer approach and provides a more powerful model system.
        ```yaml
        itemModel: "minecraft:diamond_sword"
        # Or use a custom resource pack
        itemModel: "mypack:custom_sword"
        ```
*   `shiny`: Whether the item has an enchantment glow (`Boolean`).
*   `color`: Leather armor color (Hex string, e.g., `#FF0000`).
*   `itemFlags`: Hidden attributes (`List<String>`), e.g., `[HIDE_ATTRIBUTES, HIDE_ENCHANTS]`.
*   `enchants`: Enchantments configuration, supporting the following two formats:
    *   **Map Format (Recommended)**:
        ```yaml
        enchants:
          sharpness: 5
          unbreaking: 3
        ```
    *   **List Format (Legacy Compatibility)**:
        ```yaml
        enchants:
          - "sharpness:5"
          - "unbreaking:3"
        ```
*   `hideTooltip` **(1.20.5+)**: Completely hides the item's tooltip (`Boolean`).
    *   When enabled, no item information (name, lore, enchantments, etc.) is shown on hover.
        ```yaml
        hideTooltip: true
        ```
*   `tooltipStyle` **(1.21.2+)**: Customizes the display style of the item tooltip.
    *   Format: `namespace:style_id`, referencing a style defined in the resource pack.
        ```yaml
        tooltipStyle: "minecraft:default"
        # Or use a custom style
        tooltipStyle: "mypack:custom_style"
        ```
*   `texture`: Skull texture configuration.
    *   `value`: Base64 texture string.
    *   `name`: Player name (if using a player head).

### Text Placeholders (name / lore)
*   `@icon@`: The current icon character.
*   `{node:path}`: Reads the value at the specified path in the current menu config.
*   `{kether:script}`: Executes a Kether script and inserts the result (supports `menu-get` to read menu variables).

Example:

```yaml
display:
  lore:
    - "Your score: {kether:menu-get score}"
    - "Lucky number: {kether:menu-get luckyNum}"
```

### Cross-Plugin Item Library (ItemBase)

InterMenu has built-in support for several popular item library plugins. You can use the `itembase` attribute in `icons` config to directly reference items from these plugins, without manually configuring materials or model data.

**Supported Item Libraries**:

- [x] **Minecraft (Vanilla)**
  - Format: `minecraft:item_id` (e.g., `minecraft:stone`)
- [x] **ItemsAdder**
  - Format: `itemsadder:namespace:id`
- [x] **Oraxen**
  - Format: `oraxen:item_id`
- [x] **MythicMobs**
  - Format: `mythicmobs:id`
- [x] **CraftEngine**
  - Format: `craftengine:namespace:id`
- [x] **MMOItems**
  - Format: `mmoitems:TYPE:ID`

**Usage Example**:

```yaml
icons:
  'A':
    display:
      # Reference an ItemsAdder item
      itembase: "itemsadder:iasurvival:ruby_sword"
      name: "&cRuby Sword"
      lore:
        - "&7Overrides the original item's lore"
    actions:
      all: |-
        menu close

  'B':
    display:
      # Reference an MMOItems item
      itembase: "mmoitems:SWORD:CUTLASS"
```

**Notes**:
1.  The corresponding plugin must be installed and running properly.
2.  If the referenced item does not exist, the icon may fail to load or display abnormally.
3.  The `itembase` attribute takes priority over `material`; if `itembase` is set, `material` is ignored.
4.  An `itembase` without a prefix goes through the "fallback provider" and requires another plugin or custom development to register.

### Currently Non-Functional Keys (Reserved)

- `attributeModifiers`
- `potionEffects`
- `potionColor`
- `food`
- `tool`
- `maxStackSize`
- `rarity`

These keys are placeholder implementations in the current version and are ignored when configured.

## Action Configuration (Actions)

The `actions` node defines the Kether script to execute when an icon is clicked.

| Key | Trigger Condition |
| :--- | :--- |
| `all` | Any click type (most commonly used) |
| `left` | Left click |
| `right` | Right click |
| `shift_left` | Shift + Left click |
| `shift_right` | Shift + Right click |
| `middle` | Middle mouse button |

**Example**:
```yaml
actions:
  left: |-
    tell "You left-clicked"
  right: |-
    tell "You right-clicked"
    menu close
```
