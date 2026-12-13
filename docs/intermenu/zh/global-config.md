---
title: 全局配置
id: global-config
order: 5
---

# 全局配置 (config.yml)

`config.yml` 文件位于 `plugins/InterMenu/` 目录下，控制插件的整体行为。

> `config.yml` 与 `lang/ch.yml` 或 `lang/en.yml` 支持自动重载；如未生效可执行 `/im reload`。

## 配置详解

```yaml
config-version: 2
language: "ch"  # 内置 ch 和 en
install_examples: false  # 启用时在启动或全局重载时补齐示例，保留已有文件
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
  cooldown_script: ""
  shift_repeat_gap_ms: 90
```

同一窗口中，部分客户端在按住 Shift 和左键时会每刻对同一槽位重复发送快速移动请求。对已配置的图标，若相邻请求间隔小于 `menu.shift_repeat_gap_ms`，只执行第一次的 `events.click` 和图标动作。每个重复请求都会延长这个序列。换槽、普通点击和新窗口不沿用之前的序列。服务端无法识别鼠标松开，极快的手动连点也可能合并。设为 `0` 可关闭。图标的 `cooldown` 仍独立生效。

## 语言文件 (lang/ch.yml 或 lang/en.yml)

`lang/ch.yml` 或 `lang/en.yml` 包含了插件的所有提示消息。您可以根据服务器风格进行修改，支持 `&` 颜色代码和 Hex 颜色（如 `&#FFFFFF`）。

常见修改项：
*   `prefix`: 插件消息前缀。
*   `command.conflict`: 命令冲突提示。
*   `error.*`: 各种错误提示。

保存后自动重载。
