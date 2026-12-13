package github.rugeovo.intermenu.api.event;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

/** 创建窗口和执行打开脚本之前触发。取消可阻止本次请求。 */
public final class MenuPreOpenEvent extends Event implements Cancellable {
    private static final HandlerList HANDLERS = new HandlerList();
    private final Player player;
    private final String menuId;
    private final Map<String, Object> variables;
    private boolean cancelled;

    public MenuPreOpenEvent(Player player, String menuId, Map<String, Object> variables) {
        this.player = player;
        this.menuId = menuId;
        this.variables = Collections.unmodifiableMap(new LinkedHashMap<>(variables));
    }

    public Player getPlayer() { return player; }
    public String getMenuId() { return menuId; }
    public Map<String, Object> getVariables() { return variables; }

    @Override public boolean isCancelled() { return cancelled; }
    @Override public void setCancelled(boolean value) { cancelled = value; }

    @Override public HandlerList getHandlers() { return HANDLERS; }
    public static HandlerList getHandlerList() { return HANDLERS; }
}
