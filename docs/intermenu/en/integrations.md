---
title: Plugin Integrations
id: integrations
order: 9
---

# Plugin Integrations

**InterMenu** serves as the unified GUI layer for display, multi-state switching, and player interaction, connecting companion plugins into a single chest menu experience.

## Companion Plugins Overview

| Plugin | Core Responsibility | How It Connects to InterMenu | Entry Docs |
| --- | --- | --- | --- |
| **InterData** | Persistent player / global / server variables and claim guards | PlaceholderAPI, Kether actions, `menu-js` / `utils.idata()` | [InterData Intro](interdata/en/intro.md) · [Integrations](interdata/en/integrations.md) |
| **OnlineTime** | Daily online duration tracking | PlaceholderAPI display & conditions, `menu-js` formatting | [OnlineTime Intro](onlinetime/en/intro.md) · [Integrations](onlinetime/en/integrations.md) |
| **BiliOneKeyReward** | Bilibili QR sign-in and video interaction rewards | Built-in window uses API v1; custom menus read placeholders & run commands | [BiliOneKeyReward Intro](bilionekeyreward/en/intro.md) · [Integrations](bilionekeyreward/en/integrations.md) |

## Integrating InterData (Persistent Variables & Claim Guards)

InterMenu's session variables (`menu-set` / `menu.setVar`) only live while a window stays open. Use **InterData** whenever you need persistent points, global event switches, or claim records:

*   **Icon display**: Expose keys in `public-keys` and read `%interdata_player_...%` in icon names or lore (see [InterData Placeholders](interdata/en/placeholders.md)). Call `menu update` or `menu refresh` after updates.
*   **Conditions & actions**: Use `idata peek`, `idata get`, `idata add`, and `idata create` directly in sub-icon `condition` checks or click `actions` (see [InterData Scripting](interdata/en/scripting.md)). Combine `create` with `ttl` for daily or one-time claim guards (see [InterData Features](interdata/en/features.md)).
*   **JavaScript access**: In `menu-js`, call `menu.runKether("idata-api player")` for async reads and writes. Copying InterData's optional `InterData.yml` into `plugins/InterMenu/functions/` also unlocks `utils.idata()` across all menus (see [InterData · InterMenu & JavaScript](interdata/en/javascript.md) and [Global Functions](scripting-functions.md)).

## Integrating OnlineTime (Daily Playtime & Reward Menus)

**OnlineTime** focuses strictly on tracking daily playtime and does not include built-in reward menus or claim tracking. InterMenu fills the UI and reward layer:

*   **Display & formatting**: Show cumulative totals with `%onlineTime_HH%`, `%onlineTime_mm%`, or `%onlineTime_SS%` in menu text (see [OnlineTime Placeholders](onlinetime/en/placeholders.md)). To format raw seconds into hours and minutes, parse `%onlineTime_SS%` inside `menu-js` (see [Scripting & Advanced Usage](scripting.md)).
*   **Threshold checks & claim states**: Check `%onlineTime_SS%` in sub-icon `condition` expressions (for example, `1800` for 30 minutes) in [Menu Configuration](menu-config.md), and pair the click action with [InterData Kether actions](interdata/en/scripting.md) to record claimed tiers and switch icons between locked, claimable, and claimed states.

## Integrating BiliOneKeyReward (Bilibili QR Sign-In & Rewards)

**BiliOneKeyReward** connects with InterMenu at two levels:

*   **Runtime window dependency**: Its built-in QR sign-in window is registered through [InterMenu API v1](api.md) using CraftEngine items and dynamic QR rendering (see [BiliOneKeyReward Login Menu](bilionekeyreward/en/menu-config.md)).
*   **Custom hub & reward menus**: In your own activity menus, check `%bokr_login%` and `%bokr_receive_state:<BV ID>%` (see [BiliOneKeyReward Placeholders](bilionekeyreward/en/placeholders.md)) to drive icon states, and dispatch `bokr receive <player> <BV ID>` from console on click (see [BiliOneKeyReward Commands](bilionekeyreward/en/commands.md)). Because the claim-state placeholder queries the database, avoid high-frequency auto-refresh on those icons.
*   **Reward delivery into data**: Because [BiliOneKeyReward Video Rewards](bilionekeyreward/en/rewards.md) `actions` run Kether, they can call [InterData actions](interdata/en/scripting.md) to award points or flags that immediately appear in InterMenu shop or profile menus.

## Common Combinations

*   **Daily playtime rewards**: `InterMenu` (UI & three-state icons) + `OnlineTime` (daily seconds check) + `InterData` (daily claim guard & point payout).
*   **Unified reward hub**: Combine playtime rewards, Bilibili video rewards, and a point shop in one `InterMenu` hub backed by `InterData` balances and flags.
