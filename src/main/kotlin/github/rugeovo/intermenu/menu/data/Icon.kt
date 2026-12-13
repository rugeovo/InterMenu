package github.rugeovo.intermenu.menu.data

data class Icon(
    val key: Char,
    val defaultState: IconState,
    val subIcons: List<SubIcon> = emptyList(),
    val cooldownMillis: Long = 0,
    val preventReentry: Boolean = true,
    val clickCondition: String? = null
) {
    fun resolve(matches: (String) -> Boolean): IconState =
        subIcons.firstOrNull { matches(it.condition) }?.state ?: defaultState
}
