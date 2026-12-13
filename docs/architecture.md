# InterMenu 开发与迁移指南

## 目录规划

生产代码以 `src/main/kotlin/github/rugeovo/intermenu/` 为根。先根据变更涉及的功能找目录，再选择文件。比如调整按钮冷却只需要看 `menu/click/`，增加物品库只需要看 `item/provider/`。

| 目录 | 主要职责和入口 |
| --- | --- |
| 根目录 | `InterMenu.kt` 启停插件，注册默认占位符和统计。 |
| `integration/` | Bukkit 服务实现、会话句柄、事件分发和按插件管理的扩展。公开接口放在对应 Java 根目录的 `api/` 下。 |
| `command/`、`listener/` | `UserCommand` 汇总子命令，每个子命令独立实现。动态命令归 `DynamicCommandRegistry`，玩家物品交互归 `ItemBindingListener`。 |
| `config/` | 全局配置、铁砧配置和语言消息。`FileWatcher` 管理轮询和监听服务的启停。 |
| `config/watch/`、`config/yaml/` | 前者合并文件系统事件，后者读取 YAML 并保留各文件最近一次成功加载的版本。 |
| `config/reload/` | `ReloadScope` 判断受影响的文件，`ConfigReloader` 按依赖顺序调度，`ReloadFailures` 统计失败。 |
| `config/function/`、`config/util/` | 前者加载函数目录，后者管理内置语言资源和示例释放。 |
| `menu/data/`、`menu/parser/` | 菜单模型和 Map 解析。解析器独立于 Bukkit，图标、绑定分别校验。 |
| `menu/loading/` | `MenuLoader` 从单个文件生成可用菜单，`MenuReloader` 协调批量发布、更新命令和刷新窗口。 |
| `menu/`、`menu/session/` | `MenuConfig` 维护只读快照，`ChestMenu` 管理单次打开和关闭。会话目录负责窗口、周期任务、待打开请求和在看菜单的玩家。 |
| `menu/click/`、`menu/render/`、`menu/input/` | 分别负责点击与冷却、图标绘制与槽位状态、铁砧输入与窗口切换。 |
| `menu/script/`、`menu/placeholder/` | 前者提供会话脚本上下文和求值，后者独立管理上下文、文本解析和方法注册。 |
| `kether/`、`javascript/` | Kether 动作和 JavaScript 运行时。`JSHelper` 保持脚本入口稳定，槽位和物品操作分别由 `MenuSlotsJS` 和 `MenuItemsJS` 实现。 |
| `item/`、`item/meta/`、`item/provider/` | 物品构建与编解码、版本相关属性、物品库注册与各插件适配。 |
| `platform/` | 服务器线程、玩家窗口访问和 PlaceholderAPI 接入。 |
| `metrics/` | Kotlin 目录只保留旧物品 API 的兼容入口。Java 目录的 `Metrics.java` 是 bStats 提供的完整源码，保持原样。 |

### 公共 API 边界

- `src/main/java/github/rugeovo/intermenu/api/` 是 v1 的 Java 契约。公开签名只依赖 JDK、Bukkit 和同一 API 的类型。每个事件拥有独立的 HandlerList。接入说明见[开发者 API](intermenu/zh/api.md)。
- `apiJar` 只打包契约，运行时由插件主 JAR 提供相同类型。`ApiSignatureTest` 对照 `src/test/resources/api/v1.txt` 校验已发布成员。新增公共方法时同步补入基线，兼容版本保留旧签名。
- `MenuCatalog` 合并文件和内存菜单，`MenuOpening` 跟踪每次请求的终态。命令、脚本、物品和插件调用共用会话流程。关闭注册句柄或停用所属插件时移除扩展。
- `check` 使用独立的 Java 编译路径构建 `examples/api-plugin/` 与 `e2e/api-probe/`。这两个接入方只能看到 Bukkit 和 API JAR。隔离服测试通过 `-PapiTest` 加载它们。

### 新增代码时

- 一个文件只处理一个职责。顶层主类型和文件同名，仅供它使用的私有方法或嵌套状态可以留在同一文件。纯函数文件以所处理的业务命名。入口类负责调用，具体规则放回对应功能目录。
- 新增物品库时，在 `item/provider/` 单独创建适配文件，在 `BuiltinProviders.kt` 登记。新增占位符时，实现 `menu/placeholder/method/` 下的独立方法，在 `InterMenu.onEnable` 注册。
- 测试与生产代码使用对应包路径。跨模块的默认资源测试放在 `src/test/kotlin/github/rugeovo/intermenu/defaults/`。目录约束由 `architecture/KotlinLayoutTest.kt` 检查，按顶格声明识别主类型。业务职责边界仍需在评审时确认。
- 随插件发布的默认配置放在 `src/main/resources/defaults/{ch,en}/`，两种语言保持相同结构。独立资源包和演示放在 `examples/`。中英文使用文档放在 `docs/intermenu/{zh,en}/`。
- [Paper 回归测试](../e2e/README.md)的测试环境代码在 `e2e/support/`，交互场景在 `e2e/scenarios/`。构建输出、隔离服和报告在 `build/`，执行 `clean` 会清空它们。

