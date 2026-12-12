# InterMenu 实机回归

从项目根目录运行，使用 Java 21 和 Node.js 22 以上版本。本次验证使用 Node.js 25。

```powershell
.\gradlew.bat build
npm ci --prefix e2e --ignore-scripts
npm test --prefix e2e
```

第一次构建需要下载 Gradle 依赖。随后测试脚本通过离线 Gradle 任务 runServer 构建和加载当前插件。不要在测试前执行 clean，它会清空 build 下保存的报告。

## 测试环境

默认从同级的「测试服」目录读取 Paper 1.21.11 build 130、已接受的 EULA、运行库和插件。可以用 INTERMENU_TEMPLATE 环境变量指定其他模板路径。所需文件清单见 [paper.js](paper.js) 的 prepare 函数。测试使用 EssentialsX、Vault、PlaceholderAPI 及 player、server、vault 扩展、CraftEngine 默认资源、ProtocolLib 和 CMILib。

隔离实例固定使用 build/field-paper 和 127.0.0.1 的 25671 端口。请串行运行。世界与第三方插件缓存会复用。每轮将上一次的 InterMenu 配置移至本轮报告的 previous-config，再由插件生成中文默认菜单。测试账号仅在隔离实例内获得 Essentials 的贷款、传送请求、接受和拒绝权限。不要把测试服的离线模式或 permissions.yml 用于正式服。

## 结果

[checks.json](checks.json) 按原报告顺序列出 44 个检查点，另加 12 项交易、祛魔和合成边界检查。[field.js](field.js) 通过 Mineflayer 操作窗口，用服务端背包数据、经济余额、玩家消息和日志交叉核对。出现失败、漏跑、重复执行或未预期的测试组错误时进程返回非零。错误 YAML 用例会有意触发一次解析警告。报告在 build/reports/field-时间戳 下，包括 index.html、field-cases.json、服务端日志和测试日志。客户端材质贴图和字体效果仍需图形客户端检查。

## 升级已有菜单

已有配置不会自动覆盖。请配套更新 menus/Exorcism/Exorcism.yml、menus/craftingRecipe/CraftingCatalog.yml、functions/craftingRecipe/craftingRecipe.yml、functions/players.yml 和 functions/profile/profile.yml。配方中的空位用空格表示，未定义的材料会使配方失效。按需合并 defaults/ch 或 defaults/en 中的 menus/shop/buy.yml、sell.yml、shop.yml 和 menus/online_players.yml。商店和祛魔的规则均由配置实现。请同时更新 functions/shop/shop.yml 和 functions/Exorcism/ExorcismFun.yml。购买和回收使用 utils.buy()、utils.sell(false) 和 utils.sell(true)，要求启用 Vault 及经济提供方。旧的 mergeAndCalculatePrice 会移除物品，不能在新交易方法前调用。传送请求以玩家身份执行，需要 essentials.tpa。第二件示例商品使用 CraftEngine 的 default:topaz，可换成服务器已注册的物品。

## Shift 左键事件

单包用例会统计发出的 window_click、菜单 click 回调、shift_left 动作、余额和背包。连续输入用例复现了同一图标间隔 17 和 46 毫秒的三个快速移动请求。默认菜单无需购买冷却。menu.shift_repeat_gap_ms 控制同一窗口同一图标相邻请求的间隔，默认 90 毫秒。服务端不知道物理鼠标何时松开，间隔小于该值的真实连点也会合并。设为 0 可关闭。
