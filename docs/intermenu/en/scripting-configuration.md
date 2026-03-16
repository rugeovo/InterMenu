---
title: ConfigurationJS (config)
id: scripting-configuration
order: 1
---

# ConfigurationJS (config Object)

`ConfigurationJS` wraps TabooLib's `Configuration` object and provides convenient methods for reading and checking config file contents from JavaScript.

Below is the complete source code with comments for reference:

```kotlin
/**
 * ConfigurationJS
 * Provides convenient methods for operating config files from JavaScript.
 * Wraps the Configuration object.
 */
class ConfigurationJS(private val configuration: Configuration) {

    /**
     * Gets all keys under the specified path
     *
     * @param deep Whether to traverse deeply
     * @return Array of all keys
     *
     * Usage example:
     * ```javascript
     * var keys = config.getKeys(false).toArray();
     * for (var i = 0; i < keys.length; i++) {
     *     player.sendMessage("Key: " + keys[i]);
     * }
     * ```
     */
    fun getKeys(deep: Boolean): Array<String>

    /**
     * Checks whether the specified path exists
     *
     * @param path The config path
     * @return true if it exists, false otherwise
     *
     * Usage example:
     * ```javascript
     * if (config.isSet("some.path")) {
     *     player.sendMessage("Path exists");
     * }
     * ```
     */
    fun isSet(path: String): Boolean

    /**
     * Gets the string value at the specified path
     *
     * @param path The config path
     * @return The string value, or null if not found
     *
     * Usage example:
     * ```javascript
     * var name = config.getString("display.name");
     * player.sendMessage("Name: " + name);
     * ```
     */
    fun getString(path: String): String?

    /**
     * Gets the string value at the specified path, or returns a default if not found
     *
     * @param path The config path
     * @param def  The default value
     * @return The string value or the default
     *
     * Usage example:
     * ```javascript
     * var name = config.getString("display.name", "Default Name");
     * ```
     */
    fun getString(path: String, def: String?): String?

    /**
     * Checks whether the value at the specified path is a string
     *
     * @param path The config path
     * @return true if it is a string
     *
     * Usage example:
     * ```javascript
     * if (config.isString("display.name")) {
     *     // ...
     * }
     * ```
     */
    fun isString(path: String): Boolean

    /**
     * Gets the integer value at the specified path
     *
     * @param path The config path
     * @return The integer value, or 0 if not found
     *
     * Usage example:
     * ```javascript
     * var amount = config.getInt("amount");
     * ```
     */
    fun getInt(path: String): Int

    /**
     * Gets the integer value at the specified path, or returns a default if not found
     *
     * @param path The config path
     * @param def  The default value
     * @return The integer value or the default
     *
     * Usage example:
     * ```javascript
     * var amount = config.getInt("amount", 64);
     * ```
     */
    fun getInt(path: String, def: Int): Int

    /**
     * Checks whether the value at the specified path is an integer
     *
     * @param path The config path
     * @return true if it is an integer
     *
     * Usage example:
     * ```javascript
     * if (config.isInt("amount")) {
     *     // ...
     * }
     * ```
     */
    fun isInt(path: String): Boolean

    /**
     * Gets the boolean value at the specified path
     *
     * @param path The config path
     * @return The boolean value, or false if not found
     *
     * Usage example:
     * ```javascript
     * var enabled = config.getBoolean("enabled");
     * ```
     */
    fun getBoolean(path: String): Boolean

    /**
     * Gets the boolean value at the specified path, or returns a default if not found
     *
     * @param path The config path
     * @param def  The default value
     * @return The boolean value or the default
     *
     * Usage example:
     * ```javascript
     * var enabled = config.getBoolean("enabled", true);
     * ```
     */
    fun getBoolean(path: String, def: Boolean): Boolean

    /**
     * Checks whether the value at the specified path is a boolean
     *
     * @param path The config path
     * @return true if it is a boolean
     *
     * Usage example:
     * ```javascript
     * if (config.isBoolean("enabled")) {
     *     // ...
     * }
     * ```
     */
    fun isBoolean(path: String): Boolean

    /**
     * Gets the double value at the specified path
     *
     * @param path The config path
     * @return The double value, or 0.0 if not found
     *
     * Usage example:
     * ```javascript
     * var price = config.getDouble("price");
     * ```
     */
    fun getDouble(path: String): Double

    /**
     * Gets the double value at the specified path, or returns a default if not found
     *
     * @param path The config path
     * @param def  The default value
     * @return The double value or the default
     *
     * Usage example:
     * ```javascript
     * var price = config.getDouble("price", 99.9);
     * ```
     */
    fun getDouble(path: String, def: Double): Double

    /**
     * Checks whether the value at the specified path is a double
     *
     * @param path The config path
     * @return true if it is a double
     *
     * Usage example:
     * ```javascript
     * if (config.isDouble("price")) {
     *     // ...
     * }
     * ```
     */
    fun isDouble(path: String): Boolean

    /**
     * Gets the long value at the specified path
     *
     * @param path The config path
     * @return The long value, or 0 if not found
     *
     * Usage example:
     * ```javascript
     * var timestamp = config.getLong("timestamp");
     * ```
     */
    fun getLong(path: String): Long

    /**
     * Gets the long value at the specified path, or returns a default if not found
     *
     * @param path The config path
     * @param def  The default value
     * @return The long value or the default
     *
     * Usage example:
     * ```javascript
     * var timestamp = config.getLong("timestamp", 100000);
     * ```
     */
    fun getLong(path: String, def: Long): Long

    /**
     * Checks whether the value at the specified path is a long
     *
     * @param path The config path
     * @return true if it is a long
     *
     * Usage example:
     * ```javascript
     * if (config.isLong("timestamp")) {
     *     // ...
     * }
     * ```
     */
    fun isLong(path: String): Boolean

    /**
     * Gets the list at the specified path
     *
     * @param path The config path
     * @return The list as an Array, or null if not found
     *
     * Usage example:
     * ```javascript
     * var list = config.getList("items");
     * ```
     */
    fun getList(path: String): Array<Any?>?

    /**
     * Gets the list at the specified path, or returns a default if not found
     *
     * @param path The config path
     * @param def  The default value
     * @return The list as an Array or the default
     *
     * Usage example:
     * ```javascript
     * var list = config.getList("items", []);
     * ```
     */
    fun getList(path: String, def: List<*>?): Array<Any?>?

    /**
     * Checks whether the value at the specified path is a list
     *
     * @param path The config path
     * @return true if it is a list
     *
     * Usage example:
     * ```javascript
     * if (config.isList("items")) {
     *     // ...
     * }
     * ```
     */
    fun isList(path: String): Boolean

    /**
     * Gets the string list at the specified path
     *
     * @param path The config path
     * @return Array of strings
     *
     * Usage example:
     * ```javascript
     * var messages = config.getStringList("messages");
     * for (var i = 0; i < messages.length; i++) {
     *     player.sendMessage(messages[i]);
     * }
     * ```
     */
    fun getStringList(path: String): Array<String>

    /**
     * Gets the integer list at the specified path
     *
     * @param path The config path
     * @return Array of integers
     *
     * Usage example:
     * ```javascript
     * var numbers = config.getIntegerList("numbers");
     * ```
     */
    fun getIntegerList(path: String): Array<Int>

    /**
     * Gets the boolean list at the specified path
     *
     * @param path The config path
     * @return Array of booleans
     *
     * Usage example:
     * ```javascript
     * var flags = config.getBooleanList("flags");
     * ```
     */
    fun getBooleanList(path: String): Array<Boolean>

    /**
     * Gets the double list at the specified path
     *
     * @param path The config path
     * @return Array of doubles
     *
     * Usage example:
     * ```javascript
     * var prices = config.getDoubleList("prices");
     * ```
     */
    fun getDoubleList(path: String): Array<Double>

    /**
     * Gets the float list at the specified path
     *
     * @param path The config path
     * @return Array of floats
     *
     * Usage example:
     * ```javascript
     * var multipliers = config.getFloatList("multipliers");
     * ```
     */
    fun getFloatList(path: String): Array<Float>

    /**
     * Gets the Map list at the specified path
     *
     * @param path The config path
     * @return Array of JS-accessible objects
     *
     * Usage example:
     * ```javascript
     * var sections = config.getMapList("sections");
     * ```
     */
    fun getMapList(path: String): Array<Any?>

    /**
     * Gets the Map at the specified path and converts it to a JS-accessible object
     *
     * The returned value can be accessed in JS like a plain object using property names,
     * without calling get().
     *
     * @param path The config path
     * @return A JS-accessible object
     *
     * Usage example:
     * ```javascript
     * var data = config.getMap("display");
     * player.sendMessage("Name: " + data.name);
     * player.sendMessage("Type: " + data.type);
     * ```
     */
    fun getMap(path: String): AbstractJSObject

    /**
     * Gets the ConfigurationSection at the specified path
     *
     * @param path The config path
     * @return The ConfigurationSection object, or null if not found
     *
     * Usage example:
     * ```javascript
     * var section = config.getConfigurationSection("display");
     * if (section != null) {
     *     var name = section.getString("name");
     * }
     * ```
     */
    fun getConfigurationSection(path: String): ConfigurationSection?
}
```
