---
title: JSHelper (menu)
id: scripting-jshelper
order: 0
---

# JSHelper (menu object)

`JSHelper` is the `menu` object injected into the JavaScript environment. It provides core functions to control the current menu, update icons, and run Kether scripts.

Below is the full source code with comments for reference:

```kotlin
class JSHelper(private val chest: Chest, private val chestMenu: ChestMenu) {

    /**
     * Set items for all slots of a character (pass ItemStack directly)
     *
     * @param char character (string uses the first char)
     * @param item item
     *
     * Example:
     * ```javascript
     * var Material = Java.type('org.bukkit.Material');
     * var ItemStack = Java.type('org.bukkit.inventory.ItemStack');
     * var item = new ItemStack(Material.DIAMOND);
     * JSHelper.setSlotItem("a", item);
     * ```
     */
    fun setCharItem(char: String,item: ItemStack) {
        val inventory = chestMenu.inventory ?: return
        chest.getSlots(char[0]).forEach { slot ->
            inventory.setItem(slot, item)
        }
    }


    /**
     * Set a slot item (pass ItemStack directly)
     *
     * @param slot slot index
     * @param item item
     *
     * Example:
     * ```javascript
     * var Material = Java.type('org.bukkit.Material');
     * var ItemStack = Java.type('org.bukkit.inventory.ItemStack');
     * var item = new ItemStack(Material.DIAMOND);
     * JSHelper.setSlotItem(0, item);
     * ```
     */
    fun setSlotItem(slot: Int, item: ItemStack) {
        val inventory = chestMenu.inventory ?: return
        inventory.setItem(slot, item)
    }

    /**
     * Get the character mapped to a slot
     *
     * @param slot slot index
     * @return the layout character for this slot
     *
     * Example:
     * ```javascript
     * var char = menu.getChar(0);
     * player.sendMessage("The char in slot 0 is: " + char);
     * ```
     */
    fun getChar(slot: Int): Char {
        return  chest.getSlot(slot)
    }

    /**
     * Get all slot indices for a character in the layout
     *
     * @param char character (string uses the first char)
     * @return slot index list
     *
     * Example:
     * ```javascript
     * var slots = menu.getSlots("A");
     * player.sendMessage("Number of slots for char A: " + slots.size());
     *
     * // Iterate all slots
     * for (var i = 0; i < slots.size(); i++) {
     *     player.sendMessage("Slot " + slots.get(i));
     * }
     * ```
     */
    fun getSlots(char: String): List<Int> {
        return chest.getSlots(char[0])
    }

    /**
     * Get the first slot index for a character in the layout
     *
     * @param char character (string uses the first char)
     * @return first slot index, or -1 if not found
     *
     * Example:
     * ```javascript
     * var firstSlot = menu.getFirstSlot("A");
     * if (firstSlot !== -1) {
     *     player.sendMessage("The first slot for char A is: " + firstSlot);
     * } else {
     *     player.sendMessage("Char A not found");
     * }
     * ```
     */
    fun getFirstSlot(char: String): Int {
        return chest.getFirstSlot(char[0])
    }

    /**
     * Update menu title
     *
     * Note: updating the title rebuilds the entire menu
     *
     * @param title new title (supports color codes)
     *
     * Example:
     * ```javascript
     * menu.updateTitle("&a&lNew Title");
     * player.sendMessage("&aMenu title updated");
     * ```
     */
    fun updateTitle(title: String) {
        chest.updateTitle(title)
    }


    /**
     * Update the display of a specific icon (use cached state)
     *
     * This only refreshes the visual display and does not re-evaluate sub-icon conditions.
     * Use refresh() if you need to re-evaluate conditions.
     *
     * @param char icon character (string uses the first char), null means update all icons
     *
     * Example:
     * ```javascript
     * // Update a single icon
     * menu.update("a");
     *
     * // Update all icons
     * menu.update(null);
     * ```
     */
    fun update(char: String?) {
        chestMenu.update(char)
    }

    /**
     * Update the display of a specific slot only (use cached state)
     *
     * Unlike update(char), this only refreshes one slot and does not affect
     * other slots with the same character.
     *
     * @param slot slot index
     *
     * Example:
     * ```javascript
     * // Only refresh the item in slot 0
     * menu.update(0);
     * ```
     */
    fun update(slot: Int) {
        chestMenu.update(slot)
    }

    /**
     * Re-evaluate icon conditions and update display and actions
     *
     * This re-evaluates sub-icon conditions and updates display and actions accordingly.
     * If you only need display updates without condition checks, use update().
     *
     * @param char icon character (string uses the first char), null means refresh all icons
     *
     * Example:
     * ```javascript
     * // Refresh a single icon (re-evaluate conditions)
     * menu.refresh("a");
     *
     * // Refresh all icons
     * menu.refresh(null);
     * ```
     */
    fun refresh(char: String?) {
        chestMenu.refresh(char)
    }

    /**
     * Re-evaluate icon conditions and only update a specific slot
     *
     * Unlike refresh(char), this only refreshes one slot and does not affect
     * other slots with the same character.
     *
     * @param slot slot index
     *
     * Example:
     * ```javascript
     * // Only refresh slot 13 (re-evaluate conditions)
     * menu.refresh(13);
     * ```
     */
    fun refresh(slot: Int) {
        chestMenu.refresh(slot)
    }


    /**
     * Run a Kether script in JS
     */
    fun runKether(script: String,value: Map<String, Any>?): Any? {
        return KetherShell.eval(
            script,
            options = ScriptOptions(
                sender = adaptCommandSender(chestMenu.player),
                context = {
                    value?.forEach {
                        set(it.key, it.value)
                    }
                }
            )
        ).join()
    }

    /**
     * Run Kether scripts in JS
     */
    fun runKether(scripts: List<String>,value: Map<String, Any>?): Any? {
        return KetherShell.eval(
            scripts,
            options = ScriptOptions(
                sender = adaptCommandSender(chestMenu.player),
                context = {
                    value?.forEach {
                        set(it.key, it.value)
                    }
                }
            )
        ).join()
    }

    /**
     * Build an ItemStack using the same rules as menu items
     */
    fun getItemStack(path: String): ItemStack {
        val display = getMenu(chestMenu.menu.menuId)?.getConfigurationSection(path)?.toMap() ?: emptyMap()
        return createMenuItem(chestMenu.player, Material.STONE,display)
    }

    /**
     * Get a single ItemStack from a list config by index
     *
     * Example:
     * ```javascript
     * var item = menu.getItemStack("items", 0);
     * ```
     *
     * @param path  list path in config
     * @param index list index (starts at 0)
     */
    fun getItemStack(path: String, index: Int): ItemStack {
        val config = getMenu(chestMenu.menu.menuId) ?: return ItemStack(Material.AIR)
        val list = config.getList(path) ?: return ItemStack(Material.AIR)
        val entry = list.getOrNull(index) as? Map<*, *> ?: return ItemStack(Material.AIR)
        @Suppress("UNCHECKED_CAST")
        val display = entry["display"] as? Map<String, Any> ?: emptyMap()
        return createMenuItem(chestMenu.player, Material.STONE, display)
    }

    /**
     * Get all ItemStacks from a list config
     *
     * Example:
     * ```javascript
     * var items = menu.getItemStacks("items");
     * for (var i = 0; i < items.size(); i++) {
     *     player.sendMessage(items.get(i).getType().name());
     * }
     * ```
     *
     * @param path list path in config
     */
    fun getItemStacks(path: String): List<ItemStack> {
        val config = getMenu(chestMenu.menu.menuId) ?: return emptyList()
        val list = config.getList(path) ?: return emptyList()
        return list.mapNotNull { entry ->
            val map = entry as? Map<*, *> ?: return@mapNotNull null
            @Suppress("UNCHECKED_CAST")
            val display = map["display"] as? Map<String, Any> ?: emptyMap()
            createMenuItem(chestMenu.player, Material.STONE, display)
        }
    }

    /**
     * Get an item stack directly from item base
     */
    fun getItemFromBase(dataBase: String) : ItemStack?{
        return ItemsUtility.getItemFromBase(dataBase)
    }

    /**
     * Store a menu instance variable, supports any type (number, string, array, etc.)
     *
     * Example:
     * ```javascript
     * menu.setVar("score", 100);
     * menu.setVar("items", [1, 2, 3]);
     * menu.setVar("isWin", false);
     * ```
     */
    fun setVar(key: String, value: Any?) {
        chestMenu.vars[key] = value
    }

    /**
     * Read a menu instance variable
     *
     * Example:
     * ```javascript
     * var score = menu.getVar("score");
     * var items = menu.getVar("items");
     * player.sendMessage("Score: " + score);
     * ```
     */
    fun getVar(key: String): Any? {
        return chestMenu.vars[key]
    }

    /**
     * Remove a menu instance variable
     *
     * Example:
     * ```javascript
     * menu.removeVar("score");
     * ```
     */
    fun removeVar(key: String) {
        chestMenu.vars.remove(key)
    }

    /**
     * Check whether a menu instance variable exists
     *
     * Example:
     * ```javascript
     * if (menu.hasVar("score")) {
     *     player.sendMessage("score = " + menu.getVar("score"));
     * }
     * ```
     */
    fun hasVar(key: String): Boolean {
        return chestMenu.vars.containsKey(key)
    }

}
```

## Supplement: new methods (available in newer versions)

*   `update(slot: Int)`: only update a specific slot display.
*   `refresh(slot: Int)`: only refresh a specific slot and re-evaluate conditions.
*   `setVar(key, value)` / `getVar(key)` / `removeVar(key)` / `hasVar(key)`: read/write menu instance variables.

Example:

```javascript
menu.setVar("score", 100);
menu.update(13);
```
