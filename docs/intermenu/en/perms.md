---
title: Permissions
id: perms
order: 4
---

# Permission Nodes

Please assign permissions carefully to maintain server security.

> Note: No `plugin.yml` was found in the current project. Please refer to the actual build artifact for default permission levels.

## Basic Permissions

| Permission Node | Default | Description |
| :--- | :--- | :--- |
| `intermenu.user` | OP | **Core permission.** All players must have this permission to use any `/intermenu` command. It is recommended to grant this to all players if you want them to be able to open menus via commands. |

## Feature Permissions

| Permission Node | Default | Description |
| :--- | :--- | :--- |
| `intermenu.open` | OP | Allows using `/intermenu open` to open menus. |
| `intermenu.item` | OP | Allows using `/intermenu item` to obtain bound items. Typically admin-only. |
| `intermenu.reload` | OP | Allows using `/intermenu reload` to reload the plugin. Admin-only. |

## Permission Configuration Recommendations

1.  **Regular Players**:
    *   Usually **do not need** `intermenu.open` — players typically open menus via custom commands bound in the menu config (e.g., `/shop`).
    *   If your menus have no custom command bindings and rely on `/im open xxx`, you need to grant `intermenu.user` and `intermenu.open`.

2.  **Administrators**:
    *   Grant `intermenu.*` or all of the above permissions.

## Notes

*   **Pre-check**: The plugin checks for `intermenu.user` first. If a player lacks this permission, they cannot execute commands even if they have `intermenu.open`.
*   **Sub-command Permissions**: Each sub-command has its own independent permission node — make sure they are configured correctly.
