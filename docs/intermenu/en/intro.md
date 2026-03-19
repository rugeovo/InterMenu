---
title: Introduction
id: intro
order: 0
---

# Introduction

![InterMenu Poster](../poster.png)

**InterMenu** is a powerful and highly customizable Minecraft menu plugin. Designed for modern servers, it combines intuitive YAML configuration with a robust scripting engine (Kether & JavaScript), letting you create anything from simple teleport menus to complex dynamic interactive GUIs.

## Core Features

*   **Rapid Building**: Design menu layouts quickly using intuitive ASCII-art `layout` definitions.
*   **Multi-State Icons**: A single icon can have multiple states (sub-icons) that switch dynamically based on conditions (permissions, variables, etc.).
*   **Script-Driven**:
    *   **Kether**: Built-in Kether script support for conditions and basic actions.
    *   **JavaScript**: A full JS environment (`menu-js`) with access to the Bukkit API for unlimited complex logic.
*   **Rich Item Support**:
    *   Supports item attributes across all versions from 1.7 to 1.21.x.
    *   Built-in support for **ItemsAdder**, **Oraxen**, **MMOItems**, **MythicMobs**, and **CraftEngine** — reference external item libraries directly.
    *   Supports 1.21+ features: `itemModel`, `tooltipStyle`, `hideTooltip`, and more.
*   **Flexible Bindings**: Open menus via commands or specific items (right-click).
*   **High Performance**: Supports async task-based menu refresh and a built-in file watcher for hot-reload.
*   **Placeholder Support**: Deep PlaceholderAPI integration, plus built-in `{node:path}` placeholders for reading config values.

## Why Choose InterMenu?

Compared to other menu plugins, InterMenu's advantages are:

1.  **Separation of Logic and Display**: Through the sub-icon system, you don't need complex branching logic to switch displays at the same position — just define different states.
2.  **Developer-Friendly**: The `menu-js` environment lets server owners and developers who know programming write code to control menus directly, no longer limited by simple config options.
3.  **Keeping Up-to-Date**: Tracks the latest Minecraft version features (e.g., component-based data) to ensure your menus render perfectly on the latest clients.
