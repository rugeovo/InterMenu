---
title: 安装与快速开始
id: install
order: 1
---

# 安装与快速开始

本章将指导您如何安装 InterMenu 插件并创建您的第一个菜单。

## 环境要求

*   **服务端核心**: Spigot, Paper, Purpur 等主流服务端。
*   **游戏版本**: 1.16+ (推荐 1.21+ 以获得最佳体验)。
*   **Java 版本**: Java 8+ (推荐 Java 21)。
*   **前置插件**: **无** (本插件基于 TabooLib，已内置所有必要依赖)。

## 可选依赖（按需安装）

*   **PlaceholderAPI**：用于解析 `%player_name%` 等占位符。
*   **ItemsAdder / MMOItems / MythicMobs / Oraxen / CraftEngine**：用于 `itembase` 物品库引用。

## 安装步骤

1.  **下载**: 获取 `InterMenu.jar` 文件。
2.  **安装**: 将 jar 文件放入服务器的 `plugins` 文件夹中。
3.  **启动**: 启动或重启服务器。
4.  **验证**: 控制台看到 `InterMenu 启动完成！` 字样，说明安装成功。

## 快速开始：您的第一个菜单

插件启动后，会自动在 `plugins/InterMenu/menus/` 目录下生成示例菜单文件。我们来创建一个简单的 `hello.yml`：

1.  在 `plugins/InterMenu/menus/` 目录下新建文件 `hello.yml`。
2.  写入以下内容：

```yaml
title: "我的第一个菜单"
layout:
  - "#########"
  - "#   A   #"
  - "#########"

icons:
  '#':
    display:
      material: "GRAY_STAINED_GLASS_PANE"
      name: "&7边框"
  'A':
    display:
      material: "DIAMOND"
      name: "&b点击我"
      lore:
        - "&7这是一次神奇的点击"
    actions:
      all: |-
        tell "Hello, InterMenu!"
        menu close
```
3.  新增菜单文件会自动载入。若没有生效，使用 `/intermenu reload` 并查看控制台日志。
4.  在游戏内输入 `/intermenu open hello` (或者 `/im open hello`)。
5.  您应该能看到一个带有钻石图标的菜单。点击钻石，您将收到消息 "Hello, InterMenu!" 并关闭菜单。

恭喜！您已经成功创建并运行了第一个 InterMenu 菜单。
