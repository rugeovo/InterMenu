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

插件使用当前语言的消息文件。修改并保存后会自动重载。启动图标和摘要仅在插件启用时显示一次，执行 `/im reload` 只显示重载结果。

| 配置项 | 用途 |
| --- | --- |
| `colors` | 图标和消息共用的配色。支持 `&` 颜色代码和十六进制颜色，如 `&{#36E6B2}`。 |
| `prefix` | 消息中的 `{prefix}`。可用 `{accent}`、`{text}`、`{muted}`、`{warning}`、`{danger}` 引用配色。 |
| `plugin.banner.*` | 启动摘要中的名称、版本、说明、作者、运行环境、可用菜单数和启动耗时。 |
| `plugin.enabled`、`plugin.enabled_partial` | 启动摘要的最后一行。加载配置时发生错误会使用后者，其中 `{errors}` 表示错误数。 |
| `command.*`、`plugin.reload_*` | 管理命令和重载结果。修改文案时请保留对应的变量。 |

升级会保留已有语言文件，缺少的键会使用同语言的内置值。要使用整套新版文案，请先将当前语言文件移出 `lang/` 留作备份，再执行 `/im reload` 生成新文件。控制台的颜色和图标对齐效果取决于终端的色彩支持和等宽字体。

### 控制台颜色

在 16 色模式下，默认主题用亮青色突出重点，白色显示正文，灰色显示标签。游戏内仍使用原始 RGB 配色。若终端支持真彩色，可以在服务器启动命令的 `-jar` 前加上 `-Dnet.kyori.ansi.colorLevel=truecolor`，重启后即可显示薄荷绿。此选项会影响整个 Paper 控制台。
