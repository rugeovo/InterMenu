---
title: Global Configuration
id: global-config
order: 5
---

# Global Configuration (config.yml)

`config.yml` is located at `plugins/InterMenu/` and controls overall plugin behavior.

> `config.yml` and `lang.yml` support auto reload. If changes do not apply, run `/im reload`.

## Configuration details

```yaml
# Task scheduling
task:
  # Minimum task period (ticks, 20 ticks = 1 second)
  # Scheduled menu tasks (task.period) cannot be lower than this.
  # This protects the server from extremely frequent refreshes.
  # Default: 5 (0.25 seconds)
  min_period: 5

# Menu system
menu:
  # Folder name for menu files
  # Default: plugins/InterMenu/menus/
  # You can create subfolders here; the plugin will scan them automatically.
  folder: "menus"

  # Default material
  # Used when an icon has no material specified.
  # Default: "STONE"
  default_material: "STONE"
```

## Language file (lang.yml)

`lang.yml` contains all plugin messages. You can customize it to fit your server style. It supports `&` color codes and hex colors (e.g., `&#FFFFFF`).

Common keys to edit:
*   `prefix`: message prefix.
*   `command.conflict`: command conflict message.
*   `error.*`: error messages.

After editing, run `/im reload` to apply changes.
