---
title: API
id: api
order: 10
---

# 开发者 API

InterMenu 提供了灵活的 API，允许开发者扩展其功能，特别是自定义物品库的集成和占位符扩展。

## 依赖方式

由于插件尚未发布到 Maven 中央仓库，您需要将插件 jar 作为本地依赖导入。

```kotlin
// build.gradle.kts
dependencies {
    compileOnly(files("libs/InterMenu.jar"))
}
```

## 核心类

### 1. 注册自定义物品库 (ItemBaseProviders)

`github.rugeovo.intermenu.metrics.ItemBaseProviders` 是管理所有物品来源的核心单例。InterMenu 原生支持 ItemsAdder, Oraxen, MMOItems 等，您也可以通过此 API 注册您自己的物品提供者。

#### 方法说明

*   **`registerProvider(prefix: String, provider: (String, Player?) -> ItemStack?)`**
    *   注册一个新的物品提供者。
    *   `prefix`: 物品 ID 的前缀。例如注册为 `myplugin`，则在菜单配置中使用 `itembase: "myplugin:item_id"`。
    *   `provider`: 一个 Lambda 函数，接收物品 ID (去除前缀后的部分) 和可选的 Player 对象，返回构建好的 `ItemStack`。如果获取失败返回 `null`。

*   **`setFallbackProvider(provider: (String, Player?) -> ItemStack?)`**
    *   设置后备提供者。当 `itembase` 中的 ID 没有匹配到任何注册的前缀时（例如没有冒号，或前缀未注册），将调用此提供者。
    *   通常用于兼容旧版本或处理简单的自定义 ID。

#### 示例代码

假设您开发了一个名为 `SuperItems` 的插件，您希望用户可以在 InterMenu 中通过 `super:sword_of_god` 来引用您的物品。

```kotlin
import github.rugeovo.intermenu.metrics.ItemBaseProviders
import org.bukkit.plugin.java.JavaPlugin

class SuperItemsPlugin : JavaPlugin() {

    override fun onEnable() {
        // 注册提供者
        // 前缀: "super"
        ItemBaseProviders.registerProvider("super") { id, player ->
            // id 参数将是 "sword_of_god" (去除了前缀)
            // player 参数可能为 null (取决于调用上下文)
            
            // 调用您插件的方法获取物品
            val myItem = MyItemManager.getItem(id) 
            
            // 返回 Bukkit ItemStack
            return@registerProvider myItem?.toItemStack()
        }
        
        logger.info("已成功注册 InterMenu 物品支持！")
    }
}
```

### 2. 注册自定义占位符方法 (PlaceholderMethods)

`github.rugeovo.intermenu.menu.placeholder.PlaceholderMethods` 允许注册类似 `{node:...}` 的自定义带参占位符。

#### 方法说明

*   **`register(name: String, method: PlaceholderMethod)`**
    *   注册一个新的占位符方法。
    *   `name`: 方法名称（不含花括号）。例如注册为 `calc`，则在配置中使用 `{calc:1+1}`。
    *   `method`: 实现 `PlaceholderMethod` 接口的对象，负责处理传入的参数并返回结果字符串。

#### 示例代码

```kotlin
import github.rugeovo.intermenu.menu.placeholder.PlaceholderMethod
import github.rugeovo.intermenu.menu.placeholder.PlaceholderMethods

// 定义处理逻辑
object ReverseMethod : PlaceholderMethod {
    override fun execute(args: String): String? {
        // 反转传入的字符串
        return args.reversed()
    }
}

// 在 onEnable 中注册
PlaceholderMethods.register("reverse", ReverseMethod)
```

**用户在菜单中的配置：**

```yaml
title: "测试: {reverse:abc}"  # 结果显示为 "cba"
```
