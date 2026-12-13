# InterMenu

面向高级服主的 Paper 1.21.4 菜单框架。用 YAML 定义箱子布局，用 Kether 和 JavaScript 编写交互逻辑。支持条件显示、命令和物品绑定、文件热重载以及 Java API。

## 功能特性

- **配置化菜单** - 通过 YAML 配置文件创建箱子 GUI
- **多种绑定方式** - 支持命令绑定和物品绑定来打开菜单
- **脚本支持** - 集成 Kether 和 JavaScript 脚本引擎
- **条件显示** - 基于条件动态显示不同的图标
- **PlaceholderAPI** - 安装后可在显示文本中使用 PAPI 变量
- **热重载** - 修改配置文件后自动重载

## 快速开始

支持 **Paper 1.21.4、Java 21**。首次启动可能下载 TabooLib 运行库。把主插件 JAR 放进 `plugins/`，启动后输入 `/imenu`。首次安装仅生成主菜单和交互示例，无需经济插件。

> **脚本信任边界**　JavaScript 可以使用 `Java.type` 调用服务端代码。只安装来源可信、经服主审核的脚本。限制菜单目录和函数目录的写入权限。玩家输入与外部占位符返回值应作为数据传递，避免拼接进脚本或高权限命令。

在 `plugins/InterMenu/menus/hello.yml` 中保存以下内容，输入 `/hello`。

```yaml
title: "&3示例菜单"
layout: ["    A    "]
bindings:
  commands: [hello]
icons:
  A:
    cooldown: 0.5
    prevent-reentry: true
    display:
      material: PAPER
      name: "&b点我"
    actions:
      left: 'tell "你好，InterMenu！"'
```

管理员可运行 `/im validate` 检查磁盘上的菜单和函数、`/im list` 查看已发布菜单、`/im info` 查看活动窗口数量和耗时、`/im reload` 重新加载配置。命令、物品、脚本和 API 打开都检查目标玩家的菜单 `permission`。只为可信管理员授权 `intermenu.open.others` 和 `intermenu.open.arguments`。

### 升级及示例

- 顶栏默认锁定。输入格必须显式配置 `interaction.input-slots`。关闭时框架归还剩余输入物品。不要再手动复制一份物品给玩家。
- `on-reload` 默认 `keep`，可选 `close`、`reopen`。旧脚本依赖重新打开时，需要明确设置 `reopen`。删除菜单或更改访问权限会关闭旧窗口。
- 内部表达式只从可信模板解析。脚本中保留 `{node:...}` 读取可信配置，动态值使用 `menu-get`、`papi` 或 JS 绑定变量。
- 完整演示位于 `src/main/resources/defaults/{ch,en}/`。设置 `install_examples: true` 后，启动、重载全局配置或执行 `/im reload` 时会补齐缺失的示例菜单和函数，保留已有文件。安装后可设回 `false`，避免下次重载时恢复已删除的示例。已有服请从同一版本配套合并菜单与函数，尤其是交易菜单。商店依赖 Vault 及经济提供方，黄玉示例使用 CraftEngine。
- 默认语言为 `ch`，可改为 `en`。切换语言不会重写已有菜单。详细说明见[迁移指南](docs/architecture.md)、[菜单配置](docs/intermenu/zh/menu-config.md)和[权限节点](docs/intermenu/zh/perms.md)。

### 统计

插件集成 bStats，包含在线人数统计。服主可在 `plugins/bStats/config.yml` 中设置 `enabled: false` 并重启。详见[统计说明](https://bstats.org/docs/server-owners)。

## 第三方插件接入

通过 Bukkit 服务 `github.rugeovo.intermenu.api.InterMenuAPI` 查询和打开菜单、操作当前会话、注册内存菜单、物品来源与占位符。API v1 支持 Java 和 Kotlin。

- 服务端安装 `build/libs/InterMenu-1.0-SNAPSHOT.jar`。
- 开发时通过 `./gradlew apiJar` 生成 `build/api/InterMenu-1.0-SNAPSHOT-api.jar`，在接入项目中使用 `compileOnly`。请勿将 API JAR 装入服务器或打包进接入插件。
- 参阅[中文 API 文档](docs/intermenu/zh/api.md)、[English API guide](docs/intermenu/en/api.md) 和 [Java 计数器示例](examples/api-plugin/README.md)。

## 项目目录

插件代码位于 `src/main/kotlin/github/rugeovo/intermenu/`，测试按相同包路径放在 `src/test/kotlin/`。每个源码文件只负责一个主题。新增功能前可查阅[目录规划与职责分工](docs/architecture.md#目录规划)，了解配置重载、菜单会话、脚本和物品各自的入口。

默认配置放在 `src/main/resources/`，独立示例放在 `examples/`，Paper 实机测试见 [e2e](e2e/README.md)。生成的插件、测试服与报告均放在 `build/`。

## 构建

使用 JDK 21 和仓库中的 Gradle Wrapper。系统无需安装 Gradle。首次构建需要下载依赖。Windows 下使用 `.\gradlew.bat` 替代 `./gradlew`。

```bash
./gradlew test
./gradlew build
```

插件产物在 `build/libs/`，测试报告在 `build/reports/tests/test/index.html`。`build/distributions/` 中的 ZIP 提供主插件、开发 API、示例和中英文文档。也可运行 `./gradlew distributionZip` 单独打包。详见[安装指南](INSTALL.md)。开发前请阅读 [架构、兼容性与服务端验证](docs/architecture.md)。

### 构建含框架的开发版本

调试内部实现时可生成含 TabooLib 的开发版本。该产物不可运行。第三方接入请使用上方的 `apiJar` 任务。

```bash
./gradlew taboolibBuildApi -PDeleteCode
```

> 参数 `-PDeleteCode` 表示移除所有逻辑代码以减少体积。

## 依赖

- Paper 1.21.4，版本说明见[安装文档](docs/intermenu/zh/install.md)
- TabooLib 6.5.0-3d05d45（由构建插件管理）
- PlaceholderAPI（可选）

## 许可证

本项目原创部分采用 [CC0 1.0](LICENSE)。第三方依赖与统计组件见 [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md)。
