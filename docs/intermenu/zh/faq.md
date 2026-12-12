---
title: 常见问题
id: faq
order: 9
---

# 常见问题 (FAQ)

## Q: 为什么我修改了配置文件，菜单没有变化？
A: 
1. 检查是否保存了文件。
2. 插件会自动重载菜单文件 (`.yml`)。`config.yml` 与 当前语言文件（`lang/ch.yml` 或 `lang/en.yml`） 也支持自动重载；如未生效可执行 `/im reload`。
3. 重命名会更改菜单 ID，请同步修改引用旧 ID 的脚本。

## Q: 为什么点击图标没有任何反应？
A:
1. 检查 `actions` 是否正确配置。
2. 确保您没有在 `events.click` 中写了阻止逻辑。
3. 检查后台是否有报错，脚本语法错误会导致动作终止。

## Q: 如何制作一个只展示、不能拿取的菜单？
A:
InterMenu 默认**不阻止**点击事件（例如玩家可以点击自己的背包物品）。
*   若需要禁止所有点击行为，请在 `events.click` 中添加 `clickEvent.setCancelled(true)`。
    ```YAML
    events:
      click: |-
        menu-js """
          clickEvent.setCancelled(true)
        """
    ```
*   **注意**：配置在 `icons` 节点下的物品，InterMenu 会**默认阻止**玩家拿取，无需额外配置。

## Q: `menu update` 和 `menu refresh` 到底用哪个？
A: 
*   如果不涉及图标样式的**根本性改变**（比如从红色羊毛变成绿色羊毛），只涉及文字/数字变化，用 `update`。
*   如果涉及条件判断的变化（比如权限获取、状态切换），必须用 `refresh`。

## Q: 支持变量吗？PAPI 变量？
A: 
*   InterMenu 完美支持 Kether 变量。
*   在 `display` 的 name 和 lore 中，支持 PAPI 变量 (PlaceholderAPI)。
*   在 Kether 脚本中，可以使用 `papi "player_name"` 来获取 PAPI 变量。

## Q: 报错 "JavaScript execution failed" 或 "Kether error"？
A: 这通常是脚本写错了。请检查 `menu.yml` 中的脚本部分，注意缩进和语法。查看控制台的详细报错信息通常能定位到具体行数。
