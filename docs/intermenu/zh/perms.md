---
title: 权限
id: perms
order: 4
---

# 权限节点

| 节点 | 默认 | 用途 |
|---|---|---|
| `intermenu.user` | `true` | 使用 `/im` 主命令 |
| `intermenu.open` | `op` | 使用 `/im open` |
| `intermenu.open.others` | `op` | 为他人打开菜单 |
| `intermenu.open.arguments` | `op` | 使用 `with` 传入变量 |
| `intermenu.item` | `op` | 发放绑定物品 |
| `intermenu.validate` | `op` | 检查配置 |
| `intermenu.info` | `op` | 查看 `list` 和 `info` |
| `intermenu.reload` | `op` | 重载配置 |

子命令同时需要 `intermenu.user` 和对应子权限。绑定命令（例如 `/imenu`）不需要 `intermenu.open`。需要限制访问时，在菜单根节点设置 `permission: example.vip`。命令、物品、跳转和 API 都会检查目标玩家。调用其他插件的高权限命令前，应再次核对授权和参数。仅将脚本写入权限授予可信管理员。
