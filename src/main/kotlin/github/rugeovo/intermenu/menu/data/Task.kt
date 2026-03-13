package github.rugeovo.intermenu.menu.data

import github.rugeovo.intermenu.config.Config

data class Task(
    val period: Long? = null,
    val script: String? = null
) {
    val isValid: Boolean
        get() = period != null && period >= Config.taskMinPeriod && !script.isNullOrBlank()
}
