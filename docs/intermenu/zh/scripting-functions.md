---
title: 全局函数 (Functions)
id: scripting-functions
order: 2
---

# 全局函数 (Functions)

为了方便在多个菜单之间复用复杂的 JavaScript 逻辑（如翻页、数据过滤、价格计算等），InterMenu 提供了**全局函数 (Functions)** 功能。

您可以在 `plugins/InterMenu/functions/` 目录下创建任意 `.yml` 文件来定义您的 JS 函数。这些函数会在插件启动时自动编译，并通过统一的 `utils` 对象注入到所有菜单的 JS 环境中。

## 配置格式

每个函数配置文件必须包含一个 `functions` 键，其值为包含多个 JS 函数声明的多行字符串。

例如在 `functions/example.yml` 中：

```yaml
functions: |-
  // 简单的加法函数
  function add(a, b) {
    return a + b;
  }

  // 格式化价格的函数
  function formatPrice(price) {
    return "$" + price.toFixed(2);
  }

  // 获取当前玩家金币（假设需要调用 Vault）
  function getMoney(playerName) {
    // 您的复杂逻辑...
    return 1000;
  }
```

> **注意：**
> 1. 您可以创建多个文件对函数进行分类管理，如 `functions/math.yml`、`functions/shop.yml`。
> 2. `functions` 目录下的所有文件支持**热重载**，修改保存后即刻生效，无需重启服务器！
> 3. 配套插件 **InterData** 提供了可选函数文件 `InterData.yml`，放入此目录后可在 `menu-js` 中直接调用 `utils.idata()` 读写持久变量，详见 [InterData · InterMenu 与 JavaScript](interdata/zh/javascript.md)。

## 在菜单中调用 (utils 对象)

所有在上述 `.yml` 文件中以 `function 函数名(...)` 格式声明的函数，都会被自动挂载到全局的 `utils` 对象上。

在任何菜单的 `menu-js` 脚本中，您都可以直接通过 `utils.函数名()` 来调用它们。

**调用示例：**

```yaml
events:
  open: |-
    menu-js """
      // 调用我们在 example.yml 中定义的 formatPrice 函数
      var formatted = utils.formatPrice(199.99);
      player.sendMessage("原价是: " + formatted);
    """
```

## 实战案例：菜单分页

插件自带的 `example.yml` 提供了一套完整的分页辅助函数。您可以使用 `utils.initPage()` 和 `utils.goPage()` 极大地简化菜单内分页的逻辑。

**分页函数源码参考：**

```javascript
  /**
   * 初始化分页状态，返回当前页的计算结果。
   *
   * @param slotChar  布局中的槽位字符，如 "@"
   * @param itemsKey  config 中 items 列表的路径，如 "items"
   */
  function initPage(slotChar, itemsKey) {
    var page = menu.getVar("page");
    if (page == null) {
      page = 1;
      menu.setVar("page", page);
    }
    var items = menu.getVar("items");
    if (items == null) {
      items = Java.from(config.getMapList(itemsKey));
      menu.setVar("items", items);
    }
    var slots = menu.getSlots(slotChar);
    var pageItems = getPageItems(items, slots.length, page); // getPageItems也是自带函数
    return { page: page, items: items, slots: slots, pageItems: pageItems };
  }

  /**
   * 翻页并重新打开菜单。
   *
   * @param menuId   目标菜单 ID
   * @param slotChar 分页槽位字符，用于计算每页容量
   * @param delta    翻页偏移量：+1 下一页，-1 上一页
   */
  function goPage(menuId, slotChar, delta) {
    var items = menu.getVar("items");
    var slots = menu.getSlots(slotChar);
    var page = parseInt(menu.getVar("page")) || 1;
    page = clampPage(items.length, slots.length, page + delta);
    menu.open(menuId, { items: items, page: page });
  }
```