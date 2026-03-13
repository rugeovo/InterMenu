package github.rugeovo.intermenu.listener

import github.rugeovo.intermenu.menu.ChestMenu
import github.rugeovo.intermenu.menu.MenuConfig
import org.bukkit.Material
import org.bukkit.event.block.Action
import org.bukkit.event.player.PlayerInteractEvent
import taboolib.common.platform.event.SubscribeEvent

/**
 * 物品绑定监听器
 *
 * 监听玩家交互事件，检查手持物品是否匹配配置中的绑定物品
 * 如果匹配，则打开对应的菜单
 */
object ItemBindingListener {

    @SubscribeEvent
    fun onInteract(event: PlayerInteractEvent) {
        val player = event.player

        // 只处理左键和右键点击（包括空气和方块）
        if (event.action != Action.LEFT_CLICK_AIR &&
            event.action != Action.LEFT_CLICK_BLOCK &&
            event.action != Action.RIGHT_CLICK_AIR &&
            event.action != Action.RIGHT_CLICK_BLOCK
        ) {
            return
        }

        // 获取手持物品
        val itemInHand = player.inventory.itemInMainHand
        if (itemInHand.type == Material.AIR) {
            return
        }

        // 遍历所有菜单，查找匹配的物品绑定
        for ((_, menu) in MenuConfig.menuConfig) {
            for (bindingItem in menu.bindings.items) {
                if (bindingItem.isSimilar(itemInHand)) {
                    // 取消事件，防止触发其他交互
                    event.isCancelled = true

                    // 打开菜单
                    ChestMenu(player, menu).openChestMenu()

                    return
                }
            }
        }
    }
}