## 从文件到点击

以 `menus/shop/shop.yml` 为例。文件名决定菜单 ID `shop`，`bindings.commands` 中的 `shop` 让玩家可以用 `/shop` 打开它。

1. `DirectoryWatcher` 使用 NIO 监听目录。TabooLib 的同步任务每 3 tick 非阻塞轮询一次，合并连续保存事件。新增目录和监听队列溢出会触发目录重扫。插件停用时关闭监听服务。
2. `YamlDirectory` 按相对路径排序，保留每个文件最近一次成功解析的值。重复 ID 优先保留现有文件，首次加载时选择路径排在前面的文件。无效的新文件跳过，删除则移除。单个坏文件不会阻止其他文件更新。
3. `MenuParser` 接收普通 Map，检查布局、图标、优先级和冷却。`MenuDefinition` 预计算字符与槽位的关系。`MenuLoader` 构建绑定物品，`MenuConfig` 一次性发布菜单及物品索引。原始配置和菜单定义随同一个版本传入会话。
4. `DynamicCommandRegistry` 注册新命令，移除已删除绑定的路由。同名命令恢复时复用入口，插件关闭时由平台注销。执行时按 ID 查找当前菜单。命令重名时，按菜单加载顺序保留首个绑定，控制台记录冲突。物品交互先按材质索引，再进行 `isSimilar` 比较。
5. 每次打开创建一个 `ChestMenu`。初始化变量之后解析标题，依次执行 `open`、图标刷新、`post_open`、展示窗口、启动周期任务。打开逻辑返回未完成的 Future 时，后续步骤在完成后继续。若玩家退出、切换窗口或再次请求打开，旧请求不能覆盖新窗口。
6. `IconRenderer` 选择优先级最高且条件为真的子图标。`SlotStates` 记录各槽位的显示与动作，单槽位刷新不会改动其他同字符槽位。冷却仍按会话内的图标字符共享。顶栏默认锁定，只有明确声明的输入格可以存放物品。下方背包不会触发菜单点击事件。
7. 关闭窗口会取消周期任务。铁砧输入保留变量，确认后覆盖目标变量，取消则不修改。需要回到原菜单时，在 `menu-input` 后写 `menu reopen`。

## 脚本边界

- `MenuScripts` 统一注入会话、配置、库存和事件变量。嵌套占位符调用完成或抛错后恢复外层上下文。
- `events.open` 和 `events.post_open` 可以等待异步动作。条件、文本占位符和 `menu.runKether` 必须同步返回。未完成的条件按不匹配处理，占位符回退为空字符串，错误写入控制台。
- Nashorn 每次执行使用新的绑定，`utils` 函数在该作用域内创建。共享函数文件宜只声明函数，顶层语句会在每次调用时执行。只加载可信管理员编写的脚本，脚本可以通过 `Java.type` 调用服务端代码。
- 编译缓存按完整脚本文本索引，最多保留 256 项。函数文件语法检查失败时保留该文件上一版，合并后的函数库也要通过编译才能替换。运行时异常、缺失的第三方物品和 Kether 语法错误不属于 YAML 校验范围。

## 配置版本 2 的迁移

1. 备份 `plugins/InterMenu`。已有配置不会被覆盖。先在测试服升级，逐个检查菜单，不要把整套新示例覆盖到已有目录。
2. 为合成、回收和祛魔等存放真实物品的格子显式声明 `interaction.input-slots`。这包括可取出的产物槽。输入字符必须在布局出现且不能同时定义图标。关闭时 `closeEvent.returnItems` 会先清空格子再归还物品，框架最后处理未归还的输入格。关闭清理应立即完成。铁砧切换也会退还输入格物品。
3. 需要重载后立即更新窗口的菜单设置 `on-reload: reopen`。定时脚本连续失败三次会停止。`keep` 保留菜单定义与当前状态，函数库仍会全局更新。回调内的开关窗口、铁砧和标题更新延至下一 tick，API 调用方需等待返回的 Future。
4. 给予其他玩家打开权限或允许命令传入参数时，应单独授权。普通菜单可直接绑定命令。动态条件应使用 `click-condition` 在执行前校验。脚本源码禁止动态方法替换，仅保留可信配置的 `{node:...}` 与 `@icon@`。
5. 从同一语言版本配套迁移 `menus/shop/` 和 `functions/shop/shop.yml`。商店仅传商品键 `product`，交易时核对 `shop` 中的物品和单价。示例不承担跨插件的持久化事务或故障回滚。
6. 旧版启用 `bindings.require-tag: true` 后，通过 `/im item` 重新发放绑定物品。对比使用相似性及写入物品元数据的菜单 ID 和序号。权限校验独立于物品标识。
7. 使用 `/im validate` 检查文件和函数库，随后 `/im reload`。检查控制台冲突、语法错误和运行时依赖。校验不运行菜单事件，不保证所有动态脚本和第三方物品在运行时可用。

