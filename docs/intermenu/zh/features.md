---
title: 功能特性
id: features
order: 2
---

# 功能特性详解

InterMenu 不仅仅是一个菜单插件，更是一个强大的 GUI 构建框架。

## 1. 强大的脚本引擎 (Kether & JavaScript)

InterMenu 深度集成了 Kether 脚本语言和 JavaScript 环境。
*   **全功能脚本**: 支持变量 (`set`)、条件判断 (`if`, `check`)、循环 (`foreach`)、数学运算等。
*   **JavaScript 扩展**: 通过 `menu-js` 指令，您可以编写任意复杂的 JavaScript 逻辑，并直接调用 Java API。
*   **上下文感知**: 在点击事件中自动注入 `clickEvent`，在关闭事件中注入 `closeEvent`，让您可以直接操作 Bukkit 原生事件对象。
*   **菜单实例变量**: 支持 `menu-set/menu-get/menu-del/menu-has`，并可在 JS 中用 `menu.setVar/getVar` 读写。

## 2. 动态图标系统

图标不再是静态的死物。
*   **多状态图标 (Sub-icons)**: 一个图标键（如 'A'）可以定义多个子图标，每个子图标带有 `condition`（条件）。插件会根据条件优先级，自动选择第一个满足条件的子图标进行显示和响应。
*   **动态刷新**:
    *   **Update**: 仅刷新图标显示（例如物品数量变化、Lore 变化），不重新计算条件。
    *   **Refresh**: 重新计算所有条件，可能会切换到另一个子图标状态（例如从“未解锁”图标变为“已解锁”图标）。

## 3. 灵活的布局

*   **字符画布局**: 使用 `layout` 列表，通过字符画直观地绘制菜单界面。
*   **任意大小**: 支持 1-6 行菜单（9x1 到 9x6）。
*   **自动填充**: 未定义的字符位置自动留空，定义的字符自动填充对应的图标。

## 4. 智能文件监听

*   **热重载**: 修改菜单 `.yml` 文件后，插件会自动检测变化并重载该菜单，无需重启服务器或手动输入重载命令。
*   **即时反馈**: 开发调试菜单时效率倍增。

## 5. 丰富的绑定机制

*   **命令绑定**: 可以将菜单绑定到一个或多个自定义命令（如 `/menu`, `/shop`），玩家输入命令即可打开。
*   **物品绑定**: 可以将菜单绑定到特定物品上，玩家右键使用该物品即可打开菜单。

## 6. 全面的物品库支持

原生支持引用第三方物品库的物品作为图标：
*   **ItemsAdder**: `itemsadder:namespace:id`
*   **Oraxen**: `oraxen:item_id`
*   **MMOItems**: `mmoitems:TYPE:ID`
*   **MythicMobs**: `mythicmobs:ID`
*   **CraftEngine**: `craftengine:namespace:item_id`
*   **Base64**: 如需使用请注册自定义提供者（当前未内置 `serialized/base64` 前缀）。

## 7. 开发者友好

*   **API 开放**: 提供简单的 API 接口供其他插件调用，例如注册自定义物品库或占位符。
*   **事件系统**: 基于 Bukkit 标准事件系统，易于监听和扩展。
