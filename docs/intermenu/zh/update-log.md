---
title: 更新日志
id: update-log
order: -1
---

# 更新日志

## 2026-03-15 更新

### 优化与更新 (Optimization & Updates)
*   **文档补全**: 完善了有关 `/intermenu open` 命令携带 `with` 变量的文档说明。
*   **JSHelper API 同步**:
    *   同步更新了 `JSHelper` 的最新 API 列表。
    *   优化 `getSlots` 和 `getItemStacks` 的返回值类型为 `Array`（原为 `List`），以提供更好的 JavaScript 引擎兼容性。
    *   新增 `getCharItems(char)` 方法：获取指定字符位置的所有物品实例。
    *   新增重载方法 `getItemFromBase(dataBase, amount)`：支持在从物品库获取物品时直接指定返回数量。
*   **新增生命周期事件**: 添加了 `postOpen` 事件，在菜单初始 `refresh` 之后执行，允许在界面开启前进行不被覆盖的动态槽位修改。
*   **核心系统**: 接入 bStats 匿名统计服务（Plugin ID 29241）。
*   **物品库支持**: 新增了内置原版 Minecraft 物品提供者 (`registerMinecraft`)，现在可以通过物品库通用格式 `minecraft:item_id` 统一调用原版物品（如 `minecraft:diamond_sword`）。
*   **输入捕获系统**: 新增 `menu-input` 指令，支持通过铁砧界面捕获玩家输入的文字并自动存入菜单变量。
*   **菜单控制增强**: 新增 `menu reopen` 指令，用于在不丢失变量的情况下刷新/重开当前菜单。
*   **全局函数 (Functions)**: 全新支持全局 JavaScript 函数！现在可以在 `plugins/InterMenu/functions/` 下的 `.yml` 文件中编写可复用的 JS 函数。插件会自动编译并将它们挂载到全局 `utils` 对象上，供所有菜单的 `menu-js` 随时调用（例如自带的分页工具函数），支持热重载。

## 2026-03-07 更新

### 脚本与支持更新 (Scripting & Support Updates)
*   **Kether 指令增强**: 
    *   `menu open` 现在支持使用 `with` 关键字在打开菜单时传递变量，并且可以重复使用，支持传递任意 Kether 表达式。例如: `menu open shop with category "weapon" with page 1`。
    *   `menu update` 和 `menu refresh` 动作现在支持传入可选的图标 ID 参数，允许单独更新或刷新特定的图标（例如: `menu update a`，`menu refresh a`），如果不传参数则更新或刷新所有图标。

## 2026-02-23 更新

### 新特性 (Features)
*   **菜单实例变量**:
    *   Kether: `menu-set`, `menu-get`, `menu-del`, `menu-has`。
    *   JavaScript: `menu.setVar/getVar/removeVar/hasVar`。
    *   变量在 open / click / close / task 事件间共享，菜单关闭后清空。
*   **JSHelper**:
    *   新增按槽位更新与刷新：`menu.update(slot)`、`menu.refresh(slot)`。

### 脚本与支持更新 (Scripting & Support Updates)
*   **新增占位符**: `{kether:script}`，用于在配置文本中执行 Kether 并插入结果。
*   **Kether 占位符增强**: `{kether:menu-get <key>}` 可直接读取菜单实例变量（适用于 Lore/Name 等文本）。

## 2026-02-15 更新

### 新特性 (Features)
*   **新增物品库支持**:
    *   **MythicMobs**: 使用 `mythicmobs:ID` 引用。
    *   **CraftEngine**: 使用 `craftengine:namespace:item_id` 引用。
*   **版本支持**: 适配 Minecraft 1.21+ 新特性，支持 `itemModel`, `tooltipStyle`, `hideTooltip` 等属性配置。
    *   **CustomModelData 增强**: 支持 1.21.4+ 组件结构（colors, floats, flags, strings）。
*   **Oraxen 更新**: 引用格式变更为 `oraxen:item_id`。
*   **移除支持**: 移除了对 EcoItems 的支持。

### 脚本与 API (Scripting & API)
*   **JavaScript (menu-js)**:
    *   新增 `menu.getFirstSlot(char)`: 获取指定字符的第一个槽位。
    *   新增 `menu.setCharItem(char, itemStack)`: 动态修改指定字符位置的物品。
    *   新增 `menu.setSlotItem(slot, itemStack)`: 动态修改指定槽位的物品。
    *   新增 `menu.getMenuConfiguration()`: 获取当前菜单配置对象。
    *   新增 `menu.getItemStack(path)`: 从配置路径构建物品。
*   **API**:
    *   新增 `PlaceholderMethods`: 允许注册自定义的带参占位符 (如 `{mycalc:1+1}`)。

### 文档更新 (Documentation)
*   **API 参考文档**:
    *   在“脚本与高级用法”下新增了 **JSHelper (menu)** 和 **ConfigurationJS (config)** 的详细 API 参考页面，直接展示了包含注释的完整源代码。
*   **命令修正**:
    *   修正了 `/intermenu item` 命令的使用说明，明确指出 `<id>` 参数为必填项。