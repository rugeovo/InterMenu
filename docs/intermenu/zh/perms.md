---
title: 权限
id: perms
order: 4
---

# 权限节点

为了保证服务器安全，请合理分配权限。

> 备注：当前项目未发现 `plugin.yml`，默认权限等级请以实际构建产物为准。

## 基础权限

| 权限节点 | 默认 | 描述 |
| :--- | :--- | :--- |
| `intermenu.user` | OP | **核心权限**。所有玩家必须拥有此权限才能使用任何 `/intermenu` 命令。建议给予所有玩家（如果您希望他们能用命令打开菜单）。 |

## 功能权限

| 权限节点 | 默认 | 描述 |
| :--- | :--- | :--- |
| `intermenu.open` | OP | 允许使用 `/intermenu open` 命令打开菜单。 |
| `intermenu.item` | OP | 允许使用 `/intermenu item` 命令获取绑定物品。通常只给管理员。 |
| `intermenu.reload` | OP | 允许使用 `/intermenu reload` 命令重载插件。仅限管理员。 |

## 权限配置建议

1.  **普通玩家**:
    *   通常**不需要**给 `intermenu.open` 权限，而是通过您在菜单配置中绑定的自定义命令（如 `/shop`）来打开菜单。
    *   如果您的菜单没有绑定自定义命令，而是依赖 `/im open xxx`，则需要给予 `intermenu.user` 和 `intermenu.open`。

2.  **管理员**:
    *   给予 `intermenu.*` 或所有上述权限。

## 注意事项

*   **前置检查**: 插件会优先检查 `intermenu.user`。如果玩家没有这个权限，即使有 `intermenu.open` 也无法执行命令。
*   **子命令权限**: 每个子命令都有独立的权限节点，请确保正确配置。
