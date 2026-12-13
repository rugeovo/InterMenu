---
title: Global Configuration
id: global-config
order: 5
---

# Global Configuration (config.yml)

The `config.yml` file is located under `plugins/InterMenu/` and controls the plugin's overall behavior.

> `config.yml` and `lang/en.yml` or `lang/ch.yml` support auto-reload; if it does not take effect, run `/im reload`.

## Configuration Reference

```yaml
config-version: 2
language: "ch"  # Set to en for English
install_examples: false  # Set true for the full demo pack in empty folders at startup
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
  cooldown_script: ""
  shift_repeat_gap_ms: 90
```

Some clients repeatedly request a quick move while Shift and the left mouse button are held. On a configured icon, only the first request runs `events.click` and the icon actions when consecutive requests for the same slot arrive less than `menu.shift_repeat_gap_ms` apart. Every repeat extends the sequence. Changing slots, a normal click or opening a new window breaks the sequence. The server cannot observe mouse releases, so very fast deliberate clicks may also merge. Set this value to `0` to disable merging. Icon `cooldown` remains independent.

## Language File (lang/en.yml or lang/ch.yml)

`lang/en.yml` or `lang/ch.yml` contains all plugin notification messages. You can modify them to match your server's style. Supports `&` color codes and Hex colors (e.g., `&#FFFFFF`).

Common items to modify:
*   `prefix`: Plugin message prefix.
*   `command.conflict`: Command conflict notification.
*   `error.*`: Various error messages.

Changes take effect automatically after saving.
