package github.rugeovo.intermenu.menu.data

/** 同一槽位的显示和点击行为必须来自同一次条件选择。 */
data class IconState(val display: Display, val actions: Actions = emptyMap(), val clickCondition: String? = null)
