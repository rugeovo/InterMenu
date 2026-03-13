---
title: Permissions
id: perms
order: 4
---

# Permission Nodes

Assign permissions carefully to keep your server secure.

> Note: no `plugin.yml` was found in this project. Please refer to the actual build output for default permission levels.

## Base permission

| Permission | Default | Description |
| :--- | :--- | :--- |
| `intermenu.user` | OP | **Core permission**. All players must have this permission to use any `/intermenu` command. Grant it to all players if you want them to open menus by command. |

## Functional permissions

| Permission | Default | Description |
| :--- | :--- | :--- |
| `intermenu.open` | OP | Allows `/intermenu open`. |
| `intermenu.item` | OP | Allows `/intermenu item`. Usually admin only. |
| `intermenu.reload` | OP | Allows `/intermenu reload`. Admin only. |

## Suggested permission setup

1.  **Regular players**:
    *   Usually **do not** need `intermenu.open`. Let them open menus via bound commands (e.g., `/shop`).
    *   If your menus do not bind commands and rely on `/im open xxx`, grant `intermenu.user` and `intermenu.open`.

2.  **Admins**:
    *   Grant `intermenu.*` or all permissions above.

## Notes

*   **Pre-check**: the plugin checks `intermenu.user` first. Without it, `intermenu.open` will not work.
*   **Sub-command permissions**: each sub-command has its own permission node; make sure they are set correctly.
