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

## 2. 布局 (Layout)

使用字符画定义菜单外观。
*   每一行代表菜单的一行（最多 6 行）。
*   每一行必须包含 9 个字符（对应 9 个槽位）。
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
*   命令绑定变更需要重启服务器生效（热重载不会重新注册命令）。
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
  postOpen: |-
    # 您的脚本逻辑

  
  # 关闭菜单时执行
  close: |-
    tell "再见!"
    # 可以在这里处理返还物品逻辑，详见 [脚本与高级用法] 章节
  
  # 点击任意位置时执行
  click: |
    menu-js """
      var slot = clickEvent.getSlot();
      player.sendMessage("你点击了槽位: " + slot);
    """
```

*   `events.click` 只在普通点击时触发，其他复杂操作会被取消。

## 5. 定时任务 (Task)

定义一个循环任务，用于动态刷新菜单。

```yaml
task:
  period: 20 # 周期 (tick)，20 tick = 1 秒。最小值由 config.yml 控制。
  script: |-
    # 每秒刷新一次图标 A（例如显示倒计时）
    # 注意：Kether 的 menu update 命令会刷新整个菜单
    menu update
```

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
        display:
          material: "EMERALD"
          name: "&aVIP 每日礼包"
          lore:
            - "&7点击领取"
        actions:
          all: |-
            command papi "give %player_name% diamond 1" as console
            command papi "lp user %player_name% permission settemp day true 1d" as console
            tell color "&a领取成功!"
            # 刷新菜单以更新图标状态
            menu refresh
      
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
