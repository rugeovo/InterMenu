---
title: Introduction
id: intro
order: 0
---

# Introduction

**InterMenu** is a powerful and highly customizable Minecraft menu plugin. It is designed for modern servers, combining intuitive YAML configuration with strong scripting (Kether & JavaScript), letting you build anything from simple teleport menus to complex dynamic interactive UIs.

## Core Features

*   **Fast building**: Use the intuitive ASCII layout (`layout`) to design menus quickly.
*   **Multi-state icons**: A single icon can have multiple states (sub-icons). The plugin switches display and actions dynamically based on conditions (permissions, variables, etc.).
*   **Script-driven**:
    *   **Kether**: Built-in Kether scripts for conditions and basic actions.
    *   **JavaScript**: A full JS environment (`menu-js`) with access to the Bukkit API for advanced logic.
*   **Rich item support**:
    *   Supports item attributes across versions 1.7 to 1.21.x.
    *   Built-in support for **ItemsAdder**, **Oraxen**, **MMOItems**, **MythicMobs**, **CraftEngine** for direct item library references.
    *   Supports 1.21+ new features: `itemModel`, `tooltipStyle`, `hideTooltip`, etc.
*   **Flexible bindings**: Open menus via commands or specific items (right click).
*   **High performance**: Async refresh tasks and a built-in file watcher for hot reload.
*   **Placeholder support**: Deep PlaceholderAPI integration and built-in placeholders like `{node:path}` for config reads.

## Why choose InterMenu?

Compared to other menu plugins, InterMenu stands out because:

1.  **Logic and display are separated**: With sub-icons, you do not need complex logic to swap displays at the same slot. Just define states.
2.  **Developer-friendly**: The `menu-js` environment lets server owners/developers write real code to control menus without being limited to simple config options.
3.  **Up to date**: Follows the latest Minecraft features (such as component-based data) so your menus render perfectly on new clients.
