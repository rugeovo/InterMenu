---
title: ConfigurationJS (config)
id: scripting-configuration
order: 1
---

# ConfigurationJS (config object)

`ConfigurationJS` wraps TabooLib's `Configuration` object and provides convenient methods for reading and checking config content in JavaScript.

Below is the full source code with comments for reference:

```kotlin
/**
 * ConfigurationJS
 * Provides convenient access to config data in JavaScript
 * Wraps the Configuration object
 */
class ConfigurationJS(private val configuration: Configuration) {

    /**
     * Get all keys under a path
     *
     * @param deep whether to traverse deeply
     * @return set of keys
     *
     * Example:
     * ```javascript
     * var keys = config.getKeys(false);
     * for (var key in keys) {
     *     player.sendMessage("Key: " + key);
     * }
     * ```
     */
    fun getKeys(deep: Boolean): Set<String> {
        return configuration.getKeys(deep)
    }

    /**
     * Check whether a path exists
     *
     * @param path config path
     * @return true if exists, otherwise false
     *
     * Example:
     * ```javascript
     * if (config.isSet("some.path")) {
     *     player.sendMessage("Path exists");
     * }
     * ```
     */
    fun isSet(path: String): Boolean {
        return configuration.isSet(path)
    }

    /**
     * Get a string value at a path
     *
     * @param path config path
     * @return string value or null if missing
     *
     * Example:
     * ```javascript
     * var name = config.getString("display.name");
     * player.sendMessage("Name: " + name);
     * ```
     */
    fun getString(path: String): String? {
        return configuration.getString(path)
    }

    /**
     * Get a string value at a path, or default if missing
     *
     * @param path config path
     * @param def default value
     * @return string value or default
     *
     * Example:
     * ```javascript
     * var name = config.getString("display.name", "Default Name");
     * ```
     */
    fun getString(path: String, def: String?): String? {
        return configuration.getString(path, def)
    }

    /**
     * Check whether a path is a string
     *
     * @param path config path
     * @return true if string
     *
     * Example:
     * ```javascript
     * if (config.isString("display.name")) {
     *     // ...
     * }
     * ```
     */
    fun isString(path: String): Boolean {
        return configuration.isString(path)
    }

    /**
     * Get an int value at a path
     *
     * @param path config path
     * @return int value, or 0 if missing
     *
     * Example:
     * ```javascript
     * var amount = config.getInt("amount");
     * ```
     */
    fun getInt(path: String): Int {
        return configuration.getInt(path)
    }

    /**
     * Get an int value at a path, or default if missing
     *
     * @param path config path
     * @param def default value
     * @return int value or default
     *
     * Example:
     * ```javascript
     * var amount = config.getInt("amount", 64);
     * ```
     */
    fun getInt(path: String, def: Int): Int {
        return configuration.getInt(path, def)
    }

    /**
     * Check whether a path is an int
     *
     * @param path config path
     * @return true if int
     *
     * Example:
     * ```javascript
     * if (config.isInt("amount")) {
     *     // ...
     * }
     * ```
     */
    fun isInt(path: String): Boolean {
        return configuration.isInt(path)
    }

    /**
     * Get a boolean value at a path
     *
     * @param path config path
     * @return boolean value, or false if missing
     *
     * Example:
     * ```javascript
     * var enabled = config.getBoolean("enabled");
     * ```
     */
    fun getBoolean(path: String): Boolean {
        return configuration.getBoolean(path)
    }

    /**
     * Get a boolean value at a path, or default if missing
     *
     * @param path config path
     * @param def default value
     * @return boolean value or default
     *
     * Example:
     * ```javascript
     * var enabled = config.getBoolean("enabled", true);
     * ```
     */
    fun getBoolean(path: String, def: Boolean): Boolean {
        return configuration.getBoolean(path, def)
    }

    /**
     * Check whether a path is a boolean
     *
     * @param path config path
     * @return true if boolean
     *
     * Example:
     * ```javascript
     * if (config.isBoolean("enabled")) {
     *     // ...
     * }
     * ```
     */
    fun isBoolean(path: String): Boolean {
        return configuration.isBoolean(path)
    }

    /**
     * Get a double value at a path
     *
     * @param path config path
     * @return double value, or 0.0 if missing
     *
     * Example:
     * ```javascript
     * var price = config.getDouble("price");
     * ```
     */
    fun getDouble(path: String): Double {
        return configuration.getDouble(path)
    }

    /**
     * Get a double value at a path, or default if missing
     *
     * @param path config path
     * @param def default value
     * @return double value or default
     *
     * Example:
     * ```javascript
     * var price = config.getDouble("price", 99.9);
     * ```
     */
    fun getDouble(path: String, def: Double): Double {
        return configuration.getDouble(path, def)
    }

    /**
     * Check whether a path is a double
     *
     * @param path config path
     * @return true if double
     *
     * Example:
     * ```javascript
     * if (config.isDouble("price")) {
     *     // ...
     * }
     * ```
     */
    fun isDouble(path: String): Boolean {
        return configuration.isDouble(path)
    }

    /**
     * Get a long value at a path
     *
     * @param path config path
     * @return long value, or 0 if missing
     *
     * Example:
     * ```javascript
     * var timestamp = config.getLong("timestamp");
     * ```
     */
    fun getLong(path: String): Long {
        return configuration.getLong(path)
    }

    /**
     * Get a long value at a path, or default if missing
     *
     * @param path config path
     * @param def default value
     * @return long value or default
     *
     * Example:
     * ```javascript
     * var timestamp = config.getLong("timestamp", 100000L);
     * ```
     */
    fun getLong(path: String, def: Long): Long {
        return configuration.getLong(path, def)
    }

    /**
     * Check whether a path is a long
     *
     * @param path config path
     * @return true if long
     *
     * Example:
     * ```javascript
     * if (config.isLong("timestamp")) {
     *     // ...
     * }
     * ```
     */
    fun isLong(path: String): Boolean {
        return configuration.isLong(path)
    }

    /**
     * Get a list at a path
     *
     * @param path config path
     * @return list or null if missing
     *
     * Example:
     * ```javascript
     * var list = config.getList("items");
     * ```
     */
    fun getList(path: String): List<*>? {
        return configuration.getList(path)
    }

    /**
     * Get a list at a path, or default if missing
     *
     * @param path config path
     * @param def default value
     * @return list or default
     *
     * Example:
     * ```javascript
     * var list = config.getList("items", []);
     * ```
     */
    fun getList(path: String, def: List<*>?): List<*>? {
        return configuration.getList(path, def)
    }

    /**
     * Check whether a path is a list
     *
     * @param path config path
     * @return true if list
     *
     * Example:
     * ```javascript
     * if (config.isList("items")) {
     *     // ...
     * }
     * ```
     */
    fun isList(path: String): Boolean {
        return configuration.isList(path)
    }

    /**
     * Get a string list at a path
     *
     * @param path config path
     * @return string list
     *
     * Example:
     * ```javascript
     * var messages = config.getStringList("messages");
     * for (var i = 0; i < messages.size(); i++) {
     *     player.sendMessage(messages.get(i));
     * }
     * ```
     */
    fun getStringList(path: String): List<String> {
        return configuration.getStringList(path)
    }

    /**
     * Get an integer list at a path
     *
     * @param path config path
     * @return integer list
     *
     * Example:
     * ```javascript
     * var numbers = config.getIntegerList("numbers");
     * ```
     */
    fun getIntegerList(path: String): List<Int> {
        return configuration.getIntegerList(path)
    }

    /**
     * Get a boolean list at a path
     *
     * @param path config path
     * @return boolean list
     *
     * Example:
     * ```javascript
     * var flags = config.getBooleanList("flags");
     * ```
     */
    fun getBooleanList(path: String): List<Boolean> {
        return configuration.getBooleanList(path)
    }

    /**
     * Get a double list at a path
     *
     * @param path config path
     * @return double list
     *
     * Example:
     * ```javascript
     * var prices = config.getDoubleList("prices");
     * ```
     */
    fun getDoubleList(path: String): List<Double> {
        return configuration.getDoubleList(path)
    }

    /**
     * Get a float list at a path
     *
     * @param path config path
     * @return float list
     *
     * Example:
     * ```javascript
     * var multipliers = config.getFloatList("multipliers");
     * ```
     */
    fun getFloatList(path: String): List<Float> {
        return configuration.getFloatList(path)
    }

    /**
     * Get a map list at a path
     *
     * @param path config path
     * @return map list
     *
     * Example:
     * ```javascript
     * var sections = config.getMapList("sections");
     * ```
     */
    fun getMapList(path: String): List<Map<*, *>> {
        return configuration.getMapList(path)
    }

    /**
     * Get a configuration section at a path
     *
     * @param path config path
     * @return configuration section or null if missing
     *
     * Example:
     * ```javascript
     * var section = config.getConfigurationSection("display");
     * if (section != null) {
     *     var name = section.getString("name");
     * }
     * ```
     */
    fun getConfigurationSection(path: String): ConfigurationSection? {
        return configuration.getConfigurationSection(path)
    }
}
```
