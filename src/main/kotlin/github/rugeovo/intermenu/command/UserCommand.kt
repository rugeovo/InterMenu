package github.rugeovo.intermenu.command

import taboolib.common.platform.command.CommandBody
import taboolib.common.platform.command.CommandHeader
import taboolib.common.platform.command.SimpleCommandBody

@CommandHeader(name = "intermenu", aliases = ["im"], permission = "intermenu.user")
object UserCommand {
    @CommandBody(permission = OPEN_PERMISSION)
    val open: SimpleCommandBody = openCommand()

    @CommandBody(permission = "intermenu.item")
    val item: SimpleCommandBody = itemCommand()

    @CommandBody(permission = "intermenu.validate")
    val validate: SimpleCommandBody = validateCommand()

    @CommandBody(permission = "intermenu.info")
    val info: SimpleCommandBody = infoCommand()

    @CommandBody(permission = "intermenu.info")
    val list: SimpleCommandBody = listCommand()

    @CommandBody(permission = "intermenu.reload")
    val reload: SimpleCommandBody = reloadCommand()
}
