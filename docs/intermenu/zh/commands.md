---
title: 命令
id: commands
order: 3
---

# 命令列表

InterMenu 的主命令为 `/intermenu`，别名为 `/im`。

所有命令都支持 Tab 补全。

> **权限提示**：必须先授予 `intermenu.user`，子命令权限才会生效。

## 检查菜单

- `/im validate [菜单ID]` 检查磁盘上的配置并列出错误，不替换正在运行的菜单。无法预判第三方数据或脚本运行结果。
- `/im list` 列出已加载的菜单。`/im info` 显示活动窗口数和各操作的耗时统计。
- `/im open` 为其他玩家打开需另授 `intermenu.open.others`。使用 `with` 还需 `intermenu.open.arguments`。目标玩家必须满足菜单的 `permission`。

## 基础命令

### 打开菜单
打开指定的菜单。
*   **语法**: `/intermenu open <menu> [player] [with <key> <value> ...]`
*   **参数**:
    *   `<menu>`: 菜单文件名（不含 `.yml`）。
    *   `[player]`: (可选) 目标玩家。如果不填则为执行命令的玩家打开。
    *   `[with <key> <value> ...]`: (可选) 使用 `with` 关键字向菜单传入初始化实例变量。
*   **权限**: `intermenu.open`
*   **示例**:
    *   `/im open main` - 打开 main 菜单。
    *   `/im open shop Notch` - 为玩家 Notch 打开 shop 菜单。
    *   `/im open shop with category weapon` - 打开 shop 菜单，并传入初始变量 `category=weapon`。

### 获取绑定物品
获取某个菜单绑定的物品（用于右键打开菜单的物品）。
*   **语法**: `/intermenu item <menu> <id> [player]`
*   **参数**:
    *   `<menu>`: 菜单文件名。
    *   `<id>`: 绑定物品的索引 ID（从 0 开始）。对应配置中 `bindings.items` 列表的顺序。
    *   `[player]`: (可选) 目标玩家。如果不填则给予执行命令的玩家。
*   **权限**: `intermenu.item`
*   **示例**: `/im item profile 0` - 获取 profile 菜单绑定的第一个物品。

### 重载插件
重载所有配置文件和菜单文件。
*   **语法**: `/intermenu reload`
*   **权限**: `intermenu.reload`
*   **说明**: 配置支持自动重载。使用此命令可立即重读全部配置，失败详情见控制台。

## 命令别名
为了方便使用，您可以直接使用 `/im` 代替 `/intermenu`。
