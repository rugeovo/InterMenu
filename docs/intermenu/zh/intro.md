---
title: 简介
id: intro
order: 0
---

# 简介

![InterMenu 海报](../poster.png)

**InterMenu** 是一个功能强大且高度可定制的 Minecraft 菜单插件。它专为现代服务器设计，结合了直观的 YAML 配置与强大的脚本能力（Kether & JavaScript），让您可以创建从简单的传送菜单到复杂的动态交互界面的任何内容。

## 核心特性

*   **极速构建**: 使用直观的字符画布局 (`layout`) 快速设计菜单界面。
*   **多状态图标**: 支持单个图标拥有多个状态（子图标），根据条件（权限、变量等）动态切换显示内容和动作。
*   **脚本驱动**:
    *   **Kether**: 内置 Kether 脚本支持，用于条件判断和基础动作。
    *   **JavaScript**: 完整的 JS 环境 (`menu-js`)，可访问 Bukkit API，实现无限可能的复杂逻辑。
*   **丰富的物品支持**:
    *   当前支持 Paper 1.21.4 和 Java 21。
    *   内置 **ItemsAdder**, **Oraxen**, **MMOItems**, **MythicMobs**, **CraftEngine** 支持，直接引用外部物品库。
    *   支持 1.21+ 新特性：`itemModel`, `tooltipStyle`, `hideTooltip` 等。
*   **灵活绑定**: 支持通过命令或特定物品（右键）打开菜单。
*   **高性能**: 支持异步任务刷新菜单，内置文件监听器实现配置热重载。
*   **占位符支持**: 深度集成 PlaceholderAPI，并提供 `{node:path}` 等内置占位符方便读取配置。

## 为什么选择 InterMenu?

与其他菜单插件相比，InterMenu 的优势在于：

1.  **逻辑与显示分离**: 通过子图标系统，您不需要为同一个位置写复杂的判断逻辑来切换显示，只需定义不同的状态即可。
2.  **开发者友好**: 提供了 `menu-js` 环境，让熟悉编程的服主/开发者可以直接写代码控制菜单，不再受限于简单的配置项。
3.  **版本范围**　在 Paper 1.21.4 上支持组件化物品配置。资源包贴图和字体请在相同版本的图形客户端验证。

## 配套生态插件

InterMenu 可作为统一界面枢纽，与以下配套插件配合使用（完整衔接说明见[生态整合与插件联动](integrations.md)）：

*   **[InterData](interdata/zh/intro.md)**：通过占位符、Kether 与 `menu-js` 持久化玩家积分、全服开关和防重复领取标记。
*   **[OnlineTime](onlinetime/zh/intro.md)**：在菜单中展示玩家今日在线时长并判定领奖条件。
*   **[BiliOneKeyReward](bilionekeyreward/zh/intro.md)**：底层扫码登录界面由 InterMenu API v1 驱动，同时支持在自定义菜单中接入三连领奖入口。
