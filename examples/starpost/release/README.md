# 星穹邮局 · 十日签到

## 安装

> 这是历史示例，尚未在当前 Paper 1.21.4 目标环境中复测。部署前请单独核对依赖和资源包版本。

原示例目标环境为 Paper 1.21.11、Java 21、支持 menu-js 的 InterMenu 和 CraftEngine。本版还需要启用 InterData，默认使用玩家作用域，无需另装 InterData.yml。
压缩包只包含配置及美术音频资源，不包含插件本体。

1. 备份原配置，将压缩包的 plugins 目录合并到服务器根目录。两版共用 CraftEngine/resources/git_pack，已有定制版时先比对差异，只需安装一次。
2. 重载 CraftEngine 并重新生成和分发资源包。确认客户端已接受新版资源包。
3. 执行 /im reload，检查控制台无脚本或配置错误。执行 /starpost 打开邮册。两版菜单 ID 和命令独立，可以共存。

## 操作

左右箭头切换邮册页。左键打开信封，预览中的箭头只切换当前信的奖品，每页五项。右上角返回，红色火漆签收。单页时不显示箭头悬浮提示。

## 运营规则

每个 UUID 每个北京时间自然日可签收一次，从第一封起累计，漏签保留进度。第十封后停止，不循环。跨零点时重新打开菜单刷新显示。使用独立的 starpost.ten.v1 前缀，不继承旧版 /giftdemo 进度。正式服只安装本版，避免旧菜单另发一套奖励。

## 编辑奖励

在 InterMenu/menus/StarPost/StarPostPreview.yml 搜索 days。每一天只编辑对应的 day1 至 day10。catalog 里的锚点用于复用展示样式，preview 也能直接写独立的 display。示例如下，替换对应 day 节点并保留缩进。

```yaml
  day2:
    preview:
      - display: *cheese_1
      - display:
          material: "craftengine:git_pack:starpost_talisman"
          name: "&6星邮收藏家"
          lore:
            - "&7永久身份标记，不占背包"
    reward: |-
      menu-js """
        utils.starpostParcel({cheese: 1})
        if (String(menu.getVar("parcelStatus")) === "sent") utils.starpostBadge()
      """
```

preview 只决定图标、数量、名称、描述与分页。reward 独立执行一次，获得的实体来自 CraftEngine 原物品，预览专用 Lore 不会复制。两处需分别维护。内置函数位于 InterMenu/functions/StarPost.yml。

- starpostParcel 每次签收只调用一次，将所有实物合并传入。参数名为 git_pack:starpost_ 后的物品名，值是正整数。先检查物品和整个背包容量，缺货或空间不足时不发放、释放占位。混合奖励先执行实物，确认 sent 后再执行其他奖励。
- starpostBadge 添加永久玩家标签 starpost.collector，适合供其他玩法判断，不会自动在聊天栏展示称号。第十天默认赠送此标记。纯虚拟奖励可直接写下方脚本，不检查背包。

```yaml
    reward: |-
      menu-js """ utils.starpostBadge() """
```

如已安装 LuckPerms，可将 reward 替换为下例，并自行设置对应权限和预览说明。先用测试账号确认命令与权限生效。

```yaml
    reward: |-
      command inline "lp user {{ player name }} permission set example.starpost true" as console
```

reward 为可信管理员编写的同步 Kether 多行字符串。当前 menu.runKether 要求立即返回，不能放 wait、异步 idata 写入等延迟动作。不要从玩家输入拼接脚本。执行完毕默认视为成功，控制台命令静默失败无法自动识别。自定义脚本可使用 menu.setVar("parcelStatus", "error") 标记结果待核对。不要修改 rewardDone 或在脚本中切换菜单。替换奖励后先验证，再开放给玩家。

## 故障核对

玩家进度保存在 starpost.ten.v1.progress，JSON 包含已完成天数 count 和北京日序 date。starpost.ten.v1.claim.N 是第 N 天的永久防重记录。签收先查进度，再原子占位，执行脚本后保存进度。脚本执行与数据库保存无法组成同一事务。异常、中途停服或部分发放时保留占位防重，按控制台 [StarPost] 日志、背包和权限记录核对。

以下以第二天为例。在线时用玩家名，离线时用 UUID。

```text
/idata get player Steve starpost.ten.v1.progress
/idata get player Steve starpost.ten.v1.claim.2
```

只有确定第二天完全未发奖、没有在途签收且进度仍为第一天时，才可用 /idata remove player Steve starpost.ten.v1.claim.2 释放占位。已发放时不要删除占位，先补齐缺失奖励，再用 /idata set player Steve starpost.ten.v1.progress json {"count":2,"date":实际日序} 修复，将实际日序替换为 claim.2 查询到的整数。先备份，避免覆盖更新的进度。
