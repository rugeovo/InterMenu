---
title: API
id: api
order: 10
---

# InterMenu API v1

公开契约位于 `github.rugeovo.intermenu.api` 及其子包。Java、Kotlin 插件通过 Bukkit ServicesManager 获取同一服务。API 主版本独立于插件版本。接入方只需要 Bukkit 和 API JAR。例如配套插件 [BiliOneKeyReward](bilionekeyreward/zh/menu-config.md) 即通过 API v1 注册并动态刷新其扫码登录窗口（更多串联场景见[生态整合与插件联动](integrations.md)）。

所有打开入口都会校验目标玩家的菜单权限。点击回调仅针对菜单顶栏。事件中请求打开窗口可能延至下一 tick，使用 Future 接收结果，避免在服务端主线程阻塞等待。

## 引入依赖

在 InterMenu 仓库运行 `./gradlew apiJar`，将 `build/api/InterMenu-1.0-SNAPSHOT-api.jar` 复制到接入项目的 `libs/`。使用以下 Gradle 配置。

```kotlin
dependencies {
    compileOnly(files("libs/InterMenu-1.0-SNAPSHOT-api.jar"))
}
```

在接入插件的 `plugin.yml` 声明加载顺序。

```yaml
depend: [InterMenu]
```

服务端安装 `build/libs/` 的 InterMenu 主插件和接入插件。API 类由 InterMenu 提供，请勿将 API JAR 放入服务器插件目录，也不要将 API 类打进接入插件。两份同名接口会造成服务查找失败。可选接入可使用 `softdepend: [InterMenu]`，检测主插件已启用后才加载引用 API 的独立适配类。

## 获取服务与打开菜单

在接入插件的 `onEnable` 或之后获取服务。下例在 Bukkit 主线程上执行，`player` 为目标玩家。

```java
import github.rugeovo.intermenu.api.InterMenuAPI;
import java.util.Collections;

InterMenuAPI api = InterMenuAPI.get()
    .orElseThrow(() -> new IllegalStateException("InterMenu unavailable"));
if (api.getApiVersion() != 1) throw new IllegalStateException("Unsupported API");
api.openMenu(player, "Profile", Collections.singletonMap("name", "Steve"))
    .thenAccept(result -> {
        if (!result.isOpened()) player.sendMessage(result.getStatus().name());
    });
```

Kotlin 调用相同的接口。

```kotlin
val api = InterMenuAPI.get().orElse(null) ?: return
if (api.apiVersion != 1) return
api.openMenu(player, "Profile", mapOf("name" to "Steve")).thenAccept { result ->
    result.session.ifPresent { session ->
        session.setVariable("page", 2)
        session.refresh()
    }
}
```

- 所有服务调用、会话操作和扩展注册都要在 Bukkit 主线程执行。异步任务请通过 Bukkit 调度器切回主线程。插件负责检查自己的调用权限。
- `openMenu` 可省略变量参数。传入的映射按键复制，值为浅拷贝，推荐使用字符串和数字。空值表示删除。调用方不要在主线程用 `join()` 或 `get()` 等待延时脚本。
- `CompletableFuture<OpenResult>` 在请求结束后完成。取消返回的 Future 只影响调用方接收结果。若要阻止打开，请监听 `MenuPreOpenEvent`。

| 状态 | 含义 |
| --- | --- |
| `OPENED` | 窗口已展示，结果中包含本次会话。 |
| `MENU_NOT_FOUND` / `PLAYER_OFFLINE` | ID 不存在或玩家不在线。 |
| `CANCELLED` | 预打开事件取消或服务端拒绝展示。 |
| `SUPERSEDED` | 另一请求、窗口切换或菜单版本变更使本次请求失效。 |
| `DISABLED` / `FAILED` | 服务已停用或执行出错。错误详情见服务端日志。 |

## 查询与操作会话