## 旧配置和扩展迁移

| 检查项 | 当前行为 |
| --- | --- |
| 布局与图标 | 1 至 6 行，每行最多 9 个字符。图标键只能有一个字符，并且需要 display 节点。子图标需要整数优先级、condition 和 display。 |
| 打开命令 | 玩家和控制台都走 TabooLib 权限检查。控制台必须指定玩家，with 后必须成对写键和值。命令绑定不能占用 im 或 intermenu。 |
| 变量 | 跨事件使用 menu.setVar / menu.getVar 或 menu-set / menu-get。写入 null 等同删除。JS 全局变量不跨调用保留。 |
| 重载 | 菜单默认保留打开时的定义，`on-reload: reopen` 会携带原变量重新打开并执行打开脚本，`close` 会关闭窗口。删除菜单会关闭正在显示的对应窗口。精简菜单仅在启动时向空目录写入。启用 `install_examples` 后，启动或全局重载时按菜单 ID 和函数相对路径补齐示例。 |
| 物品 | 旧版整数 customModelData 在新版组件中映射到第一个 float。colors 使用 RGB 整数。保留原有物品提供者和占位符扩展入口。 |
| 物品代码包名 | 新代码使用 `item.provider.ItemProviders`、`item.MenuItemFactory` 和 `item.ItemStackCodec`。旧的 `metrics.ItemBaseProviders`、`metrics.ItemsUtility` 仍可调用。直接依赖 `CustomModelDataValue`、`CustomModelDataStrategy`、`ItemMetaCapabilities` 的扩展需将这三者的导入从 `metrics` 改为 `item.meta` 后重新编译。 |
| 第三方 Kotlin 代码 | Menu、Icon、SubIcon、Task 等内部模型和 MenuConfig 的返回类型已变化。直接依赖这些类型的扩展需重新编译并核对调用点。 |

旧版祛魔示例的中英文原始脚本按 SHA-256 匹配。启动时保留同目录 `ExorcismFun.yml.bak` 备份后更新。若备份与原文件不一致则停止迁移并记录错误。自定义文件需手动合并 `extractEnchantments`，确认附魔书成功提取后会清空原件槽位。旧版商店示例若包含 `if (result > 64) result = 640`，请同步修正上限为 64。

## 验证

使用 JDK 21 执行 `./gradlew build`。自动化测试使用 SnakeYAML 读取示例、Nashorn 执行函数、TabooLib 6.5 命令树分发指令，同时覆盖真实文件变更、解析回退、指令参数、占位符嵌套、冷却及槽位状态。测试不启动 Bukkit，也不加载完整的 TabooLib 运行时。

上线前在目标服务端和对应的第三方插件组合中验证以下场景。插件以 Paper 1.21.4 和 Java 21 为测试目标。`plugin.yml` 声明 `api-version: 1.21.4` 和 `folia-supported: false`。API 版本声明不会阻止所有其他核心或更高版本尝试加载。

| 场景 | 可观察结果 |
| --- | --- |
| 两名玩家分别打开 online_players | 翻页互不影响。最后一页的空格不会执行玩家头像的动作。 |
| 控制台执行 /im open Profile Alex with name Steve | Alex 打开显示 Steve 的菜单。无权限玩家使用同一命令应被拒绝。 |
| 编辑菜单、写入错误 YAML、恢复、重命名和删除 | 有效修改生效。损坏时保留旧菜单并报告路径。删除后旧命令不再打开菜单。 |
| 打开带有延时 open 的菜单后立刻打开另一菜单 | 后者保持在前台，旧请求不会重新打开。 |
| 合成或回收窗口放入材料后退出、切换菜单或重载 | 未消耗的输入物品只退还一次。 |
| 铁砧确认、取消、断线和插件停用 | 确认值正确，取消不覆盖数据，退出后没有遗留窗口和定时任务。 |
| 目标版本的资源包与物品插件 | 分别查看整数模型、组件模型、物品库图标和绑定物品的实际显示。 |
