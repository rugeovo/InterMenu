package github.rugeovo.intermenu.javascript

import taboolib.library.configuration.ConfigurationSection
import taboolib.module.configuration.Configuration
import taboolib.module.configuration.util.getMap

/** JS 配置访问器。集合返回 Java 数组，嵌套映射支持 obj.key 形式的属性读取。 */
class ConfigurationJS(private val configuration: Configuration) {

    private fun toJS(value: Any?): Any? = when (value) {
        is Map<*, *> -> value.entries.associate { (key, entry) -> key.toString() to toJS(entry) }
        is List<*> -> value.map(::toJS).toTypedArray()
        else -> value
    }

    fun getKeys(deep: Boolean): Array<String> = configuration.getKeys(deep).toTypedArray()
    fun isSet(path: String): Boolean = configuration.isSet(path)
    fun getString(path: String): String? = configuration.getString(path)
    fun getString(path: String, def: String?): String? = configuration.getString(path, def)
    fun isString(path: String): Boolean = configuration.isString(path)
    fun getInt(path: String): Int = configuration.getInt(path)
    fun getInt(path: String, def: Int): Int = configuration.getInt(path, def)
    fun isInt(path: String): Boolean = configuration.isInt(path)
    fun getBoolean(path: String): Boolean = configuration.getBoolean(path)
    fun getBoolean(path: String, def: Boolean): Boolean = configuration.getBoolean(path, def)
    fun isBoolean(path: String): Boolean = configuration.isBoolean(path)
    fun getDouble(path: String): Double = configuration.getDouble(path)
    fun getDouble(path: String, def: Double): Double = configuration.getDouble(path, def)
    fun isDouble(path: String): Boolean = configuration.isDouble(path)
    fun getLong(path: String): Long = configuration.getLong(path)
    fun getLong(path: String, def: Long): Long = configuration.getLong(path, def)
    fun isLong(path: String): Boolean = configuration.isLong(path)
    fun getList(path: String): Array<Any?>? = configuration.getList(path)?.map(::toJS)?.toTypedArray()
    fun getList(path: String, def: List<*>?): Array<Any?>? = configuration.getList(path, def)?.map(::toJS)?.toTypedArray()
    fun isList(path: String): Boolean = configuration.isList(path)
    fun getStringList(path: String): Array<String> = configuration.getStringList(path).toTypedArray()
    fun getIntegerList(path: String): Array<Int> = configuration.getIntegerList(path).toTypedArray()
    fun getBooleanList(path: String): Array<Boolean> = configuration.getBooleanList(path).toTypedArray()
    fun getDoubleList(path: String): Array<Double> = configuration.getDoubleList(path).toTypedArray()
    fun getFloatList(path: String): Array<Float> = configuration.getFloatList(path).toTypedArray()
    fun getMapList(path: String): Array<Any?> = configuration.getMapList(path).map(::toJS).toTypedArray()
    fun getMap(path: String): Map<String, Any?> = configuration.getMap<String, Any>(path).mapValues { toJS(it.value) }

    fun getConfigurationSection(path: String): ConfigurationSection? = configuration.getConfigurationSection(path)
}
