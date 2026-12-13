---
title: 菜单配置
id: menu-config
order: 6
---

# 菜单配置指南

每个 `.yml` 文件代表一个独立的菜单。文件结构清晰，分为以下几个部分：

## 1. 基础信息

```yaml
title: "主菜单 &8Main Menu" # 菜单标题，支持颜色代码
```

### 访问控制、重载与输入格

下面的菜单只允许有 `example.deposit` 权限的玩家打开。仅 `@` 两格接收物品。关闭后剩余物品由框架归还。不要在关闭脚本中复制一份再发给玩家。

```yaml
title: "Deposit"
permission: example.deposit
on-reload: keep
layout: ["   @@ X  "]
interaction:
  mode: input
  input-slots: ["@"]
icons:
  X:
    cooldown: 0.5
    prevent-reentry: true
    click-condition: "perm example.deposit"
    display: {material: BARRIER}
    actions:
      left: "menu close"
```

- 顶栏默认 `locked`。输入字符必须出现在布局中且不能同时用作图标。声明 `input-slots` 即可推断 `input` 模式。
- `keep` 保留当前菜单定义，函数库仍会全局更新。`close` 关闭窗口，`reopen` 用新定义重开。删除菜单或更改访问权限会关闭旧窗口。
- `condition` 选择展示状态。`click-condition` 在点击时检查，可以同时用于根图标和子状态。`cooldown` 单位为秒，按会话和图标字符共享。`prevent-reentry` 默认开启，上次动作未完成时忽略该图标的新请求。
- `bindings.require-tag: true` 要求绑定物品含有由 `/im item` 写入的菜单及索引标记。物品标记不能替代权限判断。

## 2. 布局 (Layout)

使用字符画定义菜单外观。
*   每一行代表菜单的一行（最多 6 行）。
*   每一行最多 9 个字符，末尾不足的格子保持锁定。
*   空格表示该位置为空。
*   其他字符对应 `icons` 节点下的键。

```yaml
layout:
  - "#########"
  - "#@@@@@@@#"
  - "#########"
```

## 3. 绑定 (Bindings)

定义如何打开这个菜单。

```yaml
bindings:
  # 命令绑定：玩家输入 /menu 或 /caidan 即可打开
  commands:
    - "menu"
    - "caidan"
  
  # 物品绑定：玩家右键使用此物品即可打开
  items:
    - display:
        material: "COMPASS"
        name: "&6快捷菜单"
        lore:
          - "&7右键点击打开"
```

**注意**：
*   保存后会同步命令绑定。新增或删除的命令将按差异注册或注销。
*   若多个菜单绑定同一命令，会记录冲突并跳过后续绑定。
*   物品绑定通过“相似度”判断，材质与元数据需完全一致。

## 4. 全局事件 (Events)

定义菜单生命周期的回调脚本。这里可以使用 Kether 脚本，也可以使用 `menu-js` 执行 JavaScript。

```yaml
events:
  # 打开菜单时执行
  open: |-
    tell inline "欢迎回来, &e{{ player name }}"
  
  # 在 refresh 之后、正式打开之前执行
  # 适合做 per-slot 的动态更新（不会被初始 refresh 覆盖）
  post_open: |-
    tell "Ready"

  
  # 关闭菜单时执行
  close: |-
    tell "再见!"
    # 可以在这里处理返还物品逻辑，详见 [脚本与高级用法] 章节
  
  # 点击菜单顶栏时执行
  click: |
    menu-js """
      var slot = clickEvent.getSlot();
      player.sendMessage("你点击了槽位: " + slot);
    """
```

*   `events.click` 仅接收顶栏允许的点击。玩家背包内的普通操作不会触发回调，背包向上 Shift 快移、跨栏收集和拖拽受限。

## 5. 定时任务 (Task)

定义一个循环任务，用于动态刷新菜单。

```yaml
task:
  period: 20 # 周期 (tick)，20 tick = 1 秒。最小值由 config.yml 控制。
  script: |-
    # 每秒刷新一次图标 A（例如显示倒计时）
    menu update A
```

第一个周期结束后首次执行。任务未完成时跳过下一次调度，连续失败三次停止。关闭窗口时取消任务。

## 6. 图标定义 (Icons)

这是菜单配置的核心，定义每个字符对应的物品和行为。

### 基础图标
```yaml
icons:
  '#':
    display:
      material: "STONE"
      name: "我是石头"
    actions:
      all: |-
        tell "你点击了石头"
```

### 多状态图标 (Sub-icons)

这是 InterMenu 最强大的特性之一。您可以为同一个图标定义多个“子状态”，插件会根据条件自动选择显示哪一个。

**结构**：
1.  **默认状态**: 直接写在 `icons.<Key>` 下的 `display` 和 `actions`。
2.  **子状态列表**: 写在 `icons.<Key>.icons` 下，以**优先级数字**为键。

**逻辑**: 插件会从**优先级最高**（数字最大）的子图标开始检查 `condition`。
*   如果条件满足 (`true`) -> 使用该子图标的 `display` 和 `actions`。
*   如果条件不满足 -> 检查下一个优先级的子图标。
*   如果所有子图标都不满足 -> 使用默认状态。

**示例**: 一个根据权限变化的按钮。

```yaml
icons:
  'V':
    # --- 默认状态 (无权限时显示) ---
    display:
      material: "BARRIER"
      name: "&c未解锁 VIP"
      lore:
        - "&7点击购买 VIP"
    actions:
      all: |-
        tell "&c请前往官网购买"
    
    # --- 子状态列表 ---
    icons:
      # 优先级 100：拥有 vip 权限且没有 day 权限
      100:
        condition: all [ perm server.vip not perm day ]
        click-condition: all [ perm server.vip not perm day ]
        display:
          material: "EMERALD"
          name: "&aVIP 每日礼包"
          lore:
            - "&7点击领取"
        actions:
          all: |-
            tell "资格校验通过。实际领取请交给奖励插件核验和发放。"

      # 优先级 50：拥有 vip 权限
      50:
        condition: perm server.vip
        display:
          material: "MINECART"
          name: "&7VIP 礼包 (今日已领)"
        actions:
          all: |-
            tell "&c今天已经领过了，明天再来吧"
```
