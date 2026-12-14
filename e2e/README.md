# InterMenu 实机回归

从项目根目录运行，使用 Java 21 和 Node.js 22 以上版本。本次验证使用 Node.js 25。

```powershell
.\gradlew.bat build
npm ci --prefix e2e --ignore-scripts
npm test --prefix e2e
```

第一次构建需要下载 Gradle 依赖。随后测试脚本通过离线 Gradle 任务 runServer 构建和加载当前插件。不要在测试前执行 clean，它会清空 build 下保存的报告。

## 测试环境

默认从同级的「测试服」目录读取 Paper 1.21.4 build 232、已接受的 EULA、运行库和插件。可以用 INTERMENU_TEMPLATE 环境变量指定其他模板路径。所需文件清单见 [support/prepare.js](support/prepare.js)。测试用的 EssentialsX 2.21.0 也可放在 `build/field-dependencies/`。该版本仅用于复现实验。其余依赖包括 Vault、PlaceholderAPI 及 player、server、vault 扩展、CraftEngine 默认资源、ProtocolLib 和 CMILib。

隔离实例固定使用 build/field-paper-1.21.4 和 127.0.0.1 的 25671 端口。请串行运行。世界与第三方插件缓存会复用。每轮将上一次的 InterMenu 配置移至本轮报告的 previous-config，开启 `install_examples: true` 后由插件生成中文完整演示包。测试账号仅在隔离实例内获得 Essentials 的贷款、传送请求、接受和拒绝权限。不要把测试服的离线模式或 permissions.yml 用于正式服。

## 组织测试

- [paper.js](paper.js) 启动隔离服、连接玩家并在结束时停止服务。[support/](support/) 中分别维护环境准备、控制台、玩家操作、背包、窗口读取、临时菜单和日志。
- [field.js](field.js) 按顺序执行 [scenarios/](scenarios/) 中的场景。每个文件只验证一个功能，场景间共用同一组玩家。断线重连测试放在最后。
- 增加检查时，在 [checks.json](checks.json) 录入唯一名称和说明，场景中调用同名的 `verify`，将新场景加入 `field.js`。临时菜单用 `edit`、`rename` 和 `remove` 管理，测试结束后自动清理。
- 在项目根目录执行 `node --test e2e/test/results.test.js` 可单独验证检查清单和结果判定，无需启动服务器。

## 结果

[checks.json](checks.json) 包含 75 项检查，覆盖菜单交互、示例、权限、配置验证、清理和公共 API。通过 `-PapiTest` 加载单独编译的 Java 示例与测试插件。API 场景先验证服务发现、取消、变量、物品、重载和会话隔离，再停用示例插件检查自动注销。测试插件仅在隔离服中运行。

[field.js](field.js) 通过 Mineflayer 操作窗口，用服务端背包数据、经济余额、玩家消息和日志交叉核对。出现失败、漏跑、重复执行或未预期的测试组错误时进程返回非零。无效 YAML、缺失材质和关闭事件异常用例会刻意触发日志，用于验证隔离与清理。报告在 build/reports/field-时间戳 下，包括 index.html、field-cases.json、服务端日志和测试日志。客户端材质贴图和字体效果仍需图形客户端检查。

## 独立运行与负载测试

脚本会核对六行启动图标、语言和实际加载结果。设置 `$env:INTERMENU_COLOR_LEVEL` 为 `indexed16`、`truecolor` 或 `none` 后运行 `node e2e/load.js`，还会检查对应模式下的原始颜色代码。不设置时使用 Paper 自动检测的色彩模式。

先运行上面的完整回归，准备好 Paper、已接受的 EULA 和缓存，再从项目根目录执行以下命令。测试使用 `build/starter-paper-1.21.4` 和 `127.0.0.1:25672`，加载当前插件和默认的两个菜单，不安装其他插件。

```powershell
$env:INTERMENU_LOAD = '100'
$env:INTERMENU_EXAMPLES = '1'
$env:INTERMENU_GESTURES = '1'
$env:INTERMENU_CYCLES = '1'
node e2e/load.js
```

默认使用中文。设置 `$env:INTERMENU_LANGUAGE = "en"` 可验证英文安装。依次接入 10、50、100 个协议客户端，验证默认菜单打开和关闭。启用 `INTERMENU_EXAMPLES` 后，在负载测试结束时切换到完整演示包，验证自动补齐、手动重载和自定义文件保留。启用 `INTERMENU_GESTURES` 后，使用生存模式验证数字键交换、副手、丢弃、双击收集和拖拽，关闭后核对服务端背包。启用循环后，每个客户端通过定时脚本打开 100 次测试菜单，再校验活动窗口为零、任务计数不再增长。`/im info` 显示各操作累计次数和最近最多 256 次采样的 P95（微秒）。这里测的是简化负载，不代表生产服容量。报告在 `build/reports/smoke-时间戳`。

## 升级已有菜单

已有配置不会自动覆盖。请配套更新 menus/Exorcism/Exorcism.yml、menus/craftingRecipe/CraftingCatalog.yml、functions/craftingRecipe/craftingRecipe.yml、functions/players.yml 和 functions/profile/profile.yml。配方中的空位用空格表示，未定义的材料会使配方失效。按需合并 defaults/ch 或 defaults/en 中的 menus/shop/buy.yml、sell.yml、shop.yml 和 menus/online_players.yml。商店和祛魔的规则均由配置实现。请同时更新 functions/shop/shop.yml 和 functions/Exorcism/ExorcismFun.yml。购买和回收使用 utils.buy()、utils.sell(false) 和 utils.sell(true)，要求启用 Vault 及经济提供方。旧的 mergeAndCalculatePrice 会移除物品，不能在新交易方法前调用。传送请求以玩家身份执行，需要 essentials.tpa。第二件示例商品使用 CraftEngine 的 default:topaz，可换成服务器已注册的物品。

## Shift 左键事件

单包用例会统计发出的 window_click、菜单 click 回调、shift_left 动作、余额和背包。连续输入用例复现了同一图标间隔 17 和 46 毫秒的三个快速移动请求。默认菜单无需购买冷却。menu.shift_repeat_gap_ms 控制同一窗口同一图标相邻请求的间隔，默认 90 毫秒。服务端不知道物理鼠标何时松开，间隔小于该值的真实连点也会合并。设为 0 可关闭。
