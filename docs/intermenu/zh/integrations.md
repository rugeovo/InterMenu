---
title: 生态整合与插件联动
id: integrations
order: 9
---

# 生态整合与插件联动

**InterMenu** 负责统一承接界面展示、多状态切换与玩家交互，可以将配套插件的数据能力与业务流程串联在同一个箱子菜单中。

## 配套插件一览

| 插件 | 核心职责 | 与 InterMenu 的衔接方式 | 入口文档 |
| --- | --- | --- | --- |
| **InterData** | 玩家 / 全服 / 子服变量持久化与防重复领取 | PlaceholderAPI、Kether 动作、`menu-js` / `utils.idata()` | [InterData 简介](interdata/zh/intro.md) · [插件联动](interdata/zh/integrations.md) |
| **OnlineTime** | 按日统计玩家在线时长 | PlaceholderAPI 展示与条件判断、`menu-js` 格式化 | [OnlineTime 简介](onlinetime/zh/intro.md) · [插件联动](onlinetime/zh/integrations.md) |
| **BiliOneKeyReward** | B 站扫码登录与视频三连领奖 | 内置菜单基于 API v1；自定义菜单读取占位符并触发命令 | [BiliOneKeyReward 简介](bilionekeyreward/zh/intro.md) · [插件联动](bilionekeyreward/zh/integrations.md) |

## 联动 InterData（变量与状态持久化）

InterMenu 的菜单变量（`menu-set` / `menu.setVar`）仅在当前窗口生命周期内有效；需要长期保存积分、活动开关或领奖标记时，建议接入 **InterData**：

*   **图标展示**：将键加入 `public-keys` 后，在图标名称或 Lore 中直接引用 `%interdata_player_...%` 等变量（见 [InterData 占位符](interdata/zh/placeholders.md)），数值更新后通过 `menu update` 或 `menu refresh` 刷新显示。
*   **条件与动作**：在子图标 `condition` 或点击 `actions` 中直接调用 `idata peek` / `idata get` / `idata add` / `idata create` 等 [Kether 动作](interdata/zh/scripting.md)，配合 `ttl` 实现每日或一次性领取防重（见 [InterData 功能特性](interdata/zh/features.md)）。
*   **JS 脚本访问**：在 `menu-js` 中通过 `menu.runKether("idata-api player")` 异步读写变量；将 InterData 附带的 `InterData.yml` 放入 `plugins/InterMenu/functions/` 后，还可在全局函数环境中直接使用 `utils.idata()`（见 [InterData · InterMenu 与 JavaScript](interdata/zh/javascript.md) 与 [全局函数](scripting-functions.md)）。

## 联动 OnlineTime（每日在线时长与奖励菜单）

**OnlineTime** 专注每日在线时长统计，本身不内置领奖界面或领取记录，适合通过 InterMenu 承接展示与领奖入口：

*   **时长展示与换算**：在菜单图标文本中使用 `%onlineTime_HH%`、`%onlineTime_mm%`、`%onlineTime_SS%` 显示累计时长（见 [OnlineTime 占位符](onlinetime/zh/placeholders.md)）；需要拆分为「X 小时 Y 分钟」时，可在 [脚本与高级用法](scripting.md) 的 `menu-js` 中读取 `%onlineTime_SS%` 后自行换算。
*   **条件判定与防重**：在[菜单配置](menu-config.md)中用子图标 `condition` 判断 `%onlineTime_SS%` 是否达到阈值（例如满 30 分钟对应 `1800` 秒），点击领奖时配合 [InterData Kether 动作](interdata/zh/scripting.md) 写入领取标记，即可区分「未达标 / 可领取 / 已领取」三种图标状态。

## 联动 BiliOneKeyReward（B 站扫码与三连领奖）

**BiliOneKeyReward** 与 InterMenu 存在两层衔接：

*   **底层运行依赖**：插件自带的扫码登录窗口通过 [InterMenu API v1](api.md) 注册，支持 CraftEngine 外部物品和动态二维码刷新，详见 [BiliOneKeyReward 扫码菜单](bilionekeyreward/zh/menu-config.md)。
*   **业务菜单接入**：服主可在自己的福利或活动菜单中，使用 `%bokr_login%` 与 `%bokr_receive_state:<BV号>%`（见 [BiliOneKeyReward 占位符](bilionekeyreward/zh/placeholders.md)）切换按钮状态，并在点击动作里以控制台身份执行 `bokr receive <玩家名> <BV号>`（见 [BiliOneKeyReward 命令](bilionekeyreward/zh/commands.md)）。领取变量会查询数据库，请避免在菜单中对其设置高频自动刷新。
*   **奖励回流数据层**：[BiliOneKeyReward 视频奖励](bilionekeyreward/zh/rewards.md) 的 `actions` 支持 Kether，可直接调用 [InterData 动作](interdata/zh/scripting.md) 为玩家发放积分或记录状态，并在 InterMenu 商店/个人中心菜单中实时呈现。

## 常见组合思路

*   **每日在线奖励菜单**：`InterMenu`（界面与三态图标）+ `OnlineTime`（判定今日总秒数）+ `InterData`（记录今日领取状态与发放积分）。
*   **综合福利中心**：在同一个 `InterMenu` 主菜单中并列放置「在线时长领奖」「B 站三连领奖」「积分兑换商店」入口，统一通过 `InterData` 汇总积分与活动标记。
