package github.rugeovo.intermenu.api.extension;

import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

@FunctionalInterface
public interface ItemProvider {
    /** id 保留第一个冒号后的全部内容。player 可能为 null，找不到物品时返回 null。 */
    ItemStack getItem(String id, Player player);
}
