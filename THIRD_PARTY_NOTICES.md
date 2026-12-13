# InterMenu 第三方组件

CC0 仅覆盖作者有权发布的原创内容。各依赖、示例所需的外部插件与工具保留各自许可证。版本以 `build.gradle.kts`、`e2e/package-lock.json` 和相应构建产物为准。

| 组件 | 使用范围 | 上游 |
|---|---|---|
| TabooLib 和引导代码 | 插件引导与运行库 | [TabooLib](https://github.com/TabooLib/taboolib) |
| bStats | 内含 Metrics.java，保留源文件声明与退出统计选项 | [bStats](https://bstats.org/docs/server-owners) |
| Kotlin、Nashorn、Gson | 编译及运行环境 | [Kotlin](https://github.com/JetBrains/kotlin)、[Nashorn](https://github.com/openjdk/nashorn)、[Gson](https://github.com/google/gson) |
| Paper 与 Minecraft 映射 | 编译及隔离测试，服务器由服主提供 | [Paper](https://papermc.io/)、[Minecraft EULA](https://www.minecraft.net/eula) |
| PlaceholderAPI、Vault、CraftEngine | 可选插件，运行时接入 | [PlaceholderAPI](https://github.com/PlaceholderAPI/PlaceholderAPI)、[Vault](https://github.com/MilkBowl/Vault)、[CraftEngine](https://github.com/Xiao-MoMi/craft-engine) |
| ItemsAdder、MMOItems、MythicMobs、Oraxen | 可选编译接口，服主按需安装对应插件 | [ItemsAdder](https://itemsadder.devs.beer/)、[Phoenix](https://phoenixdevt.fr/)、[Mythic](https://mythiccraft.io/)、[Oraxen](https://oraxen.com/) |
| JUnit、SnakeYAML、Mineflayer 与协议客户端 | 构建与测试 | [JUnit](https://junit.org/)、[SnakeYAML](https://bitbucket.org/snakeyaml/snakeyaml)、[PrismarineJS](https://github.com/PrismarineJS) |

发布时仅提供本项目产物。完整服务端、外部插件 JAR、测试世界、缓存与真实服主配置均不随发布包分发。升级第三方组件时要核对具体版本的分发条件和版权声明。
