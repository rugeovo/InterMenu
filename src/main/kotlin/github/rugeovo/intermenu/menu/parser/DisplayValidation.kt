package github.rugeovo.intermenu.menu.parser

import github.rugeovo.intermenu.menu.data.Display
import github.rugeovo.intermenu.menu.data.MenuDefinition

/** 只校验可静态确定的字段。绑定物品在加载时生成，不允许依赖玩家上下文。 */
internal fun MenuDefinition.validateDisplays(validMaterial: (String) -> Boolean) {
    fun dynamic(text: String) = text.any { it == '{' || it == '%' || it == '@' }
    fun check(path: String, display: Display, binding: Boolean = false) {
        val material = (display["itembase"] ?: display["material"])?.toString()
        if (binding) require(!material.isNullOrBlank() && !dynamic(material)) { "$path.material must be a static item" }
        if (material != null && !dynamic(material)) {
            val simple = material.substringAfter(':')
            if (':' !in material || material.startsWith("minecraft:", ignoreCase = true)) {
                require(validMaterial(simple.uppercase())) { "$path.material unknown item '$material'" }
            } else require(material.substringBefore(':').isNotBlank() && simple.isNotBlank()) {
                "$path.material invalid item identifier '$material'"
            }
        }
        val amount = display["amount"]?.toString()
        if (amount != null && !dynamic(amount)) {
            require(amount.toIntOrNull() in 1..99) { "$path.amount must be an integer from 1 to 99" }
        }
        require("lore" !in display || display["lore"] is List<*>) { "$path.lore must be a list" }
    }
    itemDisplays.forEachIndexed { i, display -> check("bindings.items[$i].display", display, true) }
    icons.forEach { (key, icon) ->
        check("icons.$key.display", icon.defaultState.display)
        for (variant in icon.subIcons) check("icons.$key.icons.${variant.priority}.display", variant.state.display)
    }
}
