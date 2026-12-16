---
title: 脚本与高级用法
id: scripting
order: 8
---

# 脚本与高级用法

InterMenu 不仅支持标准的 Kether 脚本，还引入了强大的 JavaScript 执行环境 (`menu-js`)，让您可以像写插件一样编写菜单逻辑。

> JavaScript 可以通过 `Java.type` 调用服务端代码。只运行可信脚本。脚本源码中仅展开可信的 `{node:...}` 和 `@icon@`。玩家输入和 PAPI 变量请通过 `menu-get`、`papi` 或 JS 变量作为数据读取。外部占位符返回的文本不会作为内部表达式再次解析。执行控制台命令前，应核实权限、固定命令名称并限制参数。关闭回调中的物品清理必须同步完成。

## 1. 占位符 (Placeholders)

InterMenu 提供了一些内置占位符，方便在配置中动态获取数据。

### 配置节点占位符
*   **语法**: `{node:path.to.value}`
*   **说明**: 读取当前菜单配置文件中指定路径的值。
*   **示例**:
    *   `{node:title}` - 获取菜单标题。
    *   `{node:icons.A.display.name}` - 获取图标 A 的显示名称。
*   **语法**: `@icon@`
*   **说明**: 读取当前配置物品的节点
  *   **示例**:
      ```yaml
      icons:
        "A":
          display:
            material: "stone"
            lore:
              - "@icon@" # 解析后会显示为 A
      ```
        *   支持嵌套：`{node:icons.@icon@.display.lore}`

### Kether 占位符
*   **语法**: `{kether:script}`
*   **说明**: 在配置文本中执行 Kether，并将结果插入字符串。
    *   现在会自动注入菜单实例，可直接使用 `menu-get` 读取菜单变量。
*   **示例**:
    ```yaml
    icons:
      A:
        display:
          lore:
            - "你的分数：{kether:menu-get score}"
            - "幸运数字：{kether:menu-get luckyNum}"
    ```
---

条件、`{kether:...}` 和 `menu.runKether` 需要即时返回结果。延时动作可以写在 `events.open` 或 `events.post_open` 中。每次 `menu-js` 的变量作用域独立，跨事件共享数据请使用 `menu.setVar` 和 `menu.getVar`；需要跨窗口、跨重启持久化保存变量时，可接入 [InterData](interdata/zh/scripting.md)（详见[生态整合与插件联动](integrations.md)）。

## 2. Kether 基础指令

提供了最基础的菜单控制指令，适合简单的逻辑。

*   **打开菜单**: `menu open <menu_id>`
    *   **打开菜单并预设变量**: `menu open <menu_id> with <key> <value>` (支持重复使用 `with`，值支持任意 kether 表达式)
    *   *示例*: 
        *   `menu open shop with category "weapon"`
        *   `menu open shop with category "weapon" with page 1`
        *   `menu open preview with target (menu-get selected)`
*   **关闭菜单**: `menu close`
*   **重新打开菜单**: `menu reopen` (保持当前变量重新打开当前菜单)
*   **获取标题**: `menu title`

### 刷新与更新 (Kether)

在 Kether 中，`update` 和 `refresh` 操作可以针对整个菜单或单个图标。

*   **`menu update [icon_id]`**: 更新特定图标或所有图标的**显示**（不重新计算条件）。高性能，适用于倒计时数字变化。
    *   *示例 (更新所有)*: `menu update`
    *   *示例 (更新单个)*: `menu update a`
*   **`menu refresh [icon_id]`**: 刷新特定图标或所有图标，**重新计算条件**并更新显示。适用于状态切换（如解锁/上锁）。
    *   *示例 (刷新所有)*: `menu refresh`
    *   *示例 (刷新单个)*: `menu refresh a`

---

### 铁砧输入捕获 (Anvil Input)
*   **语法**: `menu-input <varName> [default <expr>]`
*   **说明**: 关闭当前菜单并打开铁砧界面。玩家在铁砧中输入的文字将存入指定的菜单变量 `<varName>` 中，完成后，继续执行后续kether语句。若要重新打开菜单，请使用 `menu reopen` 会自动重新打开原菜单。
*   **示例**:
    ```yaml
    actions:
      all: |-
        # 捕获输入并存入变量 itemName，默认显示 "请输入名称"
        menu-input itemName default "请输入名称"
    ```

## 3. JavaScript 环境 (menu-js)

对于复杂的逻辑，我们推荐使用 `menu-js`。它允许您直接编写 JavaScript 代码，并能访问丰富的 Java 对象 API。

### 使用方法

使用 `menu-js` (或 `menujs`) 动作包裹您的 JS 代码。

```yaml
actions:
  all: |
    menu-js """
      player.sendMessage("Hello from JS!");
      menu.refresh("A");
    """
```

### 全局注入变量

在任何 `menu-js` 脚本中，您都可以使用以下变量：

| 变量名 | 类型 | 说明 |
| :--- | :--- | :--- |
| `player` | `org.bukkit.entity.Player` | 当前玩家对象 |
| `inventory` | `org.bukkit.inventory.Inventory` | 当前菜单的 Inventory 对象 |
| `menu` | `JSHelper` | 菜单辅助工具类，用于操作菜单显示与逻辑 |
| `config` | `ConfigurationJS` | 配置文件操作类，用于读取菜单配置 |
| *Kether变量* | *Any* | 所有当前的 Kether 变量也会自动注入到 JS 中 |

### API 参考与源码

为了方便菜单使用者查询所有可用方法，我们直接提供了注入对象的完整源代码（包含详细注释）：

*   **[JSHelper (menu)](./scripting-jshelper.md)**: 包含 `menu.update()`, `menu.refresh()`, `menu.runKether()` 等核心方法。
*   **[ConfigurationJS (config)](./scripting-configuration.md)**: 包含 `config.getString()`, `config.getInt()` 等配置读取方法。

> 请点击左侧导航栏的子页面查看详细代码。

---

## 4. 事件与变量注入

在特定的事件回调中，系统会自动注入**事件对象**。

### 点击事件 (Click Event)

*   **注入位置**: `icons.<id>.actions` 和 `events.click`
*   **变量名**: `clickEvent`
*   **类型**: `org.bukkit.event.inventory.InventoryClickEvent`

**JS 使用示例**:

```javascript
menu-js """
  var slot = clickEvent.getSlot();
  var action = clickEvent.getAction();

  if (action.toString() == "PICKUP_ALL") {
      player.sendMessage("你拿起了物品");
  }
"""
```

### 关闭事件 (Close Event)

*   **注入位置**: `events.close`
*   **变量名**: `closeEvent`
*   **类型**: (直接访问 InventoryCloseEvent，具体视实现而定，通常只需关注逻辑)

**JS 使用示例**:

**`returnItems` 方法** (仅在 CloseEventJS 包装类中存在)：
如果您的菜单是类似“铁砧”的功能性菜单，可以在关闭时退还物品。

```yaml
events:
  close: |
    menu-js """
      // 假设 10, 11 是输入槽
      var slots = [10, 11];
      closeEvent.returnItems(slots)
    """
```
