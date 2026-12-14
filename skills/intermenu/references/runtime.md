# InterMenu 运行约定

对应项目的配置 v2。以下片段按需选用。在源码工程里，优先核对 `menu/parser`、`menu/click`、`kether`、`javascript` 和 `src/main/resources/defaults`。部署过的旧版可能不同。

## 结构

- 菜单用 UTF-8 的 `.yml`。文件名去掉后缀就是区分大小写的 ID，子目录不隔离同名菜单。命令绑定用 `bindings.commands: [notes]` 的嵌套 YAML 形式，禁止空格、命名空间、`im` 和 `intermenu`。物品入口用 `bindings.items`，每项含静态 `display`。需匹配专有物品时用 `bindings.require-tag: true` 并用 `/im item <id> 0` 重新发放。
- `layout` 为 1 至 6 行，每行最多 9 格。默认写满 9 个字符并加引号。布局中的字符映射到 `icons` 的单字符键。空格留白。`@`、`#`、`*`、数字、`<`、`>` 等键和以 `&` 开头的文本加引号。槽位从 0 起，每行始终跨 9 格。别用 emoji 当槽位字符。
- 每个图标及子状态都写 `display`。常用 `material`、`name`、`lore` 列表、`amount`（静态校验 1 至 99）、`shiny`、`texture.name` 或 `texture.value`。用可作为物品的枚举，`AIR` 不能作为静态材质。物品库用 `itembase: "craftengine:namespace:id"` 等真实标识。先确认对应插件与物品已注册。
- `events.open` 在初始图标刷新前运行，适合初始化会话。标题此时已构建。`events.post_open` 在初始刷新后、展示前运行，适合逐格写入。`events.click` 处理获准的顶栏点击。`events.close` 只做同步清理。不要写成 `postOpen`。
- `on-reload` 可选 `keep`、`close`、`reopen`。默认保留打开时的菜单定义，函数库仍全局更新。删除菜单或改访问权限会关闭旧窗口。旧窗口和新函数可能跨版本同时存在，数据结构变动时考虑 `close`。
- `task.period` 单位是 tick，全局默认最小 5。`task.script` 写 Kether，首个周期后开始，未完成时不重叠执行，连续失败三次停止。动画只刷新需要变化的字符。关闭窗口会取消周期与待完成动作，不能依赖关窗后的延迟发货。

## 动作与条件

`icons.A.icons.<整数优先级>` 从大到小选第一个 `condition` 为真的状态。未命中用根状态。子状态自带显示与动作，别依赖继承父动作。危险动作在根或子状态再加 `click-condition`。条件需同步返回。下面的权限门只管入口，目标菜单也要设 `permission: guild.enter`。

```yaml
icons:
  G:
    display: {material: BARRIER, name: "&7加入公会后开启"}
    icons:
      10:
        condition: perm guild.enter
        click-condition: perm guild.enter
        display: {material: OAK_DOOR, name: "&a进入公会"}
        actions:
          left: menu open guild
```

- 可执行动作按 `events.click` → 当前状态的 `actions.all` → `actions.left` 等具体按键依次运行。只用 `left` 做确认，别把同一副作用放两处。常用键还有 `right`、`shift_left`、`shift_right`、`number_key`、`swap_offhand`。`cooldown` 以秒计，同窗口同字符共享。`prevent-reentry` 默认开启。重新开窗后不要依赖这两项保护一次性奖励。
- 变量用 `menu-set page to 1`、`menu-get page`、`menu-has page`、`menu-del page`。显示可写 `name: "&e第 {kether:menu-get page} 页"`。`menu-has` 检查存在性，关闭开关应删除键或显式比较布尔值。
- `menu open details with product "oak" with page 1` 开新菜单并显式传值。`menu reopen` 按当前变量重开。`menu close` 关闭。`menu title` 读取配置标题，动态改标题用 `menu.updateTitle(text)`。窗口变更可能延到下一 tick。
- 铁砧输入在动作块里依次写 `menu-input query default ""` 和 `menu reopen`。取消不改原值，确认才写入。搜索用 `menu.getVar("query")` 作为字符串数据。不要把输入拼进 `menu-js`、Kether 或高权限命令。
- 允许配置中可信的 `{node:path}` 和当前字符 `@icon@`。`{kether:...}`、PAPI 文本占位符用于展示，脚本里读动态数据用变量或 `papi` 动作。不要再次执行外部返回文本。

## JS 只处理值得抽出的逻辑

`actions.left`、`events.post_open` 等字段接收 Kether 字符串。一次调用写 `'menu-js "utils.trailPage(1)"'`。多行内联用 YAML `|-` 包住 `menu-js """ ... """`。多次使用时把具名函数放进 `functions/功能名.yml` 的顶层 `functions: |-`。所有文件合并到 `utils`，函数名全服唯一。每次执行都有新绑定，不用顶层变量保存状态。用 Nashorn 可执行的 `var`、普通函数、显式循环，避免箭头函数、可选链、Node API 和阻塞 I/O。

| 目的 | 调用与边界 |
|---|---|
| 会话 | `menu.getVar("page")`、`menu.setVar("page", n)`、`menu.removeVar("page")`、`menu.hasVar("page")`。玩家和窗口之间不共享。 |
| 读取数据 | `config.getString("path")`、`config.getInt("path", 0)`、`config.getMapList("cards")`、`config.getStringList("names")`。跨菜单读已加载配置用 `menu.getMenuConfig("shop")`，先判空。 |
| 槽位 | `menu.getSlots("@")`、`menu.getFirstSlot("A")`、`menu.getSlotItem(slot)`、`menu.setSlotItem(slot, stack)`。需要 JS 数组方法时用 `Java.from(...)`。`clickEvent.getRawSlot()` 只在点击上下文中可用。 |
| 构造物品 | `menu.getItemStack("iconTemplate")` 读直接显示字段。`menu.getItemStack("cards", i)` 从列表第 i 项的 `display` 构建，越界为空气。`menu.getItemFromBase(id, amount)` 可返回空。 |
| 更新与导航 | `menu.update("i")` 沿用已选状态重建显示。`menu.refresh(slot)` 重新判定状态。`menu.setSlotItem` 只写物品，未改变槽位动作。`menu.open("details", {product: key})` 传数据跳转。 |

## 验收容易漏掉的地方

- 翻页以 `menu.getSlots("@").length` 为容量。按本页起点和点击所在的槽位序号取数据，禁止依赖渲染循环最后一次写入的临时变量。尾页清除未占用格并检查索引。动态在线列表需保存本页稳定 ID，点击时重新查在线、可见与授权。对已手动绘制的格子做全量刷新会覆盖它们。
- 只有显式 `interaction: {input-slots: ["A", "@"]}` 才能接收物品。字符必须在布局中且不能也是图标。主手可用，下栏不分发菜单动作。输入格点击先于原版库存变更，不要直接假定物品已到位。使用独立确认按钮读取服务器实际库存。只处理剩余未消耗的原件，避免与框架兜底重复归还。
- 全局 `permission` 属于菜单。默认按玩家身份调用已有命令。购买、领取和管理动作须由服务端权威逻辑校验参数、权限、余额与容量。只传商品键，核对当前价格。跨插件结算要明确失败恢复，不能承诺自动回滚。JS 有服务端执行能力，只使用受信脚本。
- `/im validate [菜单ID]` 检查磁盘，省略 ID 时也检查全局函数。`/im list` 看已发布 ID，`/im info` 看窗口与耗时。校验通过仍要点击验证，尤其是 Kether 解析、外部依赖和运行时数据。
