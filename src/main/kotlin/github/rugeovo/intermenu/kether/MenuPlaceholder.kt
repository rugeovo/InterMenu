package github.rugeovo.intermenu.kether

import github.rugeovo.intermenu.platform.replacePlaceholder
import taboolib.module.kether.*

object MenuPlaceholder {
    @KetherParser(["papi", "placeholder"], namespace = "intermenu")
    fun parser() = scriptParser {
        val input = it.nextParsedAction()
        actionTake { run(input).str { text -> text.replacePlaceholder(player().cast()) } }
    }
}
