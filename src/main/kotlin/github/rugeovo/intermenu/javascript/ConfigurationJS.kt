package github.rugeovo.intermenu.javascript

import org.openjdk.nashorn.api.scripting.AbstractJSObject
import taboolib.library.configuration.ConfigurationSection
import taboolib.module.configuration.Configuration
import taboolib.module.configuration.util.getMap

/**
 * ConfigurationJS
 * 提供在 JavaScript 中操作配置文件的便捷方法
 * 封装了 Configuration 对象
 */
class ConfigurationJS(private val configuration: Configuration) {

    private fun toJS(value: Any?): Any? = when (value) {
        is Map<*, *> -> object : AbstractJSObject() {
            val map = value.entries.associate { (k, v) -> k.toString() to toJS(v) }
            override fun getMember(name: String): Any? = map[name]
            override fun hasMember(name: String): Boolean = map.containsKey(name)
            override fun keySet(): Set<String> = map.keys
        }
        is List<*>   -> value.map { toJS(it) }.toTypedArray()
        else         -> value
    }

    /**
     * 获取指定路径下的所有键
     *
     * @param deep 是否深度遍历
     * @return 包含所有键的集合
     *
     * 使用示例：
     * ```javascript
     * var keys = config.getKeys(false).toArray();
     * for (var i = 0; i< keys.length; i++) {
     *     player.sendMessage("键: " + keys[i]);
     * }
     * ```
     */
    fun getKeys(deep: Boolean): Array<String> {
        return configuration.getKeys(deep).toTypedArray()
    }

    /**
     * 检查指定路径是否存在
     *
     * @param path 配置路径
     * @return 如果存在返回 true，否则返回 false
     *
     * 使用示例：
     * ```javascript
     * if (config.isSet("some.path")) {
     *     player.sendMessage("路径存在");
     * }
     * ```
     */
    fun isSet(path: String): Boolean {
        return configuration.isSet(path)
    }

    /**
     * 获取指定路径的字符串值
     *
     * @param path 配置路径
     * @return 字符串值，如果不存在返回 null
     *
     * 使用示例：
     * ```javascript
     * var name = config.getString("display.name");
     * player.sendMessage("名称: " + name);
     * ```
     */
    fun getString(path: String): String? {
        return configuration.getString(path)
    }

    /**
     * 获取指定路径的字符串值，如果不存在则返回默认值
     *
     * @param path 配置路径
     * @param def 默认值
     * @return 字符串值或默认值
     *
     * 使用示例：
     * ```javascript
     * var name = config.getString("display.name", "默认名称");
     * ```
     */
    fun getString(path: String, def: String?): String? {
        return configuration.getString(path, def)
    }

    /**
     * 检查指定路径是否为字符串
     *
     * @param path 配置路径
     * @return 如果是字符串返回 true
     *
     * 使用示例：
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
     * 获取指定路径的整数值
     *
     * @param path 配置路径
     * @return 整数值，如果不存在返回 0
     *
     * 使用示例：
     * ```javascript
     * var amount = config.getInt("amount");
     * ```
     */
    fun getInt(path: String): Int {
        return configuration.getInt(path)
    }

    /**
     * 获取指定路径的整数值，如果不存在则返回默认值
     *
     * @param path 配置路径
     * @param def 默认值
     * @return 整数值或默认值
     *
     * 使用示例：
     * ```javascript
     * var amount = config.getInt("amount", 64);
     * ```
     */
    fun getInt(path: String, def: Int): Int {
        return configuration.getInt(path, def)
    }

    /**
     * 检查指定路径是否为整数
     *
     * @param path 配置路径
     * @return 如果是整数返回 true
     *
     * 使用示例：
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
     * 获取指定路径的布尔值
     *
     * @param path 配置路径
     * @return 布尔值，如果不存在返回 false
     *
     * 使用示例：
     * ```javascript
     * var enabled = config.getBoolean("enabled");
     * ```
     */
    fun getBoolean(path: String): Boolean {
        return configuration.getBoolean(path)
    }

    /**
     * 获取指定路径的布尔值，如果不存在则返回默认值
     *
     * @param path 配置路径
     * @param def 默认值
     * @return 布尔值或默认值
     *
     * 使用示例：
     * ```javascript
     * var enabled = config.getBoolean("enabled", true);
     * ```
     */
    fun getBoolean(path: String, def: Boolean): Boolean {
        return configuration.getBoolean(path, def)
    }

    /**
     * 检查指定路径是否为布尔值
     *
     * @param path 配置路径
     * @return 如果是布尔值返回 true
     *
     * 使用示例：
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
     * 获取指定路径的双精度浮点数值
     *
     * @param path 配置路径
     * @return 双精度浮点数值，如果不存在返回 0.0
     *
     * 使用示例：
     * ```javascript
     * var price = config.getDouble("price");
     * ```
     */
    fun getDouble(path: String): Double {
        return configuration.getDouble(path)
    }

    /**
     * 获取指定路径的双精度浮点数值，如果不存在则返回默认值
     *
     * @param path 配置路径
     * @param def 默认值
     * @return 双精度浮点数值或默认值
     *
     * 使用示例：
     * ```javascript
     * var price = config.getDouble("price", 99.9);
     * ```
     */
    fun getDouble(path: String, def: Double): Double {
        return configuration.getDouble(path, def)
    }

