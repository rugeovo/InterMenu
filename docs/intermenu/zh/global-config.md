---
title: 全局配置
id: global-config
order: 5
---

# 全局配置 (config.yml)

`config.yml` 文件位于 `plugins/InterMenu/` 目录下，控制插件的整体行为。

> `config.yml` 与 `lang.yml` 支持自动重载；如未生效可执行 `/im reload`。

## 配置详解

```yaml
# 任务调度配置
task:
  # 最小任务周期（单位：tick，1秒=20tick）
  # 菜单中的定时任务 (task.period) 不能低于此值。
  # 这是一个保护机制，防止恶意或错误的配置导致高频刷新，占用过多服务器 CPU。
  # 默认: 5 (即 0.25秒)
  min_period: 5

# 菜单系统配置
menu:
  # 菜单文件的存放目录名
  # 默认在 plugins/InterMenu/menus/
  # 如果您想整理菜单文件，可以在此目录下创建子文件夹，插件会自动扫描。
  folder: "menus"

  # 默认材质
  # 当图标配置中未指定 material 时，将使用此材质作为占位符。
  # 默认: "STONE"
  default_material: "STONE"
```

## 语言文件 (lang.yml)

`lang.yml` 包含了插件的所有提示消息。您可以根据服务器风格进行修改，支持 `&` 颜色代码和 Hex 颜色（如 `&#FFFFFF`）。

常见修改项：
*   `prefix`: 插件消息前缀。
*   `command.conflict`: 命令冲突提示。
*   `error.*`: 各种错误提示。

修改完成后，使用 `/im reload` 即可生效。
