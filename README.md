# InterMenu

一个脚本驱动的 Minecraft 菜单插件。不同于传统菜单插件的静态配置，InterMenu 通过 Kether 和 JavaScript 脚本引擎实现动态逻辑，支持条件显示系统（同一位置根据条件显示不同图标）、热重载（修改配置立即生效）、以及命令和物品的灵活绑定。基于 TabooLib 框架构建，适合需要复杂交互逻辑的服务器。

## 功能特性

- **配置化菜单** - 通过 YAML 配置文件创建箱子 GUI
- **多种绑定方式** - 支持命令绑定和物品绑定来打开菜单
- **脚本支持** - 集成 Kether 和 JavaScript 脚本引擎
- **条件显示** - 基于条件动态显示不同的图标
- **PlaceholderAPI** - 完整支持 PAPI 变量
- **热重载** - 修改配置文件后自动重载

## 快速开始

### 安装

1. 下载插件 jar 文件
2. 放入服务器的 `plugins` 目录
3. 重启服务器

### 创建第一个菜单

在 `plugins/InterMenu/menus/` 目录下创建 `example.yml`：

```yaml
title: "示例菜单"
layout:
  - "#########"
  - "#@@@@@@@#"
  - "#########"

# 绑定命令打开菜单
bindings:
  commands:
    - 'menu'
icons:
  "#":
    display:
      material: DIAMOND
      name: "&b钻石"
      lore:
        - "&7点击获取奖励"
    actions:
      all: |-
        tell 你获得了奖励！
        give diamond 1

  "@":
    display:
      material: GRAY_STAINED_GLASS_PANE
      name: " "
```

保存后输入 `/menu` 即可打开菜单。

## 配置说明

### 菜单结构

```yaml
title: "菜单标题"           # 菜单显示的标题
layout:                     # 菜单布局（每个字符代表一个图标）
  - "xxxxxxxxx"
  - "x       x"
  - "xxxxxxxxx"

bindings:                   # 菜单绑定
  commands:                 # 命令绑定
    - 'cmd1'
    - 'cmd2'
  items:                    # 物品绑定
    - display:
        material: STONE
        name: "&6石头"

events:                     # 菜单事件（Kether 脚本）
  open: |-                  # 打开时触发
    tell 菜单已打开
  close: |-                 # 关闭时触发
    tell 菜单已关闭
  click: |-                 # 点击时触发
    tell 你点击了菜单

icons:                      # 图标配置
  "x":                      # 对应 layout 中的字符
    display:                # 物品显示
      material: DIAMOND_SWORD
      amount: 1
      name: "&6传奇之剑"
      lore:
        - "&7攻击力: &c+10"
      customModelData: 1001
      unbreakable: true
      enchants:
        sharpness: 5
      shiny: true           # 附魔光效
    actions:                # 点击动作（Kether 脚本）
      all: |-               # 所有点击
        tell 你点击了图标
      left: |-              # 左键
        tell 左键点击
      right: |-             # 右键
        tell 右键点击
```

### 条件显示（子图标）

```yaml
icons:
  "x":
    display:
      material: STONE
      name: "默认显示"
    icons:                  # 子图标配置
      0:                    # 优先级（数字越大优先级越高）
        condition: "check papi %player_level% >= 10"
        display:
          material: DIAMOND
          name: "&a你的等级 >= 10"
      1:
        condition: "check papi %player_name% == ruge"
        display:
          material: EMERALD
          name: "&b欢迎 ruge"
        actions:
          all: |-
            tell 你是管理员
```

### Kether 脚本示例

```yaml
actions:
  all: |-
    # 发送消息
    tell "你好！"

    # 给予物品
    give diamond 10

    # 执行命令
    command "say 你好"

    # 条件判断
    if check papi %player_level% >= 10 then {
      tell "你的等级足够高"
    }

    # 关闭菜单
    close
```

## 配置文件

### config.yml

```yaml
task:
  min_period: 5             # 最小任务周期（tick）

menu:
  folder: "menus"           # 菜单配置文件夹
  default_material: "STONE" # 默认材质
```

### 语言与重载

`language: "ch"` 使用 `lang/ch.yml`，`language: "en"` 使用 `lang/en.yml`。菜单 ID 为不含扩展名的文件名，放在不同子目录也要保持唯一。

保存菜单和函数的 `.yml` 文件后会自动重载，命令绑定会同步更新。重载时解析失败的文件会保留最近一次成功加载的版本，具体路径和原因可查控制台。使用 `/im reload` 可重新读取全部配置。

`menu-js` 每次执行都有独立作用域。跨事件的数据请用 `menu.setVar` 和 `menu.getVar`。条件、`{kether:...}` 和 `menu.runKether` 需要即时结果，延时逻辑应放在菜单事件中。

## 构建

使用 JDK 21 和仓库中的 Gradle Wrapper。系统无需安装 Gradle。首次构建需要下载依赖。Windows 下使用 `.\gradlew.bat` 替代 `./gradlew`。

```bash
./gradlew test
./gradlew clean build
```

插件产物在 `build/libs/`，测试报告在 `build/reports/tests/test/index.html`。开发前请阅读 [架构、兼容性与服务端验证](docs/architecture.md)。

### 构建开发版本

开发版本包含 TabooLib 本体，用于开发者使用，但不可运行。

```bash
./gradlew taboolibBuildApi -PDeleteCode
```

> 参数 `-PDeleteCode` 表示移除所有逻辑代码以减少体积。

## 依赖

- Bukkit 系服务端，版本说明见[安装文档](docs/intermenu/zh/install.md)
- TabooLib 6.5.0-816d13a（由构建插件管理）
- PlaceholderAPI（可选）

## 许可证

本项目采用 [LICENSE](LICENSE) 中规定的许可证。
