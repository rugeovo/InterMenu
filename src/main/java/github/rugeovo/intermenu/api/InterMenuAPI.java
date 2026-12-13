package github.rugeovo.intermenu.api;

import github.rugeovo.intermenu.api.extension.ItemProvider;
import github.rugeovo.intermenu.api.extension.PlaceholderResolver;
import github.rugeovo.intermenu.api.extension.Registration;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;

import java.util.Collections;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.CompletableFuture;

/**
 * InterMenu 的 Bukkit 服务。所有服务、会话、注册操作都在服务器主线程调用。
 * 插件只需要 compileOnly 引入 API，运行时由 InterMenu 提供这些类型。
 */
public interface InterMenuAPI {
    static Optional<InterMenuAPI> get() {
        return Optional.ofNullable(Bukkit.getServicesManager().load(InterMenuAPI.class));
    }

    /** 当前实现支持的 API 主版本，与插件构建版本独立。 */
    int getApiVersion();

    Set<String> getMenuIds();

    Optional<MenuInfo> getMenu(String menuId);

    /** 只返回正在展示的箱子会话。 */
    Optional<MenuSession> getSession(Player player);

    default CompletableFuture<OpenResult> openMenu(Player player, String menuId) {
        return openMenu(player, menuId, Collections.emptyMap());
    }

    /** 结果在展示成功或请求终止后可用。不得在主线程阻塞等待。 */
    CompletableFuture<OpenResult> openMenu(Player player, String menuId, Map<String, ?> variables);

    /** 使用可信 YAML 注册内存菜单。返回的 key 是带插件命名空间的完整菜单 ID。 */
    Registration registerMenu(Plugin owner, String key, String yaml);

    Registration registerItemProvider(Plugin owner, String prefix, ItemProvider provider);

    Registration registerPlaceholder(Plugin owner, String name, PlaceholderResolver resolver);

    /** 返回物品副本。构建与玩家无关的物品时允许 player 为 null。 */
    Optional<ItemStack> getItem(String identifier, Player player);
}
