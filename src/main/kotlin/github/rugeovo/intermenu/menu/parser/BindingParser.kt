package github.rugeovo.intermenu.menu.parser

import github.rugeovo.intermenu.menu.data.Display

internal fun parseCommands(bindings: Map<String, Any?>): List<String> =
    bindings.list("commands").map {
        require(it is String) { "bindings.commands must contain command names" }
        val name = it.trim().removePrefix("/").lowercase()
        require(name.isNotBlank() && name.none { char -> char.isWhitespace() || char == '/' || char == ':' } &&
            name != "im" && name != "intermenu") {
            "Invalid or reserved bindings.commands entry '$it'"
        }
        name
    }.distinct()

internal fun parseItemDisplays(bindings: Map<String, Any?>): List<Display> =
    bindings.list("items").mapIndexed { index, item ->
        val path = "bindings.items[$index]"
        item.asSection(path)["display"].asSection("$path.display")
    }
