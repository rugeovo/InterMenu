---
title: Permissions
id: perms
order: 4
---

# Permissions

| Node | Default | Purpose |
|---|---|---|
| `intermenu.user` | `true` | Use the `/im` command |
| `intermenu.open` | `op` | Run `/im open` |
| `intermenu.open.others` | `op` | Open for another player |
| `intermenu.open.arguments` | `op` | Pass variables with `with` |
| `intermenu.item` | `op` | Give bound items |
| `intermenu.validate` | `op` | Validate configuration |
| `intermenu.info` | `op` | Run `list` and `info` |
| `intermenu.reload` | `op` | Reload configuration |

Subcommands require both `intermenu.user` and their own permission. Bound commands such as `/imenu` do not require `intermenu.open`. Set `permission: example.vip` at the menu root to check the target player across commands, items, scripts and the API. Check authorization and arguments again before privileged actions. Only trusted administrators should be able to edit scripts.
