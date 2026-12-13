---
title: 安装与快速开始
id: install
order: 1
---

# 安装与快速开始

本章将指导您如何安装 InterMenu 插件并创建您的第一个菜单。

## 环境要求

仅支持 **Paper 1.21.4 和 Java 21**。未适配 Folia。首次启动可能需要联网下载 TabooLib 运行库。

基础菜单无需其他插件。启动后用 `/imenu` 打开主菜单，用 `/im validate` 检查配置。设置 `install_examples: true` 后，启动、重载全局配置或执行 `/im reload` 时会补齐缺失的示例菜单和函数，保留已有文件。安装后可设回 `false`，避免下次重载时恢复已删除的示例。商店示例需要 Vault 和经济提供方。

## 可选依赖（按需安装）

*   **PlaceholderAPI**：用于解析 `%player_name%` 等占位符。
*   **ItemsAdder / MMOItems / MythicMobs / Oraxen / CraftEngine**：用于 `itembase` 物品库引用。

## 安装步骤

1.  **下载**: 获取 `InterMenu.jar` 文件。
2.  **安装**: 将 jar 文件放入服务器的 `plugins` 文件夹中。
3.  **启动**: 启动或重启服务器。
4.  运行 `/imenu`，确认菜单可打开和关闭。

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
