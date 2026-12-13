# InterMenu · Paper 1.21.4

## 安装和验证

1. 使用 Java 21 和 Paper 1.21.4。停服后备份原来的 `plugins/InterMenu/` 和插件 JAR。删除旧 JAR 前确认已备份，避免同时加载多个版本。
2. 只把压缩包中 `plugins/` 下的 InterMenu JAR 安装到服务端的 `plugins/`。首次启动可能联网下载 TabooLib 运行库。
3. 新服启动后输入 `/imenu`，点击指南针进入示例，再点击箭头返回。基础菜单不需要外部插件。管理员可用 `/im validate` 检查文件、`/im list` 列出菜单、`/im info` 查看窗口和耗时。
4. 升级时按[迁移指南](docs/architecture.md)逐一检查原菜单。顶栏默认锁定，需要接收真实物品的格子必须配置 `interaction.input-slots`。重载默认保留当前窗口，设置 `on-reload: reopen` 可改为重开。
5. 旧版原装祛魔脚本在启动时自动备份并更新。自定义版本请手动合并 `functions/Exorcism/ExorcismFun.yml` 中的 `extractEnchantments`，避免提取后留下原书。
6. 如需回退，停服后将主插件 JAR 和整个配置目录一起还原到备份版本。

默认语言为 `ch`，英文使用 `en`。语言切换不会翻译已有 YAML。示例包在 `examples/menus/{ch,en}/`。请在隔离服成套测试菜单和函数。设置 `install_examples: true` 后，启动、重载全局配置或执行 `/im reload` 时会补齐缺失的示例菜单和函数，保留已有文件。安装后可设回 `false`，避免下次重载时恢复已删除的示例。经济示例需 Vault 和经济插件。黄玉示例使用 CraftEngine。示例未提供跨插件事务或崩溃恢复，请勿直接用于真实经济结算。

脚本拥有服务端代码执行能力。仅安装可信配置，限制目录写入权限。普通玩家可使用绑定命令。只将 `intermenu.open.others` 和 `intermenu.open.arguments` 授予可信管理员。`developer/` 下的 API JAR 仅供编译。bStats 的统计开关位于 `plugins/bStats/config.yml`，修改后重启。

[菜单配置](docs/intermenu/zh/menu-config.md) · [权限](docs/intermenu/zh/perms.md) · [开发 API](docs/intermenu/zh/api.md) · [第三方组件](THIRD_PARTY_NOTICES.md)

## Installation

1. Use Java 21 and Paper 1.21.4. Stop the server and back up the existing plugin JAR and `plugins/InterMenu/` together. Replace the old JAR with the single JAR in `plugins/`. Keep the compile-only API in `developer/` out of the server plugins folder.
2. For English starter files, set `language: "en"` in `plugins/InterMenu/config.yml` before the first start. Existing menu files are preserved. TabooLib libraries may download at startup.
3. Open `/imenu`, select the compass and return with the arrow. Run `/im validate`, `/im list` and `/im info` as an administrator. The starter pack works without other plugins.
4. Upgrading servers must declare `interaction.input-slots` for item deposits. The top inventory is locked by default. Open windows keep their definitions on reload unless you select `close` or `reopen`. To roll back, stop the server and restore the matching JAR and configuration backup.

Set `install_examples: true` to add missing demo menus and functions at startup, on config reload or with `/im reload`. Existing files are preserved. Set it back to `false` after installation to keep deleted examples from returning.

Matching legacy disenchantment scripts are backed up and updated on startup. Merge `extractEnchantments` manually in customized scripts so the original enchanted book is consumed.

Only install trusted scripts. JavaScript can execute server code. Test optional menus and functions from `examples/menus/en/` together on a separate server. The shop requires Vault and an economy provider. Topaz uses CraftEngine. The demo does not provide cross-plugin transactions or crash recovery. To disable bStats, set `enabled: false` in `plugins/bStats/config.yml` and restart.

[Menu configuration](docs/intermenu/en/menu-config.md) · [Permissions](docs/intermenu/en/perms.md) · [API](docs/intermenu/en/api.md)
