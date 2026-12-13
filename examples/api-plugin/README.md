# InterMenu Java 接入示例

这是一个独立的 Bukkit 插件。运行 `/imdemo` 打开计数器，点击星星可更新当前玩家的计数。关闭后再次打开从零开始。

## 构建和运行

1. 在 InterMenu 项目根目录使用 JDK 21 运行 `./gradlew build`。Windows 使用 `.\gradlew.bat build`。
2. 将 `build/libs/InterMenu-1.0-SNAPSHOT.jar` 和 `build/consumers/InterMenuExample.jar` 放入服务器的 `plugins/` 后启动服务端。
3. 以玩家身份输入 `/imdemo`。初始物品名为 `Count 0`，点击后变成 `Count 1`。监听器会取消 YAML 中的默认动作。

## 代码入口

- [InterMenuExample.java](src/main/java/example/intermenu/InterMenuExample.java) 获取服务，注册物品来源、占位符、内存菜单和打开命令。
- [CounterListener.java](src/main/java/example/intermenu/CounterListener.java) 监听点击事件，通过会话句柄写入变量并重绘一个槽位。
- [counter.yml](src/main/resources/counter.yml) 引用自定义物品和占位符。
- [plugin.yml](src/main/resources/plugin.yml) 声明对 InterMenu 的依赖。

移植到自己的项目时，只需把 Bukkit 和 `build/api/` 中的 API JAR 设为编译依赖。请勿打包 API 类或安装 `InterMenuProbe.jar`，后者只用于隔离服测试。详见[接入文档](../../docs/intermenu/zh/api.md)。