    /**
     * 检查指定路径是否为双精度浮点数
     *
     * @param path 配置路径
     * @return 如果是双精度浮点数返回 true
     *
     * 使用示例：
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
     * 获取指定路径的长整数值
     *
     * @param path 配置路径
     * @return 长整数值，如果不存在返回 0
     *
     * 使用示例：
     * ```javascript
     * var timestamp = config.getLong("timestamp");
     * ```
     */
    fun getLong(path: String): Long {
        return configuration.getLong(path)
    }

    /**
     * 获取指定路径的长整数值，如果不存在则返回默认值
     *
     * @param path 配置路径
     * @param def 默认值
     * @return 长整数值或默认值
     *
     * 使用示例：
     * ```javascript
     * var timestamp = config.getLong("timestamp", 100000L);
     * ```
     */
    fun getLong(path: String, def: Long): Long {
        return configuration.getLong(path, def)
    }

    /**
     * 检查指定路径是否为长整数
     *
     * @param path 配置路径
     * @return 如果是长整数返回 true
     *
     * 使用示例：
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
     * 获取指定路径的列表
     *
     * @param path 配置路径
     * @return 列表，如果不存在返回 null
     *
     * 使用示例：
     * ```javascript
     * var list = config.getList("items");
     * ```
     */
    fun getList(path: String): Array<Any?>? {
        return configuration.getList(path)?.map { toJS(it) }?.toTypedArray()
    }

    /**
     * 获取指定路径的列表，如果不存在则返回默认值
     *
     * @param path 配置路径
     * @param def 默认值
     * @return 列表或默认值
     *
     * 使用示例：
     * ```javascript
     * var list = config.getList("items", []);
     * ```
     */
    fun getList(path: String, def: List<*>?): Array<Any?>? {
        return configuration.getList(path, def)?.map { toJS(it) }?.toTypedArray()
    }

    /**
     * 检查指定路径是否为列表
     *
     * @param path 配置路径
     * @return 如果是列表返回 true
     *
     * 使用示例：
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
     * 获取指定路径的字符串列表
     *
     * @param path 配置路径
     * @return 字符串列表
     *
     * 使用示例：
     * ```javascript
     * var messages = config.getStringList("messages");
     * for (var i = 0; i < messages.size(); i++) {
     *     player.sendMessage(messages.get(i));
     * }
     * ```
     */
    fun getStringList(path: String): Array<String> {
        return configuration.getStringList(path).toTypedArray()
    }

    /**
     * 获取指定路径的整数列表
     *
     * @param path 配置路径
     * @return 整数列表
     *
     * 使用示例：
     * ```javascript
     * var numbers = config.getIntegerList("numbers");
     * ```
     */
    fun getIntegerList(path: String): Array<Int> {
        return configuration.getIntegerList(path).toTypedArray()
    }

    /**
     * 获取指定路径的布尔值列表
     *
     * @param path 配置路径
     * @return 布尔值列表
     *
     * 使用示例：
     * ```javascript
     * var flags = config.getBooleanList("flags");
     * ```
     */
    fun getBooleanList(path: String): Array<Boolean> {
        return configuration.getBooleanList(path).toTypedArray()
    }

    /**
     * 获取指定路径的双精度浮点数列表
     *
     * @param path 配置路径
     * @return 双精度浮点数列表
     *
     * 使用示例：
     * ```javascript
     * var prices = config.getDoubleList("prices");
     * ```
     */
    fun getDoubleList(path: String): Array<Double> {
        return configuration.getDoubleList(path).toTypedArray()
    }

    /**
     * 获取指定路径的浮点数列表
     *
     * @param path 配置路径
     * @return 浮点数列表
     *
     * 使用示例：
     * ```javascript
     * var multipliers = config.getFloatList("multipliers");
     * ```
     */
    fun getFloatList(path: String): Array<Float> {
        return configuration.getFloatList(path).toTypedArray()
    }

    /**
     * 获取指定路径的 Map 列表
     *
     * @param path 配置路径
     * @return Map 列表
     *
     * 使用示例：
     * ```javascript
     * var sections = config.getMapList("sections");
     * ```
     */
    fun getMapList(path: String): Array<Any?> {
        return configuration.getMapList(path).map { toJS(it) }.toTypedArray()
    }

    /**
     * 获取指定路径的 Map，并转换为 JS 可直接访问的对象
     *
     * 返回值在 JS 中可像普通对象一样通过属性名访问，无需调用 get()。
     *
     * @param path 配置路径
     * @return JS 可直接访问的对象
     *
     * 使用示例：
     * ```javascript
     * var data = config.getMap("display");
     * player.sendMessage("名称: " + data.name);
     * player.sendMessage("类型: " + data.type);
     * ```
     */
    fun getMap(path: String): AbstractJSObject {
        return toJS(configuration.getMap<String, Any>(path)) as AbstractJSObject
    }


    /**
     * 获取指定路径的配置部分 (ConfigurationSection)
     *
     * @param path 配置路径
     * @return 配置部分对象，如果不存在返回 null
     *
     * 使用示例：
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