| 调用 | 行为 |
| --- | --- |
| `api.getMenuIds()` / `api.getMenu(id)` | 读取 ID 集合或可选的 `MenuInfo`。快照包含原始标题、布局与配置中的命令。 |
| `api.getSession(player)` | 获取当前展示的箱子会话。待打开窗口、铁砧、其他插件窗口返回空。 |
| `session.getPlayerId()` / `getMenuId()` | 读取所属玩家 UUID 和菜单 ID。 |
| `session.getVariable(key)` / `getVariables()` | 读取单个变量或只读浅拷贝。 |
| `session.setVariable(key, value)` | 修改会话变量，传入 null 删除。 |
| `session.refresh()` / `update()` | refresh 重新选择子图标，update 保留当前选择。两者都支持传入字符或从 0 开始的槽位号。 |
| `session.isActive()` / `close()` | 判断是否仍对应当前窗口或关闭本次窗口。 |

关闭、切换或重开后旧句柄会失效。此后读取变量返回空，写入、绘制和关闭返回 false。即使再次打开同一菜单，旧句柄也无法操作新窗口。无效图标和槽位的局部刷新返回 false。

## 注册扩展

以下代码可以放入 `JavaPlugin.onEnable()`。这里的 `this` 是注册方插件实例。

```java
api.registerItemProvider(this, "myshop", (id, player) ->
    "gem:blue".equals(id) ? new ItemStack(Material.DIAMOND) : null);
api.registerPlaceholder(this, "myshop", request ->
    String.valueOf(request.getVariables().getOrDefault(request.getArguments(), 0)));
Registration menu = api.registerMenu(this, "rewards",
    "title: Rewards\nlayout: [R]\nicons:\n  R:\n    display:\n" +
    "      itembase: myshop:gem:blue\n      name: 'Points {myshop:points}'");
String menuId = menu.getKey();
```

`Registration` 在 `api.extension` 子包。每项注册都返回句柄，可在主线程调用 `close()` 提前注销，重复关闭安全。所属插件停用时自动清理。无效键和已占用的名称会抛出 `IllegalArgumentException`，注册方须已启用。

- 内存菜单使用 `插件名小写:key` 作为完整 ID，局部键允许 `[a-z0-9_.-]+`。只传入可信 YAML，注册时使用相同的菜单解析器。内存菜单不会写入磁盘，文件重载时保留。使用 `menu.getKey()` 获取实际 ID。
- 物品前缀忽略大小写，允许字母、数字、点、下划线和连字符。只按第一个冒号分割。绑定物品加载时玩家可能为空，查不到物品时返回 null。`api.getItem(identifier, player)` 返回可选的物品副本。
- 占位符名称区分大小写，匹配 `[A-Za-z_][A-Za-z_0-9]*`。请求包含参数、可选玩家、菜单 ID、图标和变量快照。解析器返回 null 时替换为空字符串。注册方异常会记录到日志。
- 注册依赖宜按物品来源、占位符、菜单的顺序进行。文件中的绑定物品在读入时构建，若提供者在其后才注册，执行一次 `/im reload` 使绑定生效。

## Bukkit 事件

在 `github.rugeovo.intermenu.api.event` 下通过常规 `Listener` 和 `@EventHandler` 订阅。命令、脚本和 API 共用同一条菜单打开流程。

| 事件 | 触发点 |
| --- | --- |
| `MenuPreOpenEvent` | 创建窗口和运行打开脚本前，可取消。 |
| `MenuOpenEvent` | 窗口成功展示后，可读取会话。 |
| `MenuClickEvent` | Shift 去重后、菜单点击脚本前。取消会同时阻止物品移动和菜单动作。未配置图标的位置 `getIcon()` 为 null。 |
| `MenuCloseEvent` | 箱子关闭时，包含关闭脚本执行前的变量快照。`isSwitchingToInput()` 标识铁砧切换。 |
| `MenusReloadedEvent` | 文件菜单发布后，提供新增、更新和删除的 ID 集合。保留上个版本的损坏文件不计为更新。 |

在库存点击或关闭回调中切换窗口时，请调度到下一 tick。服务端重载或插件重新启用后应重新获取服务。

## 示例与旧入口

仓库的 `examples/api-plugin/` 是完整 Java 插件，运行 `./gradlew InterMenuExampleJar` 生成示例。安装后输入 `/imdemo` 试用计数按钮。

旧的 `metrics.ItemBaseProviders`、`item.provider.ItemProviders` 和 `menu.placeholder.PlaceholderMethods` 入口仍然保留。新插件建议使用 v1 服务获取所有者清理和冲突检查。内部模型、TabooLib 配置、脚本引擎及 Kotlin 实现类不属于 v1 兼容范围。
