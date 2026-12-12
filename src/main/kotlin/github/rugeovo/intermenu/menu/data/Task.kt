package github.rugeovo.intermenu.menu.data

data class Task(val period: Long = 0, val script: String = "") {
    val isValid get() = period > 0 && script.isNotBlank()
}
