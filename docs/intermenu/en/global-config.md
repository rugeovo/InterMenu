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
install_examples: false  # Fill missing example files at startup or global reload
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

InterMenu reloads the active language file when you save it. The console displays the logo and startup summary once when the plugin starts. Running `/im reload` displays the reload result.

| Setting | Purpose |
| --- | --- |
| `colors` | The logo and messages share a palette. Use `&` color codes or hex colors such as `&{#36E6B2}`. |
| `prefix` | Replaces `{prefix}` in messages. Reference the palette with `{accent}`, `{text}`, `{muted}`, `{warning}` and `{danger}`. |
| `plugin.banner.*` | Plugin name, version, description, authors, runtime, available menu count and startup time. |
| `plugin.enabled`, `plugin.enabled_partial` | Final status line. If configuration loading reports errors, the second message shows the count in `{errors}`. |
| `command.*`, `plugin.reload_*` | Command feedback and reload results. Keep the placeholders when editing messages. |

Upgrades preserve existing language files. Missing entries use the bundled defaults for the active language. To adopt all new messages, move the active file out of `lang/` as a backup, then run `/im reload` to generate a fresh copy. Logo alignment and color fidelity depend on the terminal font and color support.

### Console colors

In 16-color mode the default theme uses bright cyan for accents, white for body text and gray for labels. In-game messages keep the original RGB palette. If your terminal supports true color, add `-Dnet.kyori.ansi.colorLevel=truecolor` before `-jar` in the server startup command and restart to display the mint accent. This option affects the entire Paper console.
