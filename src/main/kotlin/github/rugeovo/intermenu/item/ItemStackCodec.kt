package github.rugeovo.intermenu.item

import org.bukkit.inventory.ItemStack
import taboolib.platform.util.deserializeToItemStack
import taboolib.platform.util.serializeToByteArray
import java.util.Base64

object ItemStackCodec {
    fun encode(item: ItemStack): String = Base64.getEncoder().encodeToString(item.serializeToByteArray())

    fun decode(value: String): ItemStack = Base64.getDecoder().decode(value).deserializeToItemStack()
}
