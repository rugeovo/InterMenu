---
title: JSHelper (menu)
id: scripting-jshelper
order: 0
---

# JSHelper (menu Object)

`JSHelper` is the `menu` object injected into the JavaScript environment. It provides core functionality for operating the current menu, updating icons, executing Kether scripts, and more.

Below is the complete source code with comments for reference:

```kotlin
package github.rugeovo.intermenu.javascript

/**
 * JavaScript Helper Utility
 * Provides convenient methods for calling Kotlin function-type parameters from JavaScript
 */
class JSHelper(private val chest: Chest, private val chestMenu: ChestMenu) {

    /**
     * Sets the items for all slots mapped to a character (accepts an ItemStack directly)
     *
     * @param char The character (only the first character of the string is used)
     * @param item The item
     *
     * Usage example:
     * ```javascript
     * var Material = Java.type('org.bukkit.Material');
     * var ItemStack = Java.type('org.bukkit.inventory.ItemStack');
     * var item = new ItemStack(Material.DIAMOND);
     * menu.setCharItem("a", item);
     * ```
     */
    fun setCharItem(char: String, item: ItemStack)

    /**
     * Gets all items in the slots mapped to a given character (excludes empty slots)
     *
     * @param char Selector character, e.g., "@" or another identifier
     * @return Array of ItemStack objects in those slots
     *
     * Usage example:
     * ```javascript
     * var items = menu.getCharItems("A");
     * for (var i = 0; i < items.length; i++) {
     *     player.sendMessage("Item: " + items[i].getType().name());
     * }
     * ```
     */
    fun getCharItems(char: String): Array<ItemStack>

    /**
     * Sets the item in a specific slot (accepts an ItemStack directly)
     *
     * @param slot The slot index
     * @param item The item
     *
     * Usage example:
     * ```javascript
     * var Material = Java.type('org.bukkit.Material');
     * var ItemStack = Java.type('org.bukkit.inventory.ItemStack');
     * var item = new ItemStack(Material.DIAMOND);
     * menu.setSlotItem(0, item);
     * ```
     */
    fun setSlotItem(slot: Int, item: ItemStack)

    /**
     * Gets the item in a specific slot
     *
     * @param slot The slot index
     * @return The ItemStack in that slot, or null if the slot is empty
     *
     * Usage example:
     * ```javascript
     * var item = menu.getSlotItem(13);
     * if (item != null) {
     *     player.sendMessage("Item in slot 13: " + item.getType().name());
     * }
     * ```
     */
    fun getSlotItem(slot: Int): ItemStack?

    /**
     * Gets the character mapped to a specific slot in the layout
     *
     * @param slot The slot index
     * @return The character corresponding to that slot in the layout
     *
     * Usage example:
     * ```javascript
     * var char = menu.getChar(0);
     * player.sendMessage("Character at slot 0: " + char);
     * ```
     */
    fun getChar(slot: Int): Char

    /**
     * Gets all slot indices mapped to a given character in the layout
     *
     * @param char The character (only the first character of the string is used)
     * @return Array of slot indices
     *
     * Usage example:
     * ```javascript
     * var slots = menu.getSlots("A");
     * player.sendMessage("Number of slots for 'A': " + slots.length);
     *
     * // Iterate over all slots
     * for (var i = 0; i < slots.length; i++) {
     *     player.sendMessage("Slot: " + slots[i]);
     * }
     * ```
     */
    fun getSlots(char: String): Array<Int>

    /**
     * Gets the first slot index mapped to a given character in the layout
     *
     * @param char The character (only the first character of the string is used)
     * @return The first slot index, or -1 if not found
     *
     * Usage example:
     * ```javascript
     * var firstSlot = menu.getFirstSlot("A");
     * if (firstSlot !== -1) {
     *     player.sendMessage("First slot of 'A': " + firstSlot);
     * } else {
     *     player.sendMessage("Character 'A' not found");
     * }
     * ```
     */
    fun getFirstSlot(char: String): Int

    /**
     * Updates the menu title
     *
     * Note: Updating the title will rebuild the entire menu.
     *
     * @param title The new title (supports color codes)
     *
     * Usage example:
     * ```javascript
     * menu.updateTitle("&a&lNew Title");
     * player.sendMessage("§aMenu title updated");
     * ```
     */
    fun updateTitle(title: String)

    /**
     * Updates the item display of a specific icon (using the current cached state)
     *
     * This method only updates the visual display and does not re-evaluate sub-icon conditions.
     * To re-evaluate conditions, use refresh() instead.
     *
     * @param char The icon character (only the first character of the string is used);
     *             null means update all icons
     *
     * Usage example:
     * ```javascript
     * // Update a single icon
     * menu.update("a");
     *
     * // Update all icons
     * menu.update(null);
     * ```
     */
    fun update(char: String?)

    /**
     * Updates the item display of a specific slot only (using the current cached state)
     *
     * Unlike update(char), this method refreshes only this one slot and does not
     * affect other slots sharing the same char.
     *
     * @param slot The slot index
     *
     * Usage example:
     * ```javascript
     * // Only refresh the item at slot 0
     * menu.update(0);
     * ```
     */
    fun update(slot: Int)

    /**
     * Re-evaluates icon conditions and updates both display and actions
     *
     * This method re-evaluates sub-icon conditions and updates the item display and
     * click actions based on the results.
     * If you only need to refresh the display without re-evaluating conditions, use update() instead.
     *
     * @param char The icon character (only the first character of the string is used);
     *             null means refresh all icons
     *
     * Usage example:
     * ```javascript
     * // Refresh a single icon (re-evaluate conditions)
     * menu.refresh("a");
     *
     * // Refresh all icons
     * menu.refresh(null);
     * ```
     */
    fun refresh(char: String?)

    /**
     * Re-evaluates icon conditions and updates the display of a specific slot only
     *
     * Unlike refresh(char), this method only refreshes this one slot and does not
     * affect other slots sharing the same char.
     *
     * @param slot The slot index
     *
     * Usage example:
     * ```javascript
     * // Only refresh slot 13 (re-evaluate conditions)
     * menu.refresh(13);
     * ```
     */
    fun refresh(slot: Int)

    /**
     * Executes a Kether script from JS, with additional injected variables
     *
     * @param script The Kether script string
     * @param value  Map of extra variables to inject; accessible by name in the script
     * @return The script execution result, may be null
     *
     * Usage example:
     * ```javascript
     * var result = menu.runKether("tell color &aHello!");
     *
     * // Inject custom variables
     * var result = menu.runKether(
     *     "papi %player_name%",
     *     { myVar: "hello" }
     * );
     * ```
     */
    fun runKether(script: String, value: Map<String, Any> = mapOf()): Any?

    /**
     * Executes a Kether script from JS (no extra variables)
     *
     * @param script The Kether script string
     * @return The script execution result, may be null
     *
     * Usage example:
     * ```javascript
     * menu.runKether("tell color &aOperation successful!");
     * var name = menu.runKether("papi %player_name%");
     * ```
     */
    fun runKether(script: String): Any?

    /**
     * Executes a multi-line Kether script from JS (array form), with additional injected variables
     *
     * Each array element corresponds to one line of Kether statements, executed in order.
     *
     * @param scripts Array of script lines
     * @param value   Map of extra variables to inject
     * @return The script execution result, may be null
     *
     * Usage example:
     * ```javascript
     * menu.runKether(
     *     ["tell color &aLine one", "tell color &bLine two"],
     *     { myVar: "hello" }
     * );
     * ```
     */
    fun runKether(scripts: Array<*>, value: Map<String, Any> = mapOf()): Any?

    /**
     * Gets an ItemStack from the specified path in the menu config,
     * built using the same rules as menu items
     *
     * @param path Config path (e.g., "items.sword")
     * @return The built ItemStack
     *
     * Usage example:
     * ```javascript
     * var item = menu.getItemStack("items.sword");
     * menu.setSlotItem(13, item);
     * ```
     */
    fun getItemStack(path: String): ItemStack

    /**
     * Gets a single ItemStack from a list-type config entry by index
     *
     * @param path  The path of the list in the config
     * @param index The list index (starting from 0)
     *
     * Usage example:
     * ```javascript
     * var item = menu.getItemStack("items", 0);
     * ```
     */
    fun getItemStack(path: String, index: Int): ItemStack

    /**
     * Gets all ItemStacks from a list-type config entry
     *
     * @param path The path of the list in the config
     *
     * Usage example:
     * ```javascript
     * var items = menu.getItemStacks("items");
     * for (var i = 0; i < items.length; i++) {
     *     player.sendMessage(items[i].getType().name());
     * }
     * ```
     */
    fun getItemStacks(path: String): Array<ItemStack>

    /**
     * Gets an ItemStack from the item base library with a specified amount
     *
     * @param dataBase The item ID in the item base library
     * @param amount   The item amount
     * @return The corresponding ItemStack, or null if not found
     *
     * Usage example:
     * ```javascript
     * var item = menu.getItemFromBase("diamond_sword", 1);
     * if (item != null) {
     *     menu.setSlotItem(13, item);
     * }
     * ```
     */
    fun getItemFromBase(dataBase: String, amount: Int): ItemStack?

    /**
     * Gets an ItemStack from the item base library (keeps original amount)
     *
     * @param dataBase The item ID in the item base library
     * @return The corresponding ItemStack, or null if not found
     *
     * Usage example:
     * ```javascript
     * var item = menu.getItemFromBase("diamond_sword");
     * if (item != null) {
     *     menu.setSlotItem(0, item);
     * }
     * ```
     */
    fun getItemFromBase(dataBase: String): ItemStack?

    /**
     * Opens the menu with the specified ID
     *
     * Usage example:
     * ```javascript
     * menu.open("shop")
     * ```
     */
    fun open(menuId: String)

    /**
     * Opens the menu with the specified ID and pre-sets variables
     *
     * vars accepts a JS object literal; Nashorn's ScriptObjectMirror implements
     * the Map interface and can be converted directly.
     *
     * Usage example:
     * ```javascript
     * menu.open("shop", { category: "weapon", page: 1 })
     * menu.open("preview", { target: menu.getVar("selected") })
     * ```
     */
    fun open(menuId: String, vars: Map<*, *>)

    /**
     * Stores a menu instance variable; supports any type (number, string, array, etc.)
     *
     * Usage example:
     * ```javascript
     * menu.setVar("score", 100);
     * menu.setVar("items", [1, 2, 3]);
     * menu.setVar("isWin", false);
     * ```
     */
    fun setVar(key: String, value: Any?)

    /**
     * Reads a menu instance variable
     *
     * Usage example:
     * ```javascript
     * var score = menu.getVar("score");
     * var items = menu.getVar("items");
     * player.sendMessage("Score: " + score);
     * ```
     */
    fun getVar(key: String): Any?

    /**
     * Removes a menu instance variable
     *
     * Usage example:
     * ```javascript
     * menu.removeVar("score");
     * ```
     */
    fun removeVar(key: String)

    /**
     * Checks whether a menu instance variable exists
     *
     * Usage example:
     * ```javascript
     * if (menu.hasVar("score")) {
     *     player.sendMessage("score = " + menu.getVar("score"));
     * }
     * ```
     */
    fun hasVar(key: String): Boolean
}
```
