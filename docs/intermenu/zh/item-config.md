---
title: 物品配置
id: item-config
order: 7
---

# 物品与图标配置

在 `icons` 节点下，您可以详细定义每个图标的外观、行为以及多状态逻辑。

## 基础结构

一个最简单的图标配置：

```yaml
icons:
  'A': # 对应 layout 中的字符 'A'
    display:
      material: "DIAMOND"
      name: "&b钻石"
```

## 显示属性 (Display)

`display` 节点支持极其丰富的物品属性配置：

### 基础属性
*   `material`: 材质名称 (如 `DIAMOND_SWORD`).
*   `name`: 显示名称.
*   `lore`: 描述列表 (List<String>).
*   `amount`: 数量 (默认 1).
*   `damage`: 耐久度损伤 (Int).
*   `unbreakable`: 是否无法破坏 (Boolean).

### 高级外观
*   `customModelData`: 自定义模型数据，用于资源包材质。
    *   **基础用法 (1.13 - 1.21.3)**: 直接填写整数 ID。
        ```yaml
        customModelData: 1001
        ```
    *   **高级用法 (1.21.4+)**: 使用 `CustomModelData` 组件结构，支持颜色、浮点数、布尔值和字符串列表。
        ```yaml
        customModelData:
          colors: [16711680, 65280] # RGB 整数值列表
          floats: [0.5, 1.2]        # 浮点数列表
          flags: [true, false]      # 布尔值列表
          strings: ["sword_v2"]     # 字符串列表
        ```
*   `itemModel` **(1.21.4+)**: 自定义物品模型，使用命名空间键引用资源包中的模型文件。
    *   格式: `namespace:path`，引用 `/assets/<namespace>/items/<path>.json`。
    *   **注意**: 此属性替代了旧版的 `customModelData` 整数方式，提供更强大的模型系统。
        ```yaml
        itemModel: "minecraft:diamond_sword"
        # 或使用自定义资源包
        itemModel: "mypack:custom_sword"
        ```
*   `shiny`: 是否附魔发光 (Boolean).
*   `color`: 皮革盔甲颜色 (Hex 字符串，如 `#FF0000`).
*   `itemFlags`: 隐藏属性 (List<String>)，如 `[HIDE_ATTRIBUTES, HIDE_ENCHANTS]`.
*   `enchants`: 附魔配置，支持以下两种格式：
    *   **Map 格式 (推荐)**:
        ```yaml
        enchants:
          sharpness: 5
          unbreaking: 3
        ```
    *   **List 格式 (兼容旧版)**:
        ```yaml
        enchants:
          - "sharpness:5"
          - "unbreaking:3"
        ```
*   `hideTooltip` **(1.20.5+)**: 完全隐藏物品的工具提示信息 (Boolean)。
    *   启用后，鼠标悬停时不会显示任何物品信息（包括名称、描述、附魔等）。
        ```yaml
        hideTooltip: true
        ```
*   `tooltipStyle` **(1.21.2+)**: 自定义工具提示的显示样式。
    *   格式: `namespace:style_id`，引用资源包中定义的样式。
        ```yaml
        tooltipStyle: "minecraft:default"
        # 或使用自定义样式
        tooltipStyle: "mypack:custom_style"
        ```
*   `texture`: 头颅纹理配置
    *   `value`: Base64 纹理字符串。
    *   `name`: 玩家名称（如果使用玩家头颅）。

### 文本占位符（name / lore）
*   `@icon@`：当前图标字符。
*   `{node:path}`：读取当前菜单配置路径的值。
*   `{kether:script}`：执行 Kether 脚本并插入结果（支持 `menu-get` 读取菜单变量）。

示例：

```yaml
display:
  lore:
    - "你的分数：{kether:menu-get score}"
    - "幸运数字：{kether:menu-get luckyNum}"
```

### 跨插件物品库 (ItemBase)

InterMenu 内置了对多种热门物品库插件的支持。您可以在 `icons` 配置中使用 `itembase` 属性直接引用这些插件的物品，无需手动配置材质和模型数据。

**支持的物品库清单**：

- [x] **Minecraft (原版材质)**
  - 格式: `minecraft:item_id` (例如 `minecraft:stone`)
- [x] **ItemsAdder**
  - 格式: `itemsadder:namespace:id`
- [x] **Oraxen**
  - 格式: `oraxen:item_id`
- [x] **MythicMobs**
  - 格式: `mythicmobs:id`
- [x] **CraftEngine**
  - 格式: `craftengine:namespace:id`
- [x] **MMOItems**
  - 格式: `mmoitems:TYPE:ID`
- [x] **MythicMobs**
  - 格式: `mythicmobs:ID`
- [x] **CraftEngine**
  - 格式: `craftengine:namespace:item_id`

**使用示例**：

```yaml
icons:
  'A':
    display:
      # 引用 ItemsAdder 的物品
      itembase: "itemsadder:iasurvival:ruby_sword"
      name: "&c红宝石剑"
      lore:
        - "&7覆盖原物品的描述"
    actions:
      all: |-
        menu close

  'B':
    display:
      # 引用 MMOItems 的物品
      itembase: "mmoitems:SWORD:CUTLASS"
```

**注意**：
1.  对应的插件必须已安装并正常运行。
2.  若引用的物品不存在，可能导致图标加载失败或显示异常。
3.  `itembase` 属性优先级高于 `material`，配置了 `itembase` 后 `material` 将被忽略。
4.  无前缀的 `itembase` 会走“后备提供者”，需要其他插件或二次开发注册。

### 目前不会生效的键（已预留）

- `attributeModifiers`
- `potionEffects`
- `potionColor`
- `food`
- `tool`
- `maxStackSize`
- `rarity`

以上键在当前版本中为占位实现，配置后会被忽略。

## 动作配置 (Actions)

`actions` 节点定义点击图标时执行的 Kether 脚本。

| 键 | 触发条件 |
| :--- | :--- |
| `all` | 任何点击方式都会触发（最常用） |
| `left` | 左键点击 |
| `right` | 右键点击 |
| `shift_left` | Shift + 左键 |
| `shift_right` | Shift + 右键 |
| `middle` | 鼠标中键 |

**示例**:
```yaml
actions:
  left: |-
    tell "你左键点击了"
  right: |-
    tell "你右键点击了"
    menu close
```
