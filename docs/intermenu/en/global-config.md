---
title: Global Configuration
id: global-config
order: 5
---

# Global Configuration (config.yml)

The `config.yml` file is located under `plugins/InterMenu/` and controls the plugin's overall behavior.

> `config.yml` and `lang.yml` support auto-reload; if it does not take effect, run `/im reload`.

## Configuration Reference

```yaml
# Task scheduler settings
task:
  # Minimum task period (unit: ticks, 20 ticks = 1 second)
  # Scheduled tasks (task.period) in menus cannot be lower than this value.
  # This is a protection mechanism to prevent malicious or incorrect configurations
  # from causing high-frequency refreshes that consume excessive server CPU.
  # Default: 5 (i.e., 0.25 seconds)
  min_period: 5

# Menu system settings
menu:
  # The directory name where menu files are stored.
  # Defaults to plugins/InterMenu/menus/
  # You can create subdirectories under this folder to organize menu files;
  # the plugin will scan them automatically.
  folder: "menus"

  # Default material.
  # When an icon config does not specify a material, this is used as a placeholder.
  # Default: "STONE"
  default_material: "STONE"
```

## Language File (lang.yml)

`lang.yml` contains all plugin notification messages. You can modify them to match your server's style. Supports `&` color codes and Hex colors (e.g., `&#FFFFFF`).

Common items to modify:
*   `prefix`: Plugin message prefix.
*   `command.conflict`: Command conflict notification.
*   `error.*`: Various error messages.

After editing, run `/im reload` for changes to take effect.
