package github.rugeovo.intermenu.menu.data

typealias Display = Map<String, Any?>

/** 同一槽位的显示和点击行为必须来自同一次条件选择。 */
data class IconState(val display: Display, val actions: Actions = emptyMap())

data class Icon(
    val key: Char,
    val defaultState: IconState,
    val subIcons: List<SubIcon> = emptyList(),
    val cooldownMillis: Long = 0
) {
    fun resolve(matches: (String) -> Boolean): IconState =
        subIcons.firstOrNull { matches(it.condition) }?.state ?: defaultState
}
